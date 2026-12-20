package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import static com.github.samenekochan.amagicway.spell.SpellCast.*;
import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
final class AreaSpells {
    private AreaSpells() {}

    static boolean cast(SpellCast c) {
        var center = switch (c.spell) {
            case SOUL_DEVOUR, TURN_UNDEAD, ABSOLUTE_AREA, FIRE_OBELISK_AREA, DEVINE_JUDGEMENT,
                AREA_HEALS, TOXIC_STEP, SCORCH -> c.origin;
            case MAGIC_SHIELD -> c.origin.add(c.look.multiply(1, 0, 1).normalize().scale(2));
            case WATER_FOUNTAIN, BURNING_WALL -> c.floor(c.aim(16));
            case CUMULONIMBUS -> c.floor(c.aim(128));
            case LAVA_LAND -> c.floor(c.aim(96));
            case ENTANGLED, LIGHT_JUDGEMENT -> c.floor(c.aim(64));
            case SHEPHERD, ATOMIC_HOLE, BURNING_HEALS, WATER_PUDDING, TENTACLE, TENTACLE_AREA -> c.floor(c.aim(72));
            case ICE_GLACE -> c.aim(32 + 16 * c.power);
            case ILLUMINATE -> c.aim(32).add(0, .5, 0);
            default -> c.floor(c.aim(32));
        };
        if (!c.level.isLoaded(BlockPos.containing(center)))
            return false;
        var area = new AreaSpells.Zone(c, center);
        switch (c.spell) {
            case FIRE_OBELISK_AREA, TENTACLE_AREA -> {
                for (int i = 0; i < 4; i++)
                    new Zone(c, c.floor(center.add(circle(i * Math.PI / 2, 4)))).start();
            }
            case TOXIC_STEP -> {
                return c.channel(c.scaled(300, 20), false, age -> {
                    if (age % 4 == 0)
                        poison(c, c.player.position(), 2, 100);
                    return true;
                });
            }
            case BURNING_WALL -> {
                return c.channel(c.scaled(10, 5), true, age -> {
                    var point = c.floor(c.aim(16));
                    c.repeat(c.scaled(200, 40), 2, t -> {
                        c.particles(ParticleTypes.FLAME, point.add(0, 1, 0), .7, 9);
                        for (var e : c.near(point, 2))
                            e.igniteForSeconds(c.scaled(2, 1));
                    });
                    return true;
                });
            }
            case SHEPHERD -> {
                return c.channel(800, false, age -> {
                    if (age % 4 == 0) {
                        for (var animal : c.level.getEntitiesOfClass(Animal.class,
                                new AABB(center, center).inflate(Math.min(64, 10 + c.power))))
                            animal.getNavigation().moveTo(center.x, center.y, center.z, 1.2);
                        c.particles(ParticleTypes.HAPPY_VILLAGER, center, .6, 3);
                    }
                    return true;
                });
            }
            default -> area.start();
        }
        return true;
    }

    static void poison(SpellCast c, Vec3 center, int radius, int duration) {
        c.repeat(duration, 20, age -> {
            c.particles(ParticleTypes.SNEEZE, center, radius * .5, 15);
            for (var e : c.near(center, radius))
                buff(e, MobEffects.POISON, 50, (int) c.power);
        });
    }

    private static final class Zone {
        final SpellCast c;
        final Vec3 center;
        double radius = 4;

        Zone(SpellCast c, Vec3 center) {
            this.c = c;
            this.center = center;
        }

