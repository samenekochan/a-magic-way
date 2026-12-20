package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import static com.github.samenekochan.amagicway.spell.SpellCast.*;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
final class RangedSpells {
    private RangedSpells() {}

    static boolean cast(SpellCast c) {
        var p = c.player;
        var start = p.getEyePosition().add(c.look);
        switch (c.spell) {
            case WIND_CHARGE -> {
                var wind = new WindCharge(p, c.level, start.x, start.y, start.z);
                wind.shoot(c.look.x, c.look.y, c.look.z, .9F, 0);
                return c.level.addFreshEntity(wind);
            }
            case THUNDERING_ARROW -> { return ThunderShots.arrow(p, c.look); }
            case EXPLODING_TNT, CHAINING_TNT -> {
                var tnt = tnt(c, start, c.look.scale(1.1), 80);
                if (c.spell == CHAINING_TNT)
                    SpellTimeline.run(p, 75, age -> {
                        if (tnt.isRemoved())
                            return false;
                        if (age == 75)
                            for (int i = 0; i < 4; i++)
                                tnt(c, tnt.position(), circle(i * Math.PI / 2, .45).add(0, .4, 0), 40);
                        return true;
                    }, () -> {});
            }
            case MACHINE_GUN_ARROW -> {
                return c.channel(c.scaled(30, 10), true, age -> {
                    arrow(c, p.getEyePosition(), p.getLookAngle(), 1.4F, 5);
                    return true;
                });
            }
            case ARROW_BURST -> {
                for (int i = 0; i < Math.min(64, c.scaled(2, 1)); i++)
                    arrow(c, start, c.look, (float) Math.min(5, 1.3 + .15 * c.power), 6);
            }
            case ARROW_RAIN -> {
                Vec3 end = c.aim(16 + 4 * c.power);
                c.repeat(40, 2, age -> arrow(c, c.origin.lerp(end, age / 40.0).add(0, 10, 0),
                    new Vec3(0, -1, 0), 2.9F, 3));
            }
            case METEOR_RAIN -> {
                var center = c.aim(48);
                int interval = c.scaled(10, -1);
                float rotation = (float) Math.toRadians(180 - p.getYRot());
                int duration = 10 + c.scaled(180, 20);
                return c.channel(duration, false, age -> {
                    if (age == 0)
                        for (int i = 0; i < 60; i++)
                            c.particles(ParticleTypes.FLAME, center.add(circle(i * Math.TAU / 60, 15)).add(0, 1.1, 0), 0, 1);
                    if (age >= 10 && (age - 10) % interval == 0) {
                        meteorWave(c, center, rotation);
                        c.particles(CastingParticles.METEOR_WAVE.get(), center, 0, 1);
                    }
                    if (age == duration - 1)
                        c.particles(CastingParticles.METEOR_END.get(), center, 0, 1);
                    return true;
                });
            }
            case VOID_SWARM -> {
                return c.channel(c.scaled(10, 5) * 5, false, age -> {
                    if (age % 5 == 0)
                        fan(c, p.getEyePosition(), p.getLookAngle(), 3, .15, 180);
                    return true;
                });
            }
            case ICE_SHARD -> fan(c, start, c.look, 3, 1.8, 100);
            case MULTIPLE_FIRE_BULLET -> fan(c, start, c.look, Math.min(32, c.scaled(3, 1)), .1 + .1 * c.power, 100);
            case ATOMIC_DESTRUCTION -> launch(c, c.aim(72).add(0, 16, 0), new Vec3(0, -.045, 0), 300);
            case LEVITATE -> launch(c, start, c.look.scale(.4), 40);
            case EXPLOSION -> launch(c, start, c.look.scale(.3 + .1 * c.power), 80);
            case MAGIC_LASSO -> launch(c, start, c.look.scale(.6), 40);
            case MAGNETISM -> launch(c, start, c.look.scale(.9), 30);
            case BUBBLE_RUSH -> c.repeat(90, 2, age ->
                launch(c, p.getEyePosition(), p.getLookAngle().scale(1.6), 40));
            case THROWING_ANCOR -> launch(c, start, c.look.scale(.4 + .1 * c.power), 50);
            case CHARGED_ANCOR -> launch(c, start, c.look.scale(1.6), 60);
            case ICE_BRANCH -> launch(c, start, c.look.scale(1.3), 10);
            case POSSESION -> launch(c, start, c.look.scale(.85), 100);
            case ICE_BOUNCE -> launch(c, start, c.look.scale(.5), 600);
            case ICICLE_BOMB -> launch(c, start, c.look.scale(1.8), 100);
            case FIREFLIES_SOUL -> launch(c, start, c.look.scale(.15), 100);
            case BUBBLE_TRAP -> launch(c, start, c.look.scale(.6 + .1 * c.power), 200);
            case TOXIC_FLOOD -> launch(c, start, c.look.scale(.75), 30);
            case WIND_PROJECTILE -> launch(c, start, c.look.scale(.5 + .1 * c.power), 40);
            case POLTERGEIST -> launch(c, start, c.look.scale(.9), 40);
            case ARMADILLO_SPINNER -> launch(c, start, c.look, 200);
            case MAGICAL_SWORD -> {
                var sword = ModEntities.MAGICAL_SWORD.get().create(c.level);
                if (sword == null)
                    return false;
                sword.launch(p, SpellTimeline.swordRecall(p));
                return c.level.addFreshEntity(sword);
            }
            case GRAVITY_PULL_ARROW, EXPLOSIVE_ARROW, HEALING_ARROW, GUSTING_ARROW, SCORCHING_SHOOT,
                    RICOCHET_TRIDENT -> launch(c, start, c.look.scale(2.9), 200);
            default -> throw new IllegalStateException(c.spell.name());
        }
        return true;
    }

