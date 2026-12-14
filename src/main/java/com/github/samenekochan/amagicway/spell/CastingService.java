package com.github.samenekochan.amagicway.spell;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nonnull;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponBehavior;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.registry.ModAttributes;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import com.github.samenekochan.amagicway.soul.CastingHudState.Phase;
import com.github.samenekochan.amagicway.soul.CastingHudSync;
import com.github.samenekochan.amagicway.soul.SoulService;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// #anchor Casting : Server State Machine
/**
 * Uses vanilla item-use packets. The client requests use/release, never
 * progress or readiness.
 */
@EventBusSubscriber(modid = AMagicWay.MODID)
public final class CastingService {
    public enum ReleaseResult {
        NO_SESSION, INTERRUPTED, TOO_EARLY, INSUFFICIENT_SOUL, EFFECT_FAILED, CAST
    }

    private record Session(@Nonnull InteractionHand hand, @Nonnull ItemStack weapon, @Nonnull ItemStack weaponSnapshot,
        @Nonnull ItemStack book, @Nonnull ItemStack bookSnapshot, SpellDefinition spell, int startTick,
        CastingParameters parameters) {
    }

    private record Cooldown(int startTick, int durationTicks) {
    }

    private record PendingUse(@Nonnull InteractionHand hand, @Nonnull ItemStack weapon) {
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final Map<UUID, Cooldown> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, PendingUse> PENDING_USES = new HashMap<>();

    private CastingService() {
    }

    // #anchor Casting : Spell Registration
    /**
     * Register real effects during main-thread common setup. Unknown IDs cannot
     * cast.
     */
    public static void register(SpellDefinition spell) {
        SpellRegistry.INSTANCE.register(spell);
    }

    // #anchor Casting : Start
    @SuppressWarnings("null") // Registered components/attributes exist before item use.
    public static void start(ServerPlayer player, InteractionHand hand, ItemStack weapon) {
        SpellSelection.cancel(player);
        SESSIONS.remove(player.getUUID());
        PENDING_USES.remove(player.getUUID());
        castable(player, false);
        if (showCooldown(player)) {
            // Remember the held use, rather than losing the request during cooldown.
            if (player.isAlive() && !player.isSpectator() && !player.isShiftKeyDown() && player.isUsingItem()
                && player.getUsedItemHand() == hand && player.getUseItem() == weapon
                && player.getItemInHand(hand) == weapon)
                PENDING_USES.put(player.getUUID(), new PendingUse(hand, weapon));
            return;
        }
        // Sneaking is reserved for spell selection.
        if (!player.isAlive() || player.isSpectator() || player.isShiftKeyDown() || !player.isUsingItem()
            || player.getUseItem() != weapon || player.getItemInHand(hand) != weapon) {
            CastingHudSync.clear(player);
            return;
        }
        // Keep intent while requirements are unavailable, not just during cooldown.
        PENDING_USES.put(player.getUUID(), new PendingUse(hand, weapon));
        ItemStack book = book(player);
        var bookStats = book.get(ModDataComponents.SPELL_BOOK);
        var contents = book.getOrDefault(ModDataComponents.SPELL_BOOK_CONTENTS, SpellBookContents.EMPTY);
        var stats = weapon.get(ModDataComponents.CASTING_WEAPON);
        if (bookStats == null || stats == null || contents.spells().isEmpty()) {
            CastingHudSync.clear(player);
            return;
        }
        int slot = contents.selectedSlot();
        if (slot < 0 || slot >= contents.spells().size() || slot >= bookStats.maxSpells()) {
            locked(player);
            return;
        }
        var spell = SpellRegistry.INSTANCE.castable(contents.spells().get(slot)).orElse(null);
        if (spell == null || spell.grade() < bookStats.minGrade() || spell.grade() > bookStats.maxGrade()) {
            locked(player);
            return;
        }
        double total = 0;
        int elements = 0;
        for (String attribute : spell.attributes()) {
            var holder = ModAttributes.MAGIC_ATTRIBUTES.get(attribute + "_magic");
            if (holder != null) {
                total += player.getAttributeValue(holder);
                elements++;
            }
        }
        double ratio = elements == 0 ? 0 : total / (elements * 10);
        var behavior = weapon.getOrDefault(ModDataComponents.CASTING_BEHAVIOR, CastingWeaponBehavior.DEFAULT);
        var parameters = CastingParameters.calculate(spell, stats, bookStats, behavior, ratio);
        if (parameters.isEmpty()) {
            locked(player);
            return;
        }
        var session = new Session(hand, weapon, weapon.copy(), book, book.copy(), spell, player.tickCount,
            parameters.orElseThrow());
        SESSIONS.put(player.getUUID(), session);
        PENDING_USES.remove(player.getUUID());
        var color = CastingParticles.color(spell);
        if (!color.equals(player.getData(ModAttachments.CASTING_COLOR)))
            player.setData(ModAttachments.CASTING_COLOR, color);
        castable(player, true);
        display(player, session);
    }

