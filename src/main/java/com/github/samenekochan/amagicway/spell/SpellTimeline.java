package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import com.github.samenekochan.amagicway.soul.CastingHudSync;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
final class SpellTimeline {
    private record Key(UUID player, ResourceLocation spell) {}
    private record Timer(long start, int duration) {}
    private record Task(ServerPlayer owner, long start, int duration, IntPredicate step, Runnable cleanup) {}
    private static final Map<Key, Timer> COOLDOWNS = new HashMap<>();
    private static final Map<ServerLevel, List<Task>> TASKS = new HashMap<>();

    private record Stack(int used, int limit, long end) {}
    private static final Map<Key, Stack> STACKS = new HashMap<>();

    private SpellTimeline() {}

    // All charges share one window. Only Burning Slash refreshes it on each cast.
    static boolean castStack(SpellCast cast) {
        var spell = cast.spell;
        var key = new Key(cast.player.getUUID(), spell.definition.id());
        var previous = STACKS.get(key);
        long now = cast.level.getGameTime();
        boolean slash = spell == AdvancedSpell.BURNING_SLASH;
        int duration = slash ? 200 : spell == AdvancedSpell.MAGICAL_SWORD ? 500 :
            Math.max(200, cast.scaled(600, -50));
        int limit = slash ? Math.min(4, cast.scaled(1, .5)) : spell == AdvancedSpell.MAGICAL_SWORD ? 5 : 3;
        if (previous == null || previous.end <= now)
            previous = new Stack(0, limit, now + duration);
        if (previous.used >= previous.limit || !cast.execute())
            return false;
        var stack = new Stack(previous.used + 1, previous.limit, slash ? now + duration : previous.end);
        STACKS.put(key, stack);
        int remaining = (int) (stack.end - now);
        if (stack.used == stack.limit)
            cooldown(cast.player, spell.definition, remaining);
        run(cast.player, remaining, age -> STACKS.get(key) == stack, () -> {
            if (STACKS.remove(key, stack) && slash)
                spell.startCooldown(cast);
        });
        return true;
    }

    static long swordRecall(ServerPlayer owner) {
        var stack = STACKS.get(new Key(owner.getUUID(), AdvancedSpell.MAGICAL_SWORD.definition.id()));
        long now = owner.level().getGameTime();
        return stack == null || stack.end <= now ? now + 500 : stack.end;
    }

    static void cooldown(ServerPlayer owner, SpellDefinition spell, int duration) {
        COOLDOWNS.put(new Key(owner.getUUID(), spell.id()), new Timer(owner.level().getGameTime(), duration));
    }

    static int remaining(ServerPlayer owner, SpellDefinition spell) {
        var timer = COOLDOWNS.get(new Key(owner.getUUID(), spell.id()));
        return timer == null ? 0 : (int) Math.max(0, timer.start + timer.duration - owner.level().getGameTime());
    }

    static boolean displayCooldown(ServerPlayer owner, ResourceLocation spell) {
        var timer = COOLDOWNS.get(new Key(owner.getUUID(), spell));
        if (timer == null || owner.level().getGameTime() >= timer.start + timer.duration)
            return false;
        CastingHudSync.publish(owner, new CastingHudState(CastingHudState.Phase.LOCKED, 0, 0));
        return true;
    }

    static void run(ServerPlayer owner, int ticks, IntPredicate step, Runnable cleanup) {
        TASKS.computeIfAbsent(owner.serverLevel(), key -> new ArrayList<>())
            .add(new Task(owner, owner.level().getGameTime(), Math.clamp(ticks, 1, 72000), step, cleanup));
    }

    @SubscribeEvent
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level))
            return;
        long now = level.getGameTime();
        if (now % 200 == 0)
            COOLDOWNS.values().removeIf(timer -> now >= timer.start + timer.duration);
        var tasks = TASKS.get(level);
        if (tasks == null)
            return;
        // A hit can schedule a second effect. Iterate backwards over only the original tasks.
        for (int i = tasks.size() - 1; i >= 0; i--) {
            var task = tasks.get(i);
            int age = (int) (now - task.start);
            if (age <= 0)
                continue;
            if (task.owner.level() == level && task.owner.isAlive() && !task.owner.isRemoved()
                    && task.step.test(age) && age < task.duration)
                continue;
            tasks.remove(i);
            task.cleanup.run();
        }
    }

    @SubscribeEvent
    static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var tasks = TASKS.remove(level);
            if (tasks != null)
                tasks.forEach(task -> task.cleanup.run());
        }
    }

    @SubscribeEvent
    static void stop(ServerStoppedEvent event) {
        STACKS.clear();
        TASKS.clear();
        COOLDOWNS.clear();
    }
}