    // Column/row offsets from the center of each five-by-five formation.
    private static final int[][] METEORS = {
        {-2, 0, -1, 2, 1, 2},
        {1, -2, -2, 0, 0, 0, -1, 2},
        {0, -2, -2, -1, 2, 0, 0, 2},
        {-2, -2, 1, -1, -1, 0, -2, 2}
    };
    private static final double[] MIN_SPEED = {.3, .5, .6, .4};

    private static void meteorWave(SpellCast c, Vec3 center, float rotation) {
        var random = c.player.getRandom();
        int pattern = random.nextInt(METEORS.length);
        int[] offsets = METEORS[pattern];
        double speed = MIN_SPEED[pattern] + random.nextDouble() * (1 - MIN_SPEED[pattern]);
        for (int i = 0; i < offsets.length; i += 2) {
            var start = center.add(new Vec3(4 * offsets[i], 20, 4 * offsets[i + 1]).yRot(rotation));
            if (!c.level.isLoaded(BlockPos.containing(start)))
                continue;
            var ball = ModEntities.MAGIC_FIREBALL.get().create(c.level);
            if (ball != null) {
                ball.setOwner(c.player);
                ball.setPos(start);
                ball.setDeltaMovement(center.add(0, -20, 0).subtract(start).normalize().scale(speed));
                c.level.addFreshEntity(ball);
            }
        }
    }

    private static PrimedTnt tnt(SpellCast c, Vec3 at, Vec3 velocity, int fuse) {
        var tnt = new PrimedTnt(c.level, at.x, at.y, at.z, c.player);
        tnt.setDeltaMovement(velocity);
        tnt.setFuse(fuse);
        c.level.addFreshEntity(tnt);
        return tnt;
    }

    private static void arrow(SpellCast c, Vec3 at, Vec3 direction, float speed, float spread) {
        var arrow = new Arrow(c.level, c.player, Items.ARROW.getDefaultInstance(), null);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.setPos(at);
        arrow.shoot(direction.x, direction.y, direction.z, speed, spread);
        if (c.level.addFreshEntity(arrow))
            SpellTimeline.run(c.player, 200, age -> arrow.isAlive(), arrow::discard);
    }