        void start() {
            switch (c.spell) {
                case TENTACLE, TENTACLE_AREA -> {
                    for (int i = 0; i < 6; i++)
                        SpellEffect.TENTACLE_SHADOW.spawn(c, c.scatter(center, 3));
                }
                case SOUL_DEVOUR -> SpellCircle.SOUL_DEVOUR.spawn(c, center);
                case DEVINE_JUDGEMENT -> SpellCircle.DEVINE_JUDGEMENT.spawn(c, center);
                case MUTATION_VINES -> SpellCircle.MUTATION_VINES.spawn(c, center);
                case TURN_UNDEAD -> SpellCircle.TURN_UNDEAD.spawn(c, center);
                case FANG_BUFFER -> SpellCircle.FANG_BUFFER.spawn(c, center);
                default -> {}
            }
            int duration = switch (c.spell) {
                case FIRE_OBELISK, FIRE_OBELISK_AREA, ENTANGLED -> c.scaled(200, 20);
                case ABSOLUTE_AREA -> c.scaled(15, 2);
                case CUMULONIMBUS -> 600;
                case DEVINE_JUDGEMENT -> 500;
                case ILLUMINATE, TURN_UNDEAD -> 1200;
                case MAGIC_SHIELD -> 400;
                case HEALING_TOTEM -> c.scaled(200, 40);
                case WATER_PUDDING -> c.scaled(300, 20);
                case LAVA_LAND -> c.scaled(150, 10);
                case LIGHT_JUDGEMENT -> c.scaled(150, 20);
                case TENTACLE, TENTACLE_AREA -> 120;
                case MUTATION_VINES -> 100;
                case FANG_BUFFER, BURNING_HEALS -> 300;
                case BLOOD_POOL -> 350;
                case WIND_BARRIER -> c.scaled(200, 30);
                case ICE_GLACE, SCORCH -> 20;
                case SCORCHING_ASH -> 80;
                default -> 200;
            };
            int interval = switch (c.spell) {
                case MAGIC_SHIELD, ABSOLUTE_AREA, ICE_GLACE -> 1;
                case FIRE_OBELISK, FIRE_OBELISK_AREA -> 20;
                case CUMULONIMBUS -> 30;
                case FANG_BUFFER -> 15;
                case LIGHT_JUDGEMENT -> 10;
                case ATOMIC_HOLE, HEALING_TOTEM, TURN_UNDEAD, SCORCH -> 5;
                case BLOOD_POOL, LAVA_LAND, AREA_HEALS, BURNING_HEALS, SCORCHING_ASH -> 4;
                default -> 2;
            };
            if (c.spell == MAGIC_SHIELD || c.spell == FIRE_OBELISK || c.spell == FIRE_OBELISK_AREA) {
                var wall = ModEntities.SOLID_ENTITY.get().create(c.level);
                if (wall != null) {
                    wall.setLifetime(duration);
                    wall.setPos(center);
                    c.level.addFreshEntity(wall);
                }
            }
            if (c.spell == ILLUMINATE)
                ElementalSpells.summon(c.level, ModEntities.LIGHT_SOURCE.get(), center, duration);
            var visual = switch (c.spell) {
                case TENTACLE, TENTACLE_AREA -> ModEntities.TENTACLE.get();
                case HEALING_TOTEM -> ModEntities.HEALING_TOTEM.get();
                case ATOMIC_HOLE -> ModEntities.ATOMIC_HOLE.get();
                case MUTATION_VINES -> ModEntities.MUTATION_VINES.get();
                case FIRE_OBELISK, FIRE_OBELISK_AREA -> ModEntities.FIRE_OBELISK.get();
                case ICE_GLACE -> ModEntities.ICE_CHUNK.get();
                default -> null;
            };
            if (visual == null) {
                c.repeat(duration, interval, this::pulse);
                return;
            }
            var at = c.spell == ATOMIC_HOLE ? center.add(0, 1, 0) : center;
            var model = ElementalSpells.summon(c.level, visual, at, duration);
            pulse(0);
            SpellTimeline.run(c.player, duration, age -> {
                if (age < duration && age % interval == 0)
                    pulse(age);
                return true;
            }, () -> {
                if (model != null)
                    model.discard();
            });
        }