    // #anchor Casting : Release And Resource Accounting
    @SuppressWarnings("null") // Minecraft's translatable-component factory always returns a component.
    public static ReleaseResult release(ServerPlayer player, ItemStack weapon) {
        if (SpellSelection.release(player, weapon))
            return ReleaseResult.NO_SESSION;
        castable(player, false);
        PENDING_USES.remove(player.getUUID());
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null)
            return ReleaseResult.NO_SESSION;
        CastingHudSync.clear(player);
        if (weapon != session.weapon() || !valid(player, session))
            return ReleaseResult.INTERRUPTED;
        if (elapsed(player, session.startTick()) < session.parameters().chargeTicks())
            return ReleaseResult.TOO_EARLY;
        if (!SoulService.tryConsume(player, session.parameters().soulCost())) {
            player.displayClientMessage(Component.translatable("message.amw.insufficient_soul"), true);
            return ReleaseResult.INSUFFICIENT_SOUL;
        }
        boolean cast = false;
        try {
            cast = session.spell().effect().cast(player, session.hand());
        } catch (RuntimeException exception) {
            LogUtils.getLogger().error("Spell {} failed for player {}", session.spell().id(), player.getUUID(),
                exception);
        }
        if (!cast) {
            SoulService.add(player, session.parameters().soulCost());
            player.displayClientMessage(Component.translatable("message.amw.spell_failed"), true);
            return ReleaseResult.EFFECT_FAILED;
        }
        CastingSounds.released(player, session.spell());
        int sequence = (player.getData(ModAttachments.CAST_RELEASE) & ~1) + 2;
        player.setData(ModAttachments.CAST_RELEASE, sequence | (session.hand() == InteractionHand.OFF_HAND ? 1 : 0));
        weapon.hurtAndBreak(1, player,
            session.hand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        if (session.parameters().cooldownTicks() > 0) {
            COOLDOWNS.put(player.getUUID(), new Cooldown(player.tickCount, session.parameters().cooldownTicks()));
            showCooldown(player);
        }
        return ReleaseResult.CAST;
    }

    // #anchor Casting : Validation And Confirmed Progress
    private static boolean valid(ServerPlayer player, Session session) {
        return player.isAlive() && !player.isSpectator() && !player.isShiftKeyDown() && player.isUsingItem()
            && player.getUsedItemHand() == session.hand() && player.getUseItem() == session.weapon()
            && player.getItemInHand(session.hand()) == session.weapon() && book(player) == session.book()
            && ItemStack.isSameItemSameComponents(session.weapon(), session.weaponSnapshot())
            && ItemStack.isSameItemSameComponents(session.book(), session.bookSnapshot());
    }

    @SuppressWarnings("null") // Component holders are registered before reading equipment.
    static ItemStack book(Player player) {
        return player.getOffhandItem().has(ModDataComponents.SPELL_BOOK) ? player.getOffhandItem()
            : player.getMainHandItem();
    }

    private static int elapsed(ServerPlayer player, int startTick) {
        return Math.max(0, player.tickCount - startTick);
    }

    private static void display(ServerPlayer player, Session session) {
        int ticks = elapsed(player, session.startTick());
        CastingHudSync.publish(player,
            CastingHudState.fromTicks(ticks >= session.parameters().chargeTicks() ? Phase.READY : Phase.CHARGING, ticks,
                session.parameters().chargeTicks(), session.parameters().soulCost()));
    }

    private static boolean showCooldown(ServerPlayer player) {
        Cooldown cooldown = COOLDOWNS.get(player.getUUID());
        if (cooldown == null)
            return false;
        int ticks = elapsed(player, cooldown.startTick());
        if (ticks >= cooldown.durationTicks()) {
            COOLDOWNS.remove(player.getUUID());
            CastingHudSync.clear(player);
            return false;
        }
        CastingHudSync.publish(player, CastingHudState.fromTicks(Phase.COOLDOWN, ticks, cooldown.durationTicks(), 0));
        return true;
    }

    @SuppressWarnings("null") // Registered attachment has a non-null boolean default.
    private static void castable(ServerPlayer player, boolean value) {
        if (player.getData(ModAttachments.CASTABLE) != value)
            player.setData(ModAttachments.CASTABLE, value);
    }

    private static void locked(ServerPlayer player) {
        CastingHudSync.publish(player, new CastingHudState(Phase.LOCKED, 0, 0));
    }

    /** Drop an interrupted charge; an existing weapon cooldown still runs. */
    public static void cancel(ServerPlayer player) {
        SpellSelection.cancel(player);
        castable(player, false);
        PENDING_USES.remove(player.getUUID());
        SESSIONS.remove(player.getUUID());
        if (!showCooldown(player))
            CastingHudSync.clear(player);
    }

    // #anchor Casting : Server Lifecycle
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player)
            tick(player);
    }

    public static void tick(ServerPlayer player) {
        SpellSelection.tick(player);
        if (!player.isAlive() || player.isSpectator()) {
            forget(player);
            return;
        }
        PendingUse pending = PENDING_USES.get(player.getUUID());
        if (pending != null && (!player.isUsingItem() || player.isShiftKeyDown()
            || player.getUsedItemHand() != pending.hand() || player.getUseItem() != pending.weapon()
            || player.getItemInHand(pending.hand()) != pending.weapon())) {
            PENDING_USES.remove(player.getUUID());
            pending = null;
        }
        if (showCooldown(player))
            return;
        if (pending != null) {
            // Start the charge clock now; time spent waiting never counts as charge.
            start(player, pending.hand(), pending.weapon());
        }
        Session session = SESSIONS.get(player.getUUID());
        if (session != null) {
            if (valid(player, session)) {
                display(player, session);
                CastingSounds.charging(player, elapsed(player, session.startTick()));
            } else
                cancel(player);
        } else if (!player.isUsingItem()) {
            CastingHudSync.clear(player);
        }
    }

    private static void forget(ServerPlayer player) {
        SpellSelection.cancel(player);
        castable(player, false);
        SESSIONS.remove(player.getUUID());
        COOLDOWNS.remove(player.getUUID());
        PENDING_USES.remove(player.getUUID());
        CastingHudSync.clear(player);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            forget(player);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            forget(player);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            cancel(player);
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        SESSIONS.clear();
        COOLDOWNS.clear();
        PENDING_USES.clear();
        SpellSelection.clear();
    }
}