    private static void fan(SpellCast c, Vec3 start, Vec3 direction, int count, double speed, int duration) {
        for (int i = 0; i < count; i++)
            launch(c, start, direction.yRot((i - (count - 1) / 2F) * .15F).scale(speed), duration);
    }

    private static void launch(SpellCast c, Vec3 start, Vec3 velocity, int lifetime) {
        var flight = new Flight(c, start, velocity, lifetime);
        var type = switch (c.spell) {
            case CHARGED_ANCOR -> ModEntities.CHARGED_ANCOR.get();
            case THROWING_ANCOR -> ModEntities.ANCOR.get();
            case FIREFLIES_SOUL -> ModEntities.FIREFLIES_SOUL.get();
            default -> null;
        };
        if (type == null) {
            SpellTimeline.run(c.player, lifetime, flight::tick, () -> {});
            return;
        }
        var model = ElementalSpells.summon(c.level, type, start, lifetime);
        SpellTimeline.run(c.player, lifetime, age -> {
            boolean active = flight.tick(age);
            if (model != null) {
                model.setPos(flight.pos);
                model.setYRot((float) Math.toDegrees(Math.atan2(-flight.velocity.x, flight.velocity.z)));
                model.setXRot((float) -Math.toDegrees(Math.atan2(flight.velocity.y, flight.velocity.horizontalDistance())));
            }
            return active;
        }, () -> {
            if (model != null)
                model.discard();
        });
    }

    // #anchor Projectiles : Sweep the full segment, clipping at the first solid block
    private static final class Flight {
        final SpellCast c;
        final int lifetime;
        final CombatEffects.Guidance guide;
        final Set<Integer> hits = new HashSet<>();
        Vec3 pos;
        Vec3 velocity;
        int bounces;

        Flight(SpellCast c, Vec3 pos, Vec3 velocity, int lifetime) {
            this.c = c;
            this.pos = pos;
            this.velocity = velocity;
            this.lifetime = lifetime;
            guide = CombatEffects.guidance(c.player);
        }

