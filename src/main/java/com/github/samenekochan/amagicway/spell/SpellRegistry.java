package com.github.samenekochan.amagicway.spell;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;

// #anchor Spell API : Registration And Extension Policies
/**
 * Register definitions and extension requests in enqueued common setup work.
 * AMW freezes the shared registry in load-complete work, after all common setup
 * work has finished. Queries then read an immutable snapshot on either side.
 * This is a code registry, not a datapack reload registry.
 */
public final class SpellRegistry {
    public static final SpellRegistry INSTANCE = new SpellRegistry();

    public enum Problem {
        UNKNOWN_TARGET, REPLACEMENT_CONFLICT
    }

    /**
     * Request IDs identify the extensions involved, for example balance:fireball.
     */
    public record Diagnostic(Problem problem, ResourceLocation target, List<ResourceLocation> requests) {
        public Diagnostic {
            requests = List.copyOf(requests);
        }
    }

    public record Entry(SpellDefinition definition, boolean hidden, boolean disabled,
        Optional<ResourceLocation> replacementRequest) {
    }

    /** Fatal load error containing every conflicting target and request. */
    public static final class ReplacementConflictException extends IllegalStateException {
        private static final long serialVersionUID = 1L;
        private final List<Diagnostic> conflicts;

        private ReplacementConflictException(List<Diagnostic> conflicts) {
            super("Conflicting spell replacements; mod loading aborted: " + conflicts.stream()
                .map(conflict -> conflict.target() + " <- " + conflict.requests()).collect(Collectors.joining("; ")));
            this.conflicts = List.copyOf(conflicts);
        }

        public List<Diagnostic> conflicts() {
            return conflicts;
        }
    }

    private final Map<ResourceLocation, SpellDefinition> originals = new TreeMap<>();
    private final Map<ResourceLocation, Set<ResourceLocation>> hidden = new TreeMap<>();
    private final Map<ResourceLocation, Set<ResourceLocation>> disabled = new TreeMap<>();
    private final Map<ResourceLocation, Map<ResourceLocation, SpellDefinition>> replacements = new TreeMap<>();
    private volatile Map<ResourceLocation, Entry> snapshot;
    private volatile ReplacementConflictException failure;
    private List<Diagnostic> diagnostics = List.of();

    /** Creates an independent registry; mods normally use {@link #INSTANCE}. */
    public SpellRegistry() {
    }

    // #anchor Spell API : Base Definitions
    public synchronized void register(SpellDefinition spell) {
        requireOpen();
        Objects.requireNonNull(spell);
        if (originals.putIfAbsent(spell.id(), spell) != null)
            throw new IllegalArgumentException("Duplicate spell: " + spell.id());
    }

    // #anchor Spell API : Acquisition And Server Availability
    /** Hiding affects discovery lists, not existing books or server casting. */
    public synchronized void hide(ResourceLocation request, ResourceLocation target) {
        request(hidden, request, target);
    }

    /**
     * Disabling also excludes discovery and rejects casting from existing books.
     */
    public synchronized void disable(ResourceLocation request, ResourceLocation target) {
        request(disabled, request, target);
    }

    private void request(Map<ResourceLocation, Set<ResourceLocation>> requests, ResourceLocation request,
        ResourceLocation target) {
        requireOpen();
        Objects.requireNonNull(request);
        Objects.requireNonNull(target);
        requests.computeIfAbsent(target, ignored -> new TreeSet<>()).add(request);
    }

    // #anchor Spell API : Explicit Replacement
    /**
     * Keep the target ID in the replacement definition so existing books, HUD IDs
     * and release sounds continue to identify the same spell. Requests may precede
     * the target's registration. Multiple requests abort mod loading, even when
     * their definitions are equal; load order never picks a winner.
     */
    public synchronized void replace(ResourceLocation request, ResourceLocation target, SpellDefinition replacement) {
        requireOpen();
        Objects.requireNonNull(request);
        Objects.requireNonNull(target);
        Objects.requireNonNull(replacement);
        if (!replacement.id().equals(target))
            throw new IllegalArgumentException(
                "Replacement must keep spell ID " + target + ", got " + replacement.id());
        var requests = replacements.computeIfAbsent(target, ignored -> new TreeMap<>());
        if (requests.putIfAbsent(request, replacement) != null)
            throw new IllegalArgumentException("Duplicate replacement request " + request + " for " + target);
    }

