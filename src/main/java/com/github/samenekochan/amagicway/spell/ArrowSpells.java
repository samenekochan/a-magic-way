package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

@SuppressWarnings("null")
@EventBusSubscriber(modid = AMagicWay.MODID)
final class ArrowSpells {
    private static final Map<Arrow, SpellCast> IMPACTS = new HashMap<>();
    private static final double[] HEIGHT = {0, 3, 5, 7, 8, 8.5, 9};

    static final double GUST_SPEED = .15;

    private ArrowSpells() {}

    static boolean cast(SpellCast c) {
        var player = c.player;
        var eye = player.getEyePosition();
        switch (c.spell) {
            case SCORCHING_SHOOT -> { return SpellSequence.scorch(c); }
            case MACHINE_GUN_ARROW -> {
                return c.channel(c.scaled(30, 10), true, age -> {
                    var view = player.getLookAngle();
                    return shoot(c, player.getEyePosition().add(view), spread(player, view, .075), 1.4, 150);
                });
            }
            case ARROW_RAIN -> rain(c);
            case ARROW_BURST, MULTIPLE_FIRE_BULLET -> {
                boolean fire = c.spell == MULTIPLE_FIRE_BULLET;
                int count = Math.min(64, c.scaled(fire ? 3 : 2, 1));
                double speed = fire ? .1 + .1 * c.power
                    : 1.3 + .15 * BasicSpells.bonus(player, c.spell.definition, "fire_magic");
                boolean launched = false;
                for (int i = 0; i < count; i++) {
                    double yaw = (fire ? 30 : 10 + c.power) * (.5 - i / (double) (count - 1));
                    var view = c.look.yRot((float) Math.toRadians(yaw));
                    if (fire) {
                        var orb = ModEntities.MAGIC_ORB.get().create(c.level);
                        if (orb == null)
                            continue;
                        orb.setOwner(player);
                        orb.fireVolley();
                        orb.setPos(eye.add(view.scale(2.15)).subtract(0, Math.max(0, player.getXRot() / 90.0), 0));
                        orb.setDeltaMovement(view.scale(speed));
                        launched |= c.level.addFreshEntity(orb);
                    } else {
                        launched |= shoot(c, eye.add(view.scale(1.05)), spread(player, view, .075), speed, 150);
                    }
                }
                return launched;
            }
            default -> {
                return shoot(c, eye.add(c.look), c.look, c.spell == GUSTING_ARROW ? GUST_SPEED : 2.9,
                    c.spell == HEALING_ARROW ? 500 : 200);
            }
        }
        return true;
    }

    static Vec3 spread(ServerPlayer player, Vec3 view, double factor) {
        var r = player.getRandom();
        return view.lerp(new Vec3(r.nextDouble() * 2 - 1, r.nextDouble() * 2 - 1, r.nextDouble() * 2 - 1), factor);
    }

    private static void rain(SpellCast c) {
        double nature = BasicSpells.bonus(c.player, c.spell.definition, "nature_magic");
        var target = c.floor(c.aim(16 + 4 * c.power + 2 * nature));
        var start = target.add(spread(c.player, Vec3.ZERO, 1).multiply(8, 1, 8)).add(0, 5, 0);
        var view = target.subtract(start).normalize();
        int count = Math.min(512, c.scaled(5 + 2 * nature, 3));
        c.repeat(count * 2, 2, age -> {
            int index = Math.min(30, age / 2);
            int step = Math.min(5, index / 5);
            double height = HEIGHT[step] + (HEIGHT[step + 1] - HEIGHT[step]) * (index / 5.0 - step);
            var at = start.add(0, height, 0).add(spread(c.player, Vec3.ZERO, 1));
            var direction = spread(c.player, view, .1);
            shoot(c, at.add(direction), direction, 2.9, 200);
        });
    }

