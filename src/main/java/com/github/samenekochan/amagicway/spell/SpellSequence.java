package com.github.samenekochan.amagicway.spell;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModSpells;
import com.github.samenekochan.amagicway.soul.SoulService;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import com.github.samenekochan.amagicway.soul.CastingHudSync;
import com.github.samenekochan.amagicway.entity.LightOrb;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.resources.ResourceLocation;
import com.github.samenekochan.amagicway.AMagicWay;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
abstract class SpellSequence {
    private static final Map<UUID, SpellSequence> ACTIVE = new HashMap<>();

    abstract boolean advance(ServerPlayer player);

    private static final class Scorch extends SpellSequence {
        final SpellCast cast;
        final int total;
        int remaining;

        Scorch(SpellCast cast) {
            this.cast = cast;
            total = remaining = (int) Math.ceil(1 + .5 * cast.power);
        }

        @Override
        boolean advance(ServerPlayer player) {
            if (remaining <= 0 || player.level() != cast.level)
                return false;
            progress(player, total - remaining, total);
            return true;
        }
    }

    static boolean scorch(SpellCast cast) {
        return ACTIVE.putIfAbsent(cast.player.getUUID(), new Scorch(cast)) == null;
    }

    static SpellCast consumeScorch(ServerPlayer owner) {
        if (ACTIVE.get(owner.getUUID()) instanceof Scorch active && active.remaining > 0
                && active.cast.player == owner && active.cast.level == owner.level()) {
            active.remaining--;
            return active.cast;
        }
        return null;
    }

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
            if (sequence instanceof Burst burst && !burst.snow)
                SpellPose.NONE.sync(player, burst.hand);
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
                    CastingService.castable(caster, using && spell != AdvancedSpell.INVISIBLE_BRIDGE);
                // Blood Drain updates its pose after checking whether this tick transferred health.
                if (pose != SpellPose.NONE && spell != AdvancedSpell.BLOOD_DRAIN)
                    (requiresUse && !using ? SpellPose.NONE : pose).sync(caster, hand);
                if (!requiresUse || using) {
                    if (!action.test(elapsed++))
                        return false;
                }
                if (spell != AdvancedSpell.INVISIBLE_BRIDGE)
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
            // A release burst already fired its first shot during the initial cast.
            this.total = snow ? shots : shots + 1;
            this.shots = shots;
            this.snow = snow;
            this.fire = fire;
            player.displayClientMessage(Component.translatable("message.amw.interact_spell"), true);
        }

        boolean advance(ServerPlayer player) {
            if (weapon.isEmpty() || player.getItemInHand(hand) != weapon)
                return false;
            if (!snow && pressed && (!player.isUsingItem() || player.getUseItem() != weapon)) {
                pressed = false;
                SpellPose.NONE.sync(player, hand);
            }
            if (snow && pressed && player.isUsingItem() && player.getUseItem() == weapon) {
                var direction = player.getLookAngle();
                var ball = new Snowball(player.level(), player);
                ball.setPos(player.getEyePosition().add(direction));
                ball.setDeltaMovement(ArrowSpells.spread(player, direction, .05).scale(1.8));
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
            if (burst.pressed && !pressed && !burst.snow && ElementalSpells.bullet(player, burst.fire)) {
                CastingSounds.playElements(player, ModSpells.FIRE_BULLET);
                if (--burst.shots == 0) {
                    stop(player);
                    return;
                }
                progress(player, burst.total - burst.shots, burst.total);
            }
            burst.pressed = pressed;
            // A queued bullet is already charged. Only snowballs repeat the casting loop.
            if (burst.snow)
                CastingService.castable(player, pressed);
            else
                (pressed ? SpellPose.INTERACT : SpellPose.NONE).sync(player, burst.hand);
        }
    }

    static boolean snowballs(ServerPlayer player, InteractionHand hand, int shots) {
        ACTIVE.put(player.getUUID(), new Burst(player, hand, shots, true, 0));
        return true;
    }

    static void bullets(ServerPlayer player, InteractionHand hand, int count, double fire) {
        var burst = new Burst(player, hand, count, false, fire);
        ACTIVE.put(player.getUUID(), burst);
        progress(player, 1, burst.total);
    }

    // #anchor Spells : Provoke
    static boolean provoke(SpellCast cast) {
        var player = cast.player;
        if (active(player))
            return false;
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        var jump = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (speed == null || jump == null)
            return false;
        var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "provoke");
        int total = cast.scaled(60, 20);
        speed.addTransientModifier(new AttributeModifier(id, -.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        jump.addTransientModifier(new AttributeModifier(id, -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        ACTIVE.put(player.getUUID(), new SpellSequence() {
            int elapsed;

            @Override
            boolean advance(ServerPlayer caster) {
                if (caster.serverLevel() != cast.level)
                    return false;
                SpellPose.RISE.sync(caster, cast.hand);
                SpellEffect.AREA_BOX.spawn(cast, caster.position().add(0, .01, 0));
                var focus = caster.position().add(0, 1, 0);
                for (var target : cast.near(caster.position(), 21)) {
                    if (target instanceof Animal || target instanceof net.minecraft.world.entity.decoration.ArmorStand
                            || target instanceof com.github.samenekochan.amagicway.entity.DecoyObelisk
                            || target instanceof com.github.samenekochan.amagicway.entity.IceSculpture)
                        continue;
                    var delta = focus.subtract(target.position());
                    var pull = delta.scale(.03 / (delta.length() + 1));
                    double lift = target.isInWater() ? .03 : target.onGround() && target.horizontalCollision ? .3 : 0;
                    if (target instanceof ServerPlayer other) {
                        other.push(pull.x * 22.5, lift * 5 - .6, pull.z * 22.5);
                        other.hurtMarked = true;
                    } else if (target instanceof Mob mob) {
                        mob.lookAt(caster, 180, 180);
                        mob.push(pull.x, lift, pull.z);
                    }
                }
                progress(caster, ++elapsed, total);
                return elapsed < total;
            }

            @Override
            void finish() {
                speed.removeModifier(id);
                jump.removeModifier(id);
                SpellPose.NONE.sync(player, cast.hand);
                cast.spell.startCooldown(cast);
            }
        });
        player.displayClientMessage(Component.translatable("message.amw.cancel_storm"), true);
        SpellEffect.PROVOKE_CIRCLE.spawn(cast, player.position().add(0, .5, 0));
        return true;
    }

    // #anchor Spells : Spider Climb, Everlasting Jump and Thunder Step
    static boolean movement(SpellCast cast, int duration) {
        var player = cast.player;
        if (active(player))
            return false;
        var movement = new Movement(cast, duration);
        ACTIVE.put(player.getUUID(), movement);
        player.setData(ModAttachments.MOVEMENT_SPELL, movement.trail ? MovementSpellInput.TRAIL
            : movement.step ? MovementSpellInput.STEP
            : movement.climb ? MovementSpellInput.CLIMB : MovementSpellInput.JUMP);
        player.displayClientMessage(Component.translatable("message.amw.cancel_storm"), true);
        return true;
    }

    static void movementInput(ServerPlayer player, byte keys) {
        if (ACTIVE.get(player.getUUID()) instanceof Movement movement && movement.cast.player == player) {
            if (!movement.climb && keys == MovementSpellInput.JUMP_DOWN && movement.keys == 0)
                movement.jumpRequested = true;
            movement.keys = keys;
        }
    }

    private static final class Movement extends SpellSequence {
        final SpellCast cast;
        final int duration;
        final boolean climb, step, trail;
        boolean thrust = true;
        int nextStep;
        final int slot;
        int elapsed;
        byte keys;
        boolean jumpRequested;

        Movement(SpellCast cast, int duration) {
            this.cast = cast;
            this.duration = duration;
            climb = cast.spell == AdvancedSpell.SPIDER_CLIMB;
            step = cast.spell == AdvancedSpell.THUNDER_STEP;
            trail = cast.spell == AdvancedSpell.BLAZING_TRAIL;
            slot = cast.player.getInventory().selected;
        }

        private boolean againstWall(ServerPlayer player) {
            int forward = ((keys & MovementSpellInput.FORWARD) != 0 ? 1 : 0)
                - ((keys & MovementSpellInput.BACK) != 0 ? 1 : 0);
            int left = ((keys & MovementSpellInput.LEFT) != 0 ? 1 : 0)
                - ((keys & MovementSpellInput.RIGHT) != 0 ? 1 : 0);
            if (forward == 0 && left == 0)
                return false;
            var direction = new Vec3(left, 0, forward).normalize().yRot(-player.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
            var feet = player.position().add(0, .02, 0);
            var hit = cast.level.clip(new ClipContext(feet, feet.add(direction.scale(.31)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            return hit.getType() == HitResult.Type.BLOCK && hit.getLocation().distanceToSqr(feet) < .31 * .31;
        }

        @Override
        boolean advance(ServerPlayer player) {
            if (trail) {
                if (player.level() != cast.level)
                    return false;
                if (jumpRequested) {
                    thrust = !thrust;
                    jumpRequested = false;
                }
                if (thrust) {
                    SpellEffect.BLAZING_TRAIL.spawn(cast, player.position());
                    player.setDeltaMovement(player.getLookAngle().multiply(.8, .24, .8));
                    for (var victim : cast.near(player.position(), 3))
                        cast.ignite(victim, cast.scaled(1, 1));
                } else if (!player.onGround()) {
                    player.setDeltaMovement(Vec3.ZERO);
                }
                player.hurtMarked = true;
                player.fallDistance = 0;
                progress(player, ++elapsed, duration);
                return elapsed < duration;
            }
            if (step) {
                if (player.level() != cast.level)
                    return false;
                if (elapsed >= nextStep && (jumpRequested || keys == MovementSpellInput.JUMP_DOWN)) {
                    nextStep = elapsed + 10;
                    BasicSpells.teleportAtView(player, 24 + 8 * cast.power, true);
                }
                jumpRequested = false;
                progress(player, ++elapsed, duration);
                return elapsed < duration;
            }
            if (!climb && player.getInventory().selected != slot) {
                player.getInventory().selected = slot;
                player.connection.send(new ClientboundSetCarriedItemPacket(slot));
            }
            if (climb && againstWall(player)) {
                var velocity = player.getDeltaMovement();
                player.setDeltaMovement(velocity.x, .15, velocity.z);
                player.hurtMarked = true;
                player.fallDistance = 0;
                SpellCast.buff(player, net.minecraft.world.effect.MobEffects.SLOW_FALLING, 1, 1);
            } else if (jumpRequested) {
                jumpRequested = false;
                if (!player.onGround()) {
                    player.jumpFromGround();
                    player.hurtMarked = true;
                    player.fallDistance = 0;
                }
            }
            progress(player, ++elapsed, duration);
            return elapsed < duration;
        }

        @Override
        void finish() {
            cast.player.setData(ModAttachments.MOVEMENT_SPELL, 0);
            if (!climb && !step && !trail)
                cast.spell.startCooldown(cast);
        }
    }

    // #anchor Spells : Convert Soul
    private static boolean canConvert(ServerPlayer player) {
        // XpTotal can disagree with the spendable level and bar after enchanting or /xp.
        return (player.experienceLevel > 0 || Math.round(player.experienceProgress * player.getXpNeededForNextLevel()) > 5)
            && SoulService.current(player) < SoulService.capacity(player);
    }

    static boolean convertSoul(ServerPlayer player, InteractionHand hand, int duration) {
        return heldBurst(player, hand, duration, () -> canConvert(player), () -> {
            int level = player.experienceLevel;
            float progress = player.experienceProgress;
            player.giveExperiencePoints(-5);
            if (player.experienceLevel == level && player.experienceProgress >= progress)
                return false;
            SoulService.add(player, 1);
            return true;
        });
    }

    static boolean heldBurst(ServerPlayer player, InteractionHand hand, int duration,
            BooleanSupplier ready, BooleanSupplier pulse) {
        return heldBurst(player, hand, duration, 4, ready, pulse);
    }

    static boolean heldBurst(ServerPlayer player, InteractionHand hand, int duration, int interval,
            BooleanSupplier ready, BooleanSupplier pulse) {
        if (active(player) || !ready.getAsBoolean())
            return false;
        int slot = player.getInventory().selected;
        // Bedrock's burstCast waits one interval and includes the pulse at countdown zero.
        int total = (duration / interval + 1) * interval;
        player.setData(ModAttachments.HOLDING_CAST, hand == InteractionHand.MAIN_HAND ? 1 : 2);
        player.displayClientMessage(Component.translatable("message.amw.cancel_storm"), true);
        ACTIVE.put(player.getUUID(), new SpellSequence() {
            int elapsed;

            @Override
            boolean advance(ServerPlayer caster) {
                if (!ready.getAsBoolean())
                    return false;
                if (caster.getInventory().selected != slot) {
                    caster.getInventory().selected = slot;
                    caster.connection.send(new ClientboundSetCarriedItemPacket(slot));
                }
                if (++elapsed % interval == 0 && !pulse.getAsBoolean())
                    return false;
                progress(caster, elapsed, total);
                return elapsed < total && ready.getAsBoolean();
            }

            @Override
            void finish() {
                player.setData(ModAttachments.HOLDING_CAST, 0);
            }
        });
        return true;
    }

    // #anchor Spells : Follow the caster without forcing a hotbar slot
    static boolean light(ServerPlayer player, InteractionHand hand) {
        var light = LightOrb.summon(player, null);
        if (light == null)
            return false;
        ACTIVE.put(player.getUUID(), new SpellSequence() {
            boolean advance(ServerPlayer caster) {
                if (!light.isAlive() || light.age() >= 1199)
                    return false;
                if (light.level() != caster.level())
                    return false;
                light.follow(caster);
                progress(caster, (int) light.age(), 1199);
                return true;
            }

            void finish() {
                light.discard();
            }
        });
        return true;
    }

    // #anchor Lightning Bolt : The warning stays at the original aim point. A living target can move.
    static boolean lightning(ServerPlayer player, BasicSpells.Target aim) {
        int start = player.tickCount;
        var level = player.serverLevel();
        var origin = aim.position();
        var entity = aim.entity();
        level.sendParticles(CastingParticles.EFFECTS.get(SpellEffect.AREA_CIRCLE_BLAST).get(),
            origin.x, origin.y + .2, origin.z, 1, 0, 0, 0, 0);
        ACTIVE.put(player.getUUID(), new SpellSequence() {
            boolean advance(ServerPlayer caster) {
                if (caster.level() != level || entity != null && (!entity.isAlive() || entity.level() != level))
                    return false;
                if (caster.tickCount - start < 10) {
                    progress(caster, caster.tickCount - start, 10);
                    return true;
                }
                var target = entity == null ? origin : entity.position();
                var bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.setPos(target);
                    bolt.setCause(caster);
                    level.addFreshEntity(bolt);
                    level.sendParticles(CastingParticles.EFFECTS.get(SpellEffect.LIGHTNING_CAST_IMPACT).get(),
                        target.x, target.y + 1, target.z, 1, 0, 0, 0, 0);
                    level.sendParticles(CastingParticles.LIGHTNING_SHAKE.get(), target.x, target.y, target.z,
                        1, 0, 0, 0, 0);
                }
                return false;
            }
        });
        return true;
    }
}