        void pulse(int age) {
            if (!c.level.isLoaded(BlockPos.containing(center)))
                return;
            switch (c.spell) {
                case SOUL_DEVOUR -> {
                    c.particles(ParticleTypes.SOUL, center, 4, 6);
                    for (var e : c.near(center, 10)) {
                        if (!(e instanceof Animal))
                            continue;
                        c.damage(e, .2 + .2 * c.power);
                        if (!e.isAlive()) {
                            var soul = ModEntities.SOUL_FRAGMENT.get().create(c.level);
                            if (soul != null) {
                                soul.setPos(e.position());
                                c.level.addFreshEntity(soul);
                            }
                        }
                    }
                }
                case ABSOLUTE_AREA, WIND_BARRIER, WATER_FOUNTAIN, WATER_PUDDING -> {
                    boolean water = c.spell == WATER_FOUNTAIN || c.spell == WATER_PUDDING;
                    if (c.spell == WATER_FOUNTAIN) {
                        if (age % 20 == 0)
                            SpellEffect.WATER_FOUNTAIN.spawn(c, center);
                    } else
                        c.particles(water ? ParticleTypes.SPLASH : ParticleTypes.CLOUD, center, 1.5, 14);
                    var targets = ElementalSpells.targets(c.player, center, water ? 4 : 6, water);
                    for (var e : targets) {
                        if (water) {
                            e.fallDistance = 0;
                            if (e.getDeltaMovement().y < .7)
                                push(e, new Vec3(0, .7 - e.getDeltaMovement().y, 0));
                        } else
                            push(e, e.position().subtract(center).normalize().scale(.8));
                    }
                }
                case FIRE_OBELISK, FIRE_OBELISK_AREA, LAVA_LAND, SCORCH, SCORCHING_ASH -> {
                    boolean tower = c.spell == FIRE_OBELISK || c.spell == FIRE_OBELISK_AREA;
                    double size = c.spell == SCORCH ? 4 + .25 * c.power : c.spell == SCORCHING_ASH ? 3 + .35 * c.power : 6;
                    if (tower)
                        SpellEffect.FIRE_SPREAD_MAGIC_EFFECT.spawn(c, center.add(0, 1.5, 0));
                    else if (c.spell == SCORCHING_ASH) {
                        if (age % 20 == 0)
                            SpellEffect.SMOKE_ASH.spawn(c, center);
                    } else if (c.spell == LAVA_LAND) {
                        if (age % 20 == 0)
                            SpellEffect.FIRE_LAND_CIRCLE.spawn(c, center);
                    } else
                        SpellEffect.FIRE_DRIP_EFFECT.spawn(c, c.scatter(center, size));
                    for (var e : c.near(center, size)) {
                        e.igniteForSeconds(c.spell == SCORCH ? c.scaled(3, 2) : c.scaled(1, 1));
                        if (c.spell == SCORCHING_ASH)
                            c.damage(e, .2 + .2 * c.power);
                    }
                }
                case MAGIC_SHIELD -> {
                    c.particles(ParticleTypes.ENCHANT, center.add(0, 1, 0), .7, 5);
                    var box = new AABB(center, center.add(0, 3, 0)).inflate(1);
                    for (var shot : c.level.getEntitiesOfClass(Projectile.class, box,
                            shot -> shot.getOwner() != c.player && shot.getDeltaMovement().dot(c.look) < 0)) {
                        shot.setDeltaMovement(shot.getDeltaMovement().scale(-1));
                        shot.setOwner(c.player);
                        shot.hurtMarked = true;
                    }
                }
                case DEVINE_JUDGEMENT, LIGHT_JUDGEMENT, CUMULONIMBUS -> {
                    if (c.spell == CUMULONIMBUS) {
                        c.particles(ParticleTypes.LARGE_SMOKE, center.add(0, 10, 0), 5, 100);
                        c.lightning(c.floor(c.scatter(center, 12)));
                    } else {
                        var at = c.spell == DEVINE_JUDGEMENT ? center : c.scatter(center, 5);
                        c.particles(ParticleTypes.END_ROD, at, 2, 15);
                        for (var e : c.near(at, c.spell == DEVINE_JUDGEMENT ? 16 : 2)) {
                            e.igniteForSeconds(1);
                            c.damage(e, 3);
                        }
                    }
                }
                case ENTANGLED, MUTATION_VINES -> {
                    boolean root = c.spell == MUTATION_VINES;
                    if (!root)
                        SpellEffect.ENTANGLED.spawn(c, center, new Vec3(4 + .4 * c.power, 3, 0));
                    for (var e : c.near(center, root ? 1.5 : 4 + .4 * c.power)) {
                        buff(e, MobEffects.MOVEMENT_SLOWDOWN, 5, root ? 255 : 3);
                        buff(e, MobEffects.WEAKNESS, 5, 2);
                        if (root)
                            e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0);
                    }
                }
                case TURN_UNDEAD -> {
                    c.particles(ParticleTypes.END_ROD, center, 4, 20);
                    for (var e : c.near(center, 10))
                        if (e.getType().is(EntityTypeTags.UNDEAD))
                            c.damage(e, e.getHealth() < 10 ? 1000 : .1 + .2 * c.power);
                }
                case AREA_HEALS, HEALING_TOTEM, BURNING_HEALS -> {
                    if (c.spell == BURNING_HEALS)
                        SpellEffect.FIRE_DRIP_EFFECT.spawn(c, c.scatter(center, 5));
                    else
                        SpellEffect.POTION_EFFECT.spawn(c, center, new Vec3(5, c.spell == AREA_HEALS ? 40 : 25, 1));
                    c.heal(center, 6, (c.spell == AREA_HEALS ? .3 : .1) * (1 + c.power), false);
                    if (c.spell == BURNING_HEALS)
                        for (var e : c.near(center, 6))
                            if (e instanceof net.minecraft.world.entity.monster.Monster)
                                e.igniteForSeconds(2);
                }
                case ILLUMINATE -> {
                    var pos = BlockPos.containing(center);
                    if (c.level.isEmptyBlock(pos))
                        c.level.setBlockAndUpdate(pos, ModBlocks.LIGHT.get().defaultBlockState());
                }
                case ATOMIC_HOLE -> {
                    c.particles(ParticleTypes.REVERSE_PORTAL, center, 2, 50);
                    for (var e : c.near(center, 48 + 6 * c.power))
                        push(e, center.subtract(e.position()).normalize().scale(.8));
                    if (age == 195)
                        c.level.explode(c.player, center.x, center.y, center.z, 6, Level.ExplosionInteraction.MOB);
                }
                case BLOOD_POOL -> {
                    c.particles(ParticleTypes.CRIMSON_SPORE, center, radius * .5, 25);
                    for (var e : c.near(center, radius)) {
                        float before = e.getHealth();
                        c.damage(e, 1);
                        radius = Math.min(16, radius + .1 * Math.max(0, before - e.getHealth()));
                    }
                }
                case TENTACLE, TENTACLE_AREA -> {
                    var tip = center.add(circle(age * .1, 1)).add(0, 2, 0);
                    for (var e : c.near(center, 4)) {
                        push(e, tip.subtract(e.position()).normalize().scale(.2));
                        c.damage(e, 2);
                    }
                }
                case FANG_BUFFER -> c.near(center, 8).forEach(e -> c.fang(e.position(), 1));
                case ICE_GLACE -> {
                    if (age == 19) {
                        c.particles(ParticleTypes.SNOWFLAKE, center, 1, 44);
                        c.near(center, 4).forEach(e -> c.damage(e, 10));
                        c.freeze(center, 4, 60);
                    }
                }
                default -> throw new IllegalStateException(c.spell.name());
            }
        }
    }
}
