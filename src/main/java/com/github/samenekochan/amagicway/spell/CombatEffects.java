package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
final class CombatEffects {
    private static final class Attack {
        final SpellCast cast;
        final java.util.Set<LivingEntity> linked = new java.util.HashSet<>();
        int hits;

        Attack(SpellCast cast) {
            this.cast = cast;
            hits = switch (cast.spell) {
                case ELECTROCUTE -> (int) Math.ceil(2 + 3 * cast.power);
                case GRAVITY_PULL_ATTACK -> (int) Math.ceil(2 + cast.power);
                default -> -1;
            };
        }
    }

    private static final Map<ServerPlayer, Attack> ATTACKS = new HashMap<>();
    private static final Map<ServerPlayer, SpellCast> SHIELDS = new HashMap<>();
    private static final Map<ServerPlayer, LivingEntity> LINKS = new HashMap<>();

    private CombatEffects() {}

    record Guidance(LivingEntity target, double mix, long end) {
        Vec3 steer(Vec3 position, Vec3 velocity) {
            if (!target.isAlive() || target.level().getGameTime() >= end || velocity.lengthSqr() < .01)
                return velocity;
            var delta = target.position().add(0, 1, 0).subtract(position);
            return velocity.lerp(delta.scale(1 / (delta.length() + .1)), mix);
        }
    }

    private static final Map<ServerPlayer, Guidance> GUIDANCE = new HashMap<>();

    static Guidance guidance(ServerPlayer player) {
        var guide = GUIDANCE.get(player);
        return guide != null && guide.target.level() == player.level() && guide.target.isAlive()
            && player.level().getGameTime() < guide.end ? guide : null;
    }

