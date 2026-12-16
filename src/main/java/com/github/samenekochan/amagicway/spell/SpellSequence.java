package com.github.samenekochan.amagicway.spell;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import com.github.samenekochan.amagicway.soul.CastingHudSync;
import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
abstract class SpellSequence {
    private static final Map<UUID, SpellSequence> ACTIVE = new HashMap<>();

    abstract boolean advance(ServerPlayer player);

    private static void progress(ServerPlayer player, int elapsed, int total) {
        CastingHudSync.publish(player, CastingHudState.fromTicks(CastingHudState.Phase.SPELL_DURATION, elapsed, total, 0));
    }

    void finish() {}

    boolean release(ItemStack weapon) {
        return false;
    }

    static boolean active(ServerPlayer player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    static boolean tick(ServerPlayer player) {
        var sequence = ACTIVE.get(player.getUUID());
        if (sequence == null)
            return false;
        if (player.isShiftKeyDown() || !sequence.advance(player))
            stop(player);
        return true;
    }

    static void stop(ServerPlayer player) {
        var sequence = ACTIVE.remove(player.getUUID());
        if (sequence != null) {
            CastingService.castable(player, false);
            sequence.finish();
            CastingHudSync.clear(player);
        }
    }

    static void clear() {
        ACTIVE.values().forEach(SpellSequence::finish);
        ACTIVE.clear();
    }

    // #anchor Spells : Timed channels and follow-up interactions
    static boolean channel(ServerPlayer player, InteractionHand hand, AdvancedSpell spell, int duration, boolean requiresUse,
            java.util.function.IntPredicate action, Runnable onRelease) {
        if (active(player))
            return false;
        var stack = player.getItemInHand(hand);
        var pose = SpellPose.forSpell(spell);
        int total = Math.clamp(duration, 1, 72000);
        if (requiresUse)
            player.displayClientMessage(Component.translatable("message.amw.interact_spell"), true);
        ACTIVE.put(player.getUUID(), new SpellSequence() {
            int elapsed;

            @Override
            boolean advance(ServerPlayer caster) {
                if (requiresUse && (stack.isEmpty() || caster.getItemInHand(hand) != stack))
                    return false;
                boolean using = caster.isUsingItem() && caster.getUseItem() == stack;
                if (requiresUse)
                    CastingService.castable(caster, using);
                if (pose != SpellPose.NONE)
                    (requiresUse && !using ? SpellPose.NONE : pose).sync(caster, hand);
                if (!requiresUse || using) {
                    if (!action.test(elapsed++))
                        return false;
                }
                progress(caster, elapsed, total);
                return elapsed < total;
            }

            @Override
            boolean release(ItemStack weapon) {
                if (weapon != stack || elapsed == 0 || onRelease == null)
                    return false;
                onRelease.run();
                return true;
            }

            @Override
            void finish() {
                if (pose != SpellPose.NONE)
                    SpellPose.NONE.sync(player, hand);
                if (elapsed >= total && onRelease != null)
                    onRelease.run();
            }
        });
        return true;
    }

    // #anchor Spells : Hold for snowballs, release for additional fire bullets
    private static final class Burst extends SpellSequence {
        final ItemStack weapon;
        final InteractionHand hand;
        final boolean snow;
        final double fire;
        final int total;
        int shots;
        boolean pressed;

        Burst(ServerPlayer player, InteractionHand hand, int shots, boolean snow, double fire) {
            this.weapon = player.getItemInHand(hand);
            this.hand = hand;
            this.total = shots;
            this.shots = shots;
            this.snow = snow;
            this.fire = fire;
            player.displayClientMessage(Component.translatable("message.amw.interact_spell"), true);
        }

        boolean advance(ServerPlayer player) {
            if (weapon.isEmpty() || player.getItemInHand(hand) != weapon)
                return false;
            if (snow && pressed && player.isUsingItem() && player.getUseItem() == weapon) {
                var direction = player.getLookAngle();
                var ball = new Snowball(player.level(), player);
                ball.setPos(player.getEyePosition().add(direction));
                ball.shoot(direction.x, direction.y, direction.z, 1.8F, 3F);
                if (player.level().addFreshEntity(ball))
                    shots--;
            }
            progress(player, total - shots, total);
            return shots > 0;
        }
    }

    static void input(ServerPlayer player, ItemStack item, boolean pressed) {
        var sequence = ACTIVE.get(player.getUUID());
        if (!pressed && sequence != null && sequence.release(item)) {
            stop(player);
            return;
        }
        if (sequence instanceof Burst burst && item == burst.weapon) {
            if (burst.pressed && !pressed && !burst.snow && ElementalSpells.bullet(player, burst.fire)
                    && --burst.shots == 0)
                stop(player);
            burst.pressed = pressed;
            CastingService.castable(player, pressed);
        }
    }

    static boolean snowballs(ServerPlayer player, InteractionHand hand, int shots) {
        ACTIVE.put(player.getUUID(), new Burst(player, hand, shots, true, 0));
        return true;
    }

    static void bullets(ServerPlayer player, InteractionHand hand, int count, double fire) {
        ACTIVE.put(player.getUUID(), new Burst(player, hand, count, false, fire));
    }

    // #anchor Spells : Follow the caster without forcing a hotbar slot
    static boolean light(ServerPlayer player, InteractionHand hand) {
        var light = ElementalSpells.summon(player.serverLevel(), ModEntities.LIGHT_SOURCE.get(),
            player.getEyePosition(), 1200);
        if (light == null)
            return false;
        ACTIVE.put(player.getUUID(), new SpellSequence() {
            boolean advance(ServerPlayer caster) {
                if (!light.isAlive() || light.age() >= 1199)
                    return false;
                var forward = Vec3.directionFromRotation(0, caster.getYRot());
                var goal = caster.position().add(0, 2.2, 0).subtract(forward).add(forward.z * 1.5, 0, -forward.x * 1.5);
                var delta = goal.subtract(light.position());
                light.setDeltaMovement(delta.length() <= .2 ? Vec3.ZERO : delta.normalize().scale(Math.min(.5, delta.length())));
                var pos = light.blockPosition();
                var level = caster.serverLevel();
                if (level.isLoaded(pos) && level.isEmptyBlock(pos))
                    level.setBlockAndUpdate(pos, ModBlocks.LIGHT.get().defaultBlockState());
                progress(caster, (int) light.age(), 1199);
                return true;
            }

            void finish() {
                light.discard();
            }
        });
        return true;
    }

    // #anchor Spells : Lock the original aim point during the warning
    static boolean lightning(ServerPlayer player, Vec3 target) {
        int start = player.tickCount;
        ACTIVE.put(player.getUUID(), new SpellSequence() {
            boolean advance(ServerPlayer caster) {
                var level = caster.serverLevel();
                if (caster.tickCount - start < 10) {
                    progress(caster, caster.tickCount - start, 10);
                    for (int i = 0; i < 24; i++) {
                        double angle = Math.PI * i / 12;
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.x + Math.cos(angle) * 1.5,
                            target.y + .2, target.z + Math.sin(angle) * 1.5, 1, 0, 0, 0, 0);
                    }
                    return true;
                }
                var bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.setPos(target);
                    bolt.setCause(caster);
                    level.addFreshEntity(bolt);
                    level.sendParticles(CastingParticles.LIGHTNING_SHAKE.get(), target.x, target.y, target.z,
                        1, 0, 0, 0, 0);
                }
                return false;
            }
        });
        return true;
    }
}
