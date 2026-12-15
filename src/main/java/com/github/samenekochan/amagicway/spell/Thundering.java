package com.github.samenekochan.amagicway.spell;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModSpells;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// #anchor Spell : Thundering
@SuppressWarnings("null")
final class Thundering {
    static final int DURATION = 300;
    private static final int INTERVAL = 7, JUMP_DELAY = 5, RANGE = 7;
    private static final Map<UUID, Thundering> ACTIVE = new HashMap<>();
    private final int start, slot;
    private final float damage;
    private int lastTick = 0;
    private LivingEntity first;

    private Thundering(ServerPlayer player) {
        start = player.tickCount;
        slot = player.getInventory().selected;
        damage = (float) (2 + BasicSpells.bonus(player, ModSpells.THUNDERING, "thunder_magic"));
    }

    static boolean start(ServerPlayer player, InteractionHand hand) {
        if (ACTIVE.containsKey(player.getUUID()))
            return false;
        ACTIVE.put(player.getUUID(), new Thundering(player));
        player.setData(ModAttachments.HOLDING_CAST, hand == InteractionHand.MAIN_HAND ? 1 : 2);
        player.displayClientMessage(Component.translatable("message.amw.cancel_storm"), true);
        return true;
    }

    static boolean active(ServerPlayer player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    static boolean stop(ServerPlayer player) {
        if (ACTIVE.remove(player.getUUID()) == null)
            return false;
        player.setData(ModAttachments.HOLDING_CAST, 0);
        return true;
    }

    static void clear() {
        ACTIVE.clear();
    }

    // Return true only when this tick ended the channel.
    static boolean tick(ServerPlayer player) {
        var storm = ACTIVE.get(player.getUUID());
        if (storm == null)
            return false;
        int elapsed = player.tickCount - storm.start;
        if (player.isShiftKeyDown() || elapsed >= DURATION)
            return stop(player);
        if (player.getInventory().selected != storm.slot) {
            player.getInventory().selected = storm.slot;
            player.connection.send(new ClientboundSetCarriedItemPacket(storm.slot));
        }
        if (elapsed > storm.lastTick) {
            storm.lastTick = elapsed;
            storm.pulse(player, elapsed);
        }
        return false;
    }

    private void pulse(ServerPlayer player, int elapsed) {
        if (elapsed % INTERVAL == 0) {
            first = target(player, player);
            if (first != null) {
                strike(player, player, first, damage);
            } else {
                var random = player.getRandom();
                var spread = new Vec3(random.nextDouble() * 2 - 1, random.nextDouble() * 2 - 1,
                    random.nextDouble() * 2 - 1);
                var direction = player.getLookAngle().scale(.2).add(spread.scale(.8));
                arc(player, player.getEyePosition().add(direction.scale(2.01)).add(0, 1, 0));
            }
        } else if (elapsed % INTERVAL == JUMP_DELAY && first != null) {
            if (first.isAlive() && first.level() == player.level()) {
                var second = target(player, first);
                if (second != null)
                    strike(player, first, second, damage / 2);
            }
            first = null;
        }
    }

    private static LivingEntity target(ServerPlayer player, LivingEntity source) {
        var candidates = player.level().getEntitiesOfClass(LivingEntity.class, source.getBoundingBox().inflate(RANGE),
            entity -> entity != player && entity != source && entity.isAlive() && !entity.isSpectator()
                && !(entity instanceof ArmorStand) && source.distanceToSqr(entity) <= RANGE * RANGE
                && (!(entity instanceof Player other) || !other.isCreative() && player.canHarmPlayer(other)));
        return candidates.isEmpty() ? null : candidates.getFirst();
    }

    private static void strike(ServerPlayer player, LivingEntity source, LivingEntity target, float amount) {
        arc(source, target.position().add(0, 1, 0));
        target.hurt(player.damageSources().indirectMagic(source, player), amount);
        player.serverLevel().sendParticles(CastingParticles.THUNDER_IMPACT.get(), target.getX(), target.getEyeY(),
            target.getZ(), 1, 0, 0, 0, 0);
    }

    private static void arc(LivingEntity from, Vec3 destination) {
        var origin = from.getEyePosition();
        var delta = destination.subtract(origin);
        var effect = ModEntities.THUNDER_EFFECT.get().create(from.level());
        if (effect == null)
            return;
        float yaw = (float) Math.atan2(-delta.x, delta.z) * Mth.RAD_TO_DEG;
        float pitch = (float) -Math.atan2(delta.y, delta.horizontalDistance()) * Mth.RAD_TO_DEG;
        effect.moveTo(origin, yaw, pitch);
        from.level().addFreshEntity(effect);
    }
}