    @SubscribeEvent
    static void onLaunch(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || event.loadedFromDisk()
                || !(event.getEntity() instanceof net.minecraft.world.entity.projectile.Projectile projectile)
                || !(projectile.getOwner() instanceof ServerPlayer owner))
            return;
        ArrowSpells.enchant(owner, projectile);
        var guide = guidance(owner);
        if (guide == null)
            return;
        SpellTimeline.run(owner, (int) (guide.end - owner.level().getGameTime()), age -> {
            if (!projectile.isAlive() || projectile.level() != owner.level() || projectile.getOwner() != owner
                    || guide != guidance(owner) || projectile.getDeltaMovement().lengthSqr() < .01)
                return false;
            if (age % 4 == 0) {
                projectile.setDeltaMovement(guide.steer(projectile.position(), projectile.getDeltaMovement()));
                projectile.hasImpulse = true;
            }
            return true;
        }, () -> {});
    }

    static boolean cast(SpellCast c) {
        var player = c.player;
        if (c.spell == TARGETING_SHOOT || c.spell == ALTERNATE_DAMAGE) {
            boolean mark = c.spell == TARGETING_SHOOT;
            var target = mark ? c.near(c.aim(64), 3).stream().findFirst().orElse(null) : c.target(64);
            if (target == null)
                return false;
            if (mark) {
                int duration = c.scaled(145, 80);
                var guide = new Guidance(target, Math.clamp(.4 + .05 * c.power, .4, .9),
                    c.level.getGameTime() + duration);
                if (GUIDANCE.putIfAbsent(player, guide) != null)
                    return false;
                PrivateMarkers.show(player, java.util.List.of(target), duration);
                SpellTimeline.run(player, duration, age -> target.isAlive() && target.level() == c.level,
                    () -> GUIDANCE.remove(player, guide));
                return true;
            }
            if (LINKS.putIfAbsent(player, target) != null)
                return false;
            SpellTimeline.run(player, 300, age -> {
                if (age % 4 == 0)
                    c.particles(ParticleTypes.SOUL, target.getEyePosition(), .2, 2);
                return target.isAlive() && target.level() == c.level;
            }, () -> LINKS.remove(player, target));
        } else if (c.spell == AEGIS) {
            SHIELDS.put(player, c);
            var shield = ElementalSpells.summon(c.level, ModEntities.AEGIS_AURA.get(), player.getEyePosition(), 400);
            SpellTimeline.run(player, 400, age -> {
                if (shield != null)
                    shield.setPos(player.getEyePosition());
                return SHIELDS.get(player) == c;
            }, () -> {
                SHIELDS.remove(player, c);
                if (shield != null)
                    shield.discard();
            });
        } else if (c.spell == BURNING_SLASH) {
            if (!c.channel(4, false, age -> true))
                return false;
            var start = player.position().add(0, 1.25, 0);
            var forward = Vec3.directionFromRotation(0, player.getYRot());
            c.level.sendParticles(CastingParticles.BURNING_SLASH.get(), start.x, start.y, start.z, 0,
                forward.x, 0, forward.z, 1);
            for (var e : c.near(c.origin, 6)) {
                SpellCast.attract(e, c.origin.add(0, -1, 0), 0, -1.25);
                if (!e.isOnFire())
                    e.hurt(c.level.damageSources().inFire(), (float) ((2 + c.power) / 3));
                e.igniteForSeconds((float) (2 + c.power));
            }
        } else {
            var attack = new Attack(c);
            if (ATTACKS.putIfAbsent(player, attack) != null)
                return false;
            int duration = switch (c.spell) {
                case POISONUS_ATTACK -> c.scaled(200, 60);
                case CHAIN_DAMAGE -> c.scaled(200, 40);
                default -> 72000;
            };
            SpellTimeline.run(player, duration, age -> ATTACKS.get(player) == attack
                && (c.spell == POISONUS_ATTACK || !player.isShiftKeyDown()), () -> finish(attack));
        }
        return true;
    }

    @SubscribeEvent
    static void guard(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().getEntity() == null
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        if (SHIELDS.containsKey(player)) {
            event.setCanceled(true);
            return;
        }
        var other = LINKS.get(player);
        if (other != null && other.isAlive() && other.level() == player.level()) {
            // Unattributed magic cannot trigger a second link.
            if (other.hurt(player.damageSources().magic(), event.getAmount()))
                event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void attack(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                || event.getNewDamage() <= 0)
            return;
        var attack = ATTACKS.get(player);
        var target = event.getEntity();
        if (attack == null || !attack.cast.enemy(target))
            return;
        var c = attack.cast;
        switch (c.spell) {
            case ELECTROCUTE -> {
                Thundering.arc(player, target.getEyePosition());
                c.damage(target, 2 + c.power);
                SpellTimeline.run(player, 5, age -> {
                    if (age < 5)
                        return true;
                    if (target.level() == c.level)
                        c.near(target.position(), 7).stream().filter(e -> e != target).findFirst().ifPresent(e -> {
                            Thundering.arc(target, e.getEyePosition());
                            c.damage(e, 1 + .5 * c.power);
                        });
                    return false;
                }, () -> {});
            }
            case GRAVITY_PULL_ATTACK -> pull(c, target);
            case POISONUS_ATTACK -> target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                MobEffects.POISON, c.scaled(30, 10),
                Math.clamp((int) (.4 * BasicSpells.bonus(player, c.spell.definition, "dark_magic")), 0, 255)));
            case CHAIN_DAMAGE -> {
                attack.linked.removeIf(e -> !e.isAlive() || e.level() != c.level);
                for (var other : attack.linked) {
                    if (other == target || !c.enemy(other))
                        continue;
                    c.line(ParticleTypes.WITCH, target.getEyePosition(), other.getEyePosition());
                    c.damage(other, event.getNewDamage() * (.1 + .09 * c.power));
                }
                attack.linked.add(target);
            }
            default -> throw new IllegalStateException(c.spell.name());
        }
        if (attack.hits > 0 && --attack.hits == 0)
            finish(attack);
    }

    private static void finish(Attack attack) {
        var c = attack.cast;
        if (ATTACKS.remove(c.player, attack) && c.spell != POISONUS_ATTACK)
            c.spell.startCooldown(c);
    }

    private static void pull(SpellCast c, LivingEntity target) {
        SpellTimeline.run(c.player, 20, age -> {
            if (!target.isAlive() || target.level() != c.level)
                return false;
            pullTick(c, target.position(), target);
            return true;
        }, () -> {});
    }

    static void pull(SpellCast c, Vec3 center) {
        c.repeat(20, 1, age -> pullTick(c, center, null));
    }

    private static void pullTick(SpellCast c, Vec3 center, LivingEntity anchor) {
        c.particles(ParticleTypes.REVERSE_PORTAL, center, 1, 6);
        for (var entity : c.near(center, 4))
            if (entity != anchor)
                SpellCast.attract(entity, center.add(0, -1, 0), 0, 1.25);
    }
}
