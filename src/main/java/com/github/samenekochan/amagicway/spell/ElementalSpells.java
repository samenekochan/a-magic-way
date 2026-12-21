package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.entity.SpellProjectile;
import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModSpells;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

@SuppressWarnings("null")
public final class ElementalSpells {
    private ElementalSpells() {}

    // #anchor Spells : Charged interactions
    public static boolean snowballBurst(ServerPlayer player, InteractionHand hand) {
        double ice = BasicSpells.bonus(player, ModSpells.SNOWBALL_BURST, "ice_magic");
        return SpellSequence.snowballs(player, hand, (int) (20 + ice * 7));
    }

    public static boolean fireBullet(ServerPlayer player, InteractionHand hand) {
        double fire = BasicSpells.bonus(player, ModSpells.FIRE_BULLET, "fire_magic");
        if (!bullet(player, fire))
            return false;
        int extra = (int) (fire * .75) - 1;
        if (extra > 0)
            SpellSequence.bullets(player, hand, extra, fire);
        return true;
    }

    static boolean bullet(ServerPlayer player, double fire) {
        return launch(player, ModEntities.MAGIC_ORB.get(), .3 + fire * .2, fire, fire, true);
    }

    public static boolean lightSource(ServerPlayer player, InteractionHand hand) {
        return SpellSequence.light(player, hand);
    }

    public static boolean lightningBolt(ServerPlayer player, InteractionHand hand) {
        return SpellSequence.lightning(player, BasicSpells.atView(player, 96).position());
    }

    // #anchor Spells : Projectiles
    public static boolean waterBomb(ServerPlayer player, InteractionHand hand) {
        double water = BasicSpells.bonus(player, ModSpells.WATER_BOMB, "water_magic");
        return launch(player, ModEntities.MAGIC_ORB.get(), .9, water, 0, false);
    }

    public static boolean icicle(ServerPlayer player, InteractionHand hand) {
        double ice = BasicSpells.bonus(player, ModSpells.ICICLE, "ice_magic");
        return launch(player, ModEntities.MAGIC_ICICLE.get(), 1.4, ice, 0, false);
    }

    public static boolean snowflake(ServerPlayer player, InteractionHand hand) {
        double ice = BasicSpells.bonus(player, ModSpells.SNOWFLAKE, "ice_magic");
        // The original uses fire for the impact radius even on Snowflake.
        double fire = BasicSpells.bonus(player, ModSpells.SNOWFLAKE, "fire_magic");
        return launch(player, ModEntities.ORB_DUMMY.get(), .05 + ice * .1, ice, fire, true);
    }

    private static boolean launch(ServerPlayer player, EntityType<SpellProjectile> type, double speed,
            double power, double radiusBonus, boolean linear) {
        var projectile = type.create(player.serverLevel());
        if (projectile == null)
            return false;
        projectile.setOwner(player);
        projectile.setWaterOrb(type == ModEntities.MAGIC_ORB.get() && !linear);
        projectile.configure(power, radiusBonus, linear);
        var direction = player.getLookAngle();
        projectile.setPos(player.getEyePosition().add(direction));
        projectile.shoot(direction.x, direction.y, direction.z, (float) speed, 0);
        return player.serverLevel().addFreshEntity(projectile);
    }