    // #anchor Spell API : Deterministic Finalization And Diagnostics
    /**
     * Called once by AMW after registration. Repeated calls return the same report.
     *
     * @throws ReplacementConflictException if any target has competing replacements;
     *         no snapshot is published, and subsequent operations also fail
     */
    public synchronized List<Diagnostic> freeze() {
        if (failure != null)
            throw failure;
        if (snapshot != null)
            return diagnostics;
        Map<ResourceLocation, Entry> resolved = new TreeMap<>();
        List<Diagnostic> report = new ArrayList<>();
        Set<ResourceLocation> targets = new TreeSet<>(originals.keySet());
        targets.addAll(hidden.keySet());
        targets.addAll(disabled.keySet());
        targets.addAll(replacements.keySet());
        for (var target : targets) {
            var original = originals.get(target);
            var requests = replacements.getOrDefault(target, Map.of());
            if (requests.size() > 1)
                report.add(new Diagnostic(Problem.REPLACEMENT_CONFLICT, target, List.copyOf(requests.keySet())));
            if (original == null) {
                Set<ResourceLocation> sources = new TreeSet<>(requests.keySet());
                sources.addAll(hidden.getOrDefault(target, Set.of()));
                sources.addAll(disabled.getOrDefault(target, Set.of()));
                report.add(new Diagnostic(Problem.UNKNOWN_TARGET, target, List.copyOf(sources)));
                continue;
            }
            SpellDefinition effective = original;
            Optional<ResourceLocation> replacementRequest = Optional.empty();
            if (requests.size() == 1) {
                var request = requests.entrySet().iterator().next();
                effective = request.getValue();
                replacementRequest = Optional.of(request.getKey());
            }
            resolved.put(target,
                new Entry(effective, hidden.containsKey(target), disabled.containsKey(target), replacementRequest));
        }
        diagnostics = List.copyOf(report);
        var conflicts = diagnostics.stream().filter(diagnostic -> diagnostic.problem() == Problem.REPLACEMENT_CONFLICT)
            .toList();
        if (!conflicts.isEmpty()) {
            failure = new ReplacementConflictException(conflicts);
            throw failure;
        }
        snapshot = Collections.unmodifiableMap(resolved);
        return diagnostics;
    }

    // #anchor Spell API : Read-Only Queries
    /**
     * All registered IDs, including hidden/disabled spells and effective
     * replacements.
     */
    public Map<ResourceLocation, Entry> entries() {
        var result = snapshot;
        if (result == null) {
            var failed = failure;
            if (failed != null)
                throw failed;
            throw new IllegalStateException("Spell queries are available after load complete");
        }
        return result;
    }

    /**
     * Lookup for the authoritative server casting path. Hidden spells still work.
     */
    public Optional<SpellDefinition> castable(ResourceLocation id) {
        var entry = entries().get(Objects.requireNonNull(id));
        return entry == null || entry.disabled() ? Optional.empty() : Optional.of(entry.definition());
    }

    /**
     * Acquisition/learning UIs should use this list, rather than all registered
     * IDs.
     */
    public List<SpellDefinition> discoverable() {
        return entries().values().stream().filter(entry -> !entry.hidden() && !entry.disabled())
            .map(entry -> Objects.requireNonNull(entry).definition()).toList();
    }

    private void requireOpen() {
        if (failure != null)
            throw failure;
        if (snapshot != null)
            throw new IllegalStateException("Spell registration is closed after load complete");
    }
}