    private static boolean shoot(SpellCast c, Vec3 at, Vec3 view, double speed, int lifetime) {
        boolean gust = c.spell == GUSTING_ARROW;
        Arrow arrow = gust ? ModEntities.GUSTING_ARROW.get().create(c.level)
            : new Arrow(c.level, c.player, Items.ARROW.getDefaultInstance(), null);
        if (arrow == null)
            return false;
        if (gust) {
            arrow.setOwner(c.player);
            arrow.setPierceLevel((byte) 127);
        }
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.setPos(at);
        arrow.shoot(view.x, view.y, view.z, (float) speed, 0);
        arrow.setBaseDamage((1 + c.player.getRandom().nextInt(5)) / speed);
        if (!c.level.addFreshEntity(arrow))
            return false;
        if (c.spell == HEALING_ARROW || c.spell == EXPLOSIVE_ARROW)
            IMPACTS.put(arrow, c);
        SpellTimeline.run(c.player, lifetime, age -> {
            if (!arrow.isAlive() || arrow.level() != c.level)
                return false;
            if (gust) {
                if (arrow.getDeltaMovement().lengthSqr() < .0001)
                    return false;
                for (var target : c.near(arrow.position(), 7))
                    blowAside(target, arrow.position(), view, c.power);
            }
            return true;
        }, () -> {
            IMPACTS.remove(arrow);
            arrow.discard();
        });
        return true;
    }

    // Push across the flight path, never along it or upward. Vertical shots spread radially.
    static void blowAside(LivingEntity target, Vec3 point, Vec3 view, double power) {
        var offset = target.position().subtract(point);
        double distance = offset.length();
        if (distance < 3 || distance >= 7)
            return;

        var side = new Vec3(-view.z, 0, view.x).normalize();
        if (side.lengthSqr() == 0)
            side = offset.multiply(1, 0, 1).normalize();
        if (side.lengthSqr() == 0)
            side = new Vec3(1, 0, 0);
        if (side.dot(offset) < 0)
            side = side.scale(-1);

        // Diminishing returns for custom equipment. Fade near the edge of the gust.
        double wind = Math.max(0, power);
        double strength = .1 * (1 + wind / (10 + wind));
        double outward = target.getDeltaMovement().dot(side);
        double impulse = Math.min(strength * (7 - distance) / 4, 3 * strength - outward);
        if (impulse > 0)
            SpellCast.push(target, side.scale(impulse));
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    static void impact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof Arrow arrow))
            return;
        var c = IMPACTS.remove(arrow);
        if (c == null || c.level != arrow.level() || arrow.getOwner() != c.player)
            return;
        var pos = event.getRayTraceResult().getLocation();
        if (c.spell == HEALING_ARROW) {
            HealingSpells.area(c, pos);
            return;
        }
        double size = Math.min(32, 3 + .5 * c.power);
        c.level.sendParticles(CastingParticles.TNT_RING.get(), pos.x, pos.y + .5, pos.z, 0, size, .3, 0, 1);
        SpellTimeline.run(c.player, 3, age -> {
            if (age == 3)
                c.level.explode(c.player, pos.x, pos.y, pos.z, (int) size, Level.ExplosionInteraction.MOB);
            return age < 3;
        }, () -> {});
    }

    static void enchant(ServerPlayer owner, Projectile projectile) {
        var c = SpellSequence.consumeScorch(owner);
        if (c == null)
            return;
        if (projectile instanceof AbstractArrow arrow) {
            // Preserve the launch velocity supplied by the bow or crossbow.
            arrow.setPierceLevel((byte) 127);
        } else if (projectile.getDeltaMovement().lengthSqr() > 0) {
            projectile.setDeltaMovement(projectile.getDeltaMovement().normalize().scale(.5));
            projectile.hurtMarked = true;
        }
        SpellTimeline.run(owner, 200, age -> {
            if (!projectile.isAlive() || projectile.level() != c.level || projectile.getOwner() != owner
                    || projectile.getDeltaMovement().lengthSqr() < .0001)
                return false;
            for (var target : c.near(projectile.position(), 7))
                ElementalSpells.setFire(target, (float) (2 + c.power));
            SpellEffect.FIREBALL_EFFECT.spawn(c, projectile.position());
            return true;
        }, () -> {});
    }
}