    static List<LivingEntity> targets(ServerPlayer caster, Vec3 center, double radius, boolean self) {
        return caster.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
            entity -> entity.isAlive() && !entity.isSpectator() && entity.distanceToSqr(center) <= radius * radius
                && (entity == caster ? self : !(entity instanceof Player other) || !other.isCreative() && caster.canHarmPlayer(other)));
    }

    public static void pierce(SpellProjectile shot, net.minecraft.world.entity.Entity entity) {
        if (!(shot.getOwner() instanceof ServerPlayer caster) || !(entity instanceof LivingEntity target)
                || target == caster || target instanceof Player other && !caster.canHarmPlayer(other))
            return;
        if (target.hurt(caster.damageSources().thrown(shot, caster), 1 + caster.getRandom().nextInt(5)))
            push(target, shot.getDeltaMovement().normalize().scale(.4));
    }

    // #anchor Spell : Levitate
    static boolean levitate(SpellCast cast) {
        var orb = ModEntities.MAGIC_ORB.get().create(cast.level);
        if (orb == null)
            return false;
        orb.setOwner(cast.player);
        orb.wind(cast.power);
        orb.setPos(cast.player.getEyePosition().add(cast.look.scale(2))
            .subtract(0, Math.max(0, cast.player.getXRot() / 90.0), 0));
        orb.setDeltaMovement(cast.look.scale(.4));
        return cast.level.addFreshEntity(orb);
    }

    private static void lift(ServerPlayer player, Vec3 pos, double power) {
        var level = player.serverLevel();
        for (var target : targets(player, pos, 5, false)) {
            double height = target.getY() + 1 + .5 * power;
            SpellTimeline.run(player, 100, age -> {
                if (!target.isAlive() || target.level() != level)
                    return false;
                if (target.getY() < height) {
                    var velocity = target.getDeltaMovement();
                    target.setDeltaMovement(velocity.x, Math.max(.4, velocity.y), velocity.z);
                    target.hurtMarked = true;
                    level.sendParticles(CastingParticles.EFFECTS.get(SpellEffect.LIGHT_MAGIC_CAST_IMPACT).get(),
                        target.getX(), target.getY(), target.getZ(), 1, 0, 0, 0, 0);
                    level.sendParticles(CastingParticles.WIND_MAGIC_EFFECT.get(),
                        target.getX(), target.getY(), target.getZ(), 1, 0, 0, 0, 0);
                }
                return true;
            }, () -> {});
        }
    }

    public static void impact(SpellProjectile projectile, Vec3 pos, double power, double radiusBonus) {
        if (!(projectile.getOwner() instanceof ServerPlayer player) || player.level() != projectile.level())
            return;
        var level = player.serverLevel();
        if (projectile.windOrb()) {
            lift(player, pos, power);
        } else if (projectile.waterOrb()) {
            level.sendParticles(CastingParticles.WATER_BOMB.get(), pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
            for (var target : targets(player, pos, 6, false)) {
                target.hurt(level.damageSources().indirectMagic(projectile, player), (float) (1 + power));
                push(target, target.position().subtract(pos).add(0, 1, 0).normalize().scale(1.5));
            }
        } else if (projectile.getType() == ModEntities.MAGIC_ICICLE.get()) {
            var floor = BlockPos.containing(pos);
            while (floor.getY() > level.getMinBuildHeight() && level.getBlockState(floor).getCollisionShape(level, floor).isEmpty())
                floor = floor.below();
            if (floor.getY() <= level.getMinBuildHeight() && level.getBlockState(floor).isAir())
                return;
            var shape = level.getBlockState(floor).getCollisionShape(level, floor);
            if (shape.isEmpty())
                return;
            var spike = new Vec3(pos.x, floor.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), pos.z);
            summon(level, ModEntities.ICE_SPIKE.get(), spike, 60);
            for (var target : targets(player, spike, 4, false)) {
                int duration = (int) (60 + power * 90);
                if (target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN))
                    continue;
                var ice = summon(level, ModEntities.FREEZE_EFFECT.get(), target.position(), duration);
                if (ice != null)
                    ice.freeze(target, 2 + (int) (power * .5));
                if (!(target instanceof Player))
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 255, false, false));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 255, false, false));
            }
        } else if (projectile.getType() == ModEntities.ORB_DUMMY.get()) {
            for (var target : targets(player, pos, 2 + .1 * radiusBonus, false)) {
                target.hurt(level.damageSources().indirectMagic(projectile, player), 1);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                    (int) (20 + power * 20), (int) (.3 * power), false, false));
            }
        } else {
            level.sendParticles(CastingParticles.FIRE_IMPACT.get(), pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
            for (var target : targets(player, pos, 2 + .1 * radiusBonus, false))
                target.igniteForSeconds((float) (2 + power));
        }
    }

    static TimedSpellEntity summon(ServerLevel level, EntityType<TimedSpellEntity> type, Vec3 pos, int ticks) {
        var entity = new TimedSpellEntity(type, level, ticks);
        entity.setPos(pos);
        return level.addFreshEntity(entity) ? entity : null;
    }

    // #anchor Spells : Wind
    public static boolean windBlows(ServerPlayer player, InteractionHand hand) {
        var impulse = player.getLookAngle().scale(2 + .2 * BasicSpells.bonus(player, ModSpells.WIND_BLOWS, "wind_magic"));
        for (var target : targets(player, player.position(), 4, false))
            gust(player, target, impulse);
        gust(player, player, impulse.scale(-1));
        return true;
    }

    private static void gust(ServerPlayer player, LivingEntity target, Vec3 impulse) {
        player.serverLevel().sendParticles(CastingParticles.WIND_MAGIC_EFFECT.get(), target.getX(), target.getEyeY(), target.getZ(), 1, 0, 0, 0, 0);
        push(target, impulse);
    }

    private static void push(LivingEntity entity, Vec3 impulse) {
        entity.push(impulse.x, impulse.y, impulse.z);
        entity.hurtMarked = true;
    }

    public static boolean tornado(ServerPlayer player, InteractionHand hand) {
        Vec3 direction = player.getLookAngle().multiply(1, 0, 1);
        var vortex = summon(player.serverLevel(), ModEntities.TORNADO.get(), player.position().add(direction), 70);
        if (vortex == null)
            return false;
        vortex.setDeltaMovement(direction.scale(.3));
        vortex.follow(player);
        return true;
    }

    public static void swirl(ServerPlayer player, Vec3 center) {
        for (var target : targets(player, center, 3, false))
            if (target.getDeltaMovement().y < 1)
                push(target, new Vec3(0, 1 - target.getDeltaMovement().y, 0));
    }
}