        boolean tick(int age) {
            if (!c.level.isLoaded(BlockPos.containing(pos)) || !c.level.getWorldBorder().isWithinBounds(BlockPos.containing(pos)))
                return false;
            if (guide != null && age % 4 == 0 && guide == CombatEffects.guidance(c.player))
                velocity = guide.steer(pos, velocity);
            Vec3 next = pos.add(velocity);
            var block = c.level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, c.player));
            var end = block.getLocation();
            var hit = ProjectileUtil.getEntityHitResult(c.player, pos, end, new AABB(pos, end).inflate(1),
                e -> e instanceof LivingEntity living && e.isPickable() && !hits.contains(e.getId()) && c.enemy(living),
                end.distanceToSqr(pos));
            var direct = hit == null ? null : (LivingEntity) hit.getEntity();
            var point = hit == null ? end : hit.getLocation();
            ParticleOptions trail = switch (c.spell) {
                case ICE_BOUNCE, ICE_SHARD, ICE_BRANCH, ICICLE_BOMB -> ParticleTypes.SNOWFLAKE;
                case MULTIPLE_FIRE_BULLET, SCORCHING_SHOOT, EXPLOSION, FIREFLIES_SOUL -> ParticleTypes.FLAME;
                case VOID_SWARM, ATOMIC_DESTRUCTION -> ParticleTypes.REVERSE_PORTAL;
                case BUBBLE_RUSH, BUBBLE_TRAP -> ParticleTypes.BUBBLE_POP;
                case WIND_PROJECTILE, GUSTING_ARROW -> ParticleTypes.CLOUD;
                case TOXIC_FLOOD -> ParticleTypes.SNEEZE;
                default -> ParticleTypes.CRIT;
            };
            c.particles(trail, point, .1, 5);
            if (c.spell == GUSTING_ARROW)
                for (var e : c.near(point, 7))
                    push(e, e.position().subtract(point).normalize().scale(.6));
            if (c.spell == ICE_BRANCH && age % 2 == 0)
                c.freeze(point, 3, c.scaled(120, 50));
            if (c.spell == TOXIC_FLOOD && age % 3 == 0)
                AreaSpells.poison(c, c.floor(point), 4, 600);
            if (hit == null && block.getType() == HitResult.Type.MISS && age < lifetime) {
                pos = next;
                return true;
            }
            if (direct != null)
                hits.add(direct.getId());
            impact(c, point, direct);
            if (age >= lifetime || ++bounces >= 12)
                return false;
            if (c.spell == RICOCHET_TRIDENT) {
                var target = c.near(point, 12).stream().filter(e -> !hits.contains(e.getId())).findFirst().orElse(null);
                if (target == null)
                    return false;
                velocity = target.getEyePosition().subtract(point).normalize().scale(2.9);
            } else if (c.spell == VOID_SWARM || c.spell == ICE_BOUNCE || c.spell == ARMADILLO_SPINNER) {
                var normal = hit == null ? Vec3.atLowerCornerOf(block.getDirection().getNormal()) : velocity.normalize();
                velocity = velocity.subtract(normal.scale(2 * velocity.dot(normal)));
            } else
                return false;
            pos = point.add(velocity.normalize().scale(.05));
            return true;
        }
    }

    private static void impact(SpellCast c, Vec3 point, LivingEntity direct) {
        switch (c.spell) {
            case LEVITATE, BUBBLE_RUSH, BUBBLE_TRAP -> {
                int duration = c.spell == LEVITATE ? 100 : c.spell == BUBBLE_RUSH ? 270 : c.scaled(200, 15);
                for (var e : c.near(point, c.spell == LEVITATE ? 5 : 2)) {
                    buff(e, MobEffects.LEVITATION, duration, 0);
                    if (c.spell != LEVITATE) {
                        buff(e, MobEffects.MOVEMENT_SLOWDOWN, duration, 255);
                        TimedSpellEntity.enclose(c.level, e, duration, c.spell == BUBBLE_RUSH);
                    }
                }
            }
            case EXPLOSION, EXPLOSIVE_ARROW, ATOMIC_DESTRUCTION -> {
                double radius = c.spell == EXPLOSION ? .3 + .3 * c.power :
                    c.spell == EXPLOSIVE_ARROW ? c.scaled(3, .5) : 32 + c.power * 4;
                c.level.explode(c.player, point.x, point.y, point.z, (float) Math.min(c.spell == ATOMIC_DESTRUCTION ? 64 : 32, radius),
                    c.spell == ATOMIC_DESTRUCTION,
                    Level.ExplosionInteraction.MOB);
            }
            case MAGIC_LASSO, MAGNETISM, GRAVITY_PULL_ARROW -> {
                if (c.spell == GRAVITY_PULL_ARROW) {
                    CombatEffects.pull(c, point);
                    break;
                }
                if (c.spell == MAGNETISM) {
                    c.near(point, 2).stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(point)))
                        .ifPresent(anchor -> SpellTimeline.run(c.player, 200, age -> {
                            if (!anchor.isAlive() || anchor.level() != c.level)
                                return false;
                            for (var e : c.near(anchor.position(), 12))
                                if (e != anchor)
                                    attract(e, anchor.position().add(0, 1, 0), 2, .2 + .2 * c.power);
                            return true;
                        }, () -> {}));
                } else {
                    SpellEffect.MAGIC_SWIRL.spawn(c, point.add(0, 1, 0));
                    var green = new net.minecraft.core.particles.DustParticleOptions(
                        new org.joml.Vector3f(.49F, .91F, .4F), .65F);
                    for (var e : c.near(point, 4))
                        SpellTimeline.run(c.player, 400, age -> {
                            if (!c.enemy(e) || e.level() != c.level)
                                return false;
                            attract(e, c.player.position().add(0, 2, 0), 8, 1);
                            if (age % 4 == 0)
                                c.line(green, e.getEyePosition(), c.player.getEyePosition());
                            return true;
                        }, () -> {});
                }
            }
            case CHARGED_ANCOR -> c.repeat(c.scaled(350, 10), 10, age -> {
                c.particles(ParticleTypes.ELECTRIC_SPARK, point, .4, 10);
                c.near(point, 7).stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(point)))
                    .ifPresent(e -> c.lightning(e.position()));
            });
            case THROWING_ANCOR, WIND_PROJECTILE, ARMADILLO_SPINNER -> {
                c.particles(ParticleTypes.GUST, point, .7, 2);
                for (var e : c.near(point, c.spell == WIND_PROJECTILE ? 3 + .33 * c.power : 3)) {
                    push(e, e.position().subtract(point).add(0, .5, 0).normalize().scale(1.5));
                    if (c.spell != WIND_PROJECTILE)
                        c.damage(e, c.spell == THROWING_ANCOR ? 5 : 2);
                }
            }
            case ICE_SHARD, ICE_BRANCH, ICE_BOUNCE -> {
                if (c.spell == ICE_SHARD)
                    SpellCircle.ICE_SHARD.spawn(c, c.floor(point));
                c.freeze(point, c.spell == ICE_SHARD ? 5 : 4, c.spell == ICE_SHARD ? 305 : c.scaled(60, 90));
            }
            case ICICLE_BOMB -> {
                for (int i = 0; i < 12; i++) {
                    var ice = ModEntities.MAGIC_ICICLE.get().create(c.level);
                    if (ice != null) {
                        ice.setOwner(c.player);
                        ice.configure(c.power, 0, false);
                        ice.setPos(point.add(0, .2, 0));
                        ice.setDeltaMovement(circle(i * Math.TAU / 12, .8).add(0, .35, 0));
                        c.level.addFreshEntity(ice);
                    }
                }
            }
            case POSSESION, POLTERGEIST -> {
                var target = direct == null ? c.near(point, 2).stream().findFirst().orElse(null) : direct;
                if (target != null) {
                    boolean control = c.spell == POSSESION;
                    SpellTimeline.run(c.player, control ? c.scaled(600, 60) : c.scaled(200, 40), age -> {
                        if (!c.enemy(target) || target.level() != c.level || c.player.isShiftKeyDown())
                            return false;
                        var look = c.player.getLookAngle();
                        var delta = control ? look.scale(.35) :
                            c.player.getEyePosition().add(look.scale(5)).subtract(target.position()).scale(.25);
                        target.setDeltaMovement(delta.length() > 1 ? delta.normalize() : delta);
                        target.hurtMarked = true;
                        target.setYRot(c.player.getYRot());
                        return true;
                    }, () -> {});
                }
            }
            case FIREFLIES_SOUL -> c.repeat(200, 10, age -> {
                var center = direct != null && direct.isAlive() && direct.level() == c.level ? direct.position() : point;
                c.particles(ParticleTypes.FLAME, center, .8, 12);
                c.near(center, 5).forEach(e -> e.igniteForSeconds(7));
            });
            case TOXIC_FLOOD -> AreaSpells.poison(c, c.floor(point), 4, 600);
            case MULTIPLE_FIRE_BULLET, SCORCHING_SHOOT -> {
                c.particles(CastingParticles.FIRE_IMPACT.get(), point, 0, 1);
                for (var e : c.near(point, c.spell == SCORCHING_SHOOT ? 7 : 2))
                    e.igniteForSeconds(c.spell == SCORCHING_SHOOT ? c.scaled(2, 1) : 4);
            }
            case HEALING_ARROW -> c.repeat(200, 4, age -> c.heal(point, 4, .2 + .2 * c.power, false));
            case VOID_SWARM, RICOCHET_TRIDENT, GUSTING_ARROW -> {
                if (direct != null)
                    c.damage(direct, c.spell == VOID_SWARM ? 2 : 8);
            }
            default -> throw new IllegalStateException(c.spell.name());
        }
    }
}
