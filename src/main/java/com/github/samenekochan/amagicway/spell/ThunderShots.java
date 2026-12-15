package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.SpellProjectile;
import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
public final class ThunderShots {
    private record Strike(Vec3 at, long due, UUID owner) {}
    private static final WeakHashMap<ServerLevel, List<Strike>> STRIKES = new WeakHashMap<>();
    private static final String MARKER = "amw:thundering_arrow";

    private ThunderShots() {}

    public static boolean arrow(LivingEntity owner, Vec3 direction) {
        var arrow = new Arrow(owner.level(), owner, Items.ARROW.getDefaultInstance(), null);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.getPersistentData().putBoolean(MARKER, true);
        arrow.shoot(direction.x, direction.y, direction.z, 2.9F, 0);
        return owner.level().addFreshEntity(arrow);
    }

    @SubscribeEvent
    public static void hit(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof Arrow arrow) || !(arrow.level() instanceof ServerLevel level)
                || !arrow.getPersistentData().getBoolean(MARKER) || arrow.getOwner() == null)
            return;
        arrow.getPersistentData().remove(MARKER);
        var pos = event.getRayTraceResult().getLocation();
        STRIKES.computeIfAbsent(level, key -> new ArrayList<>())
            .add(new Strike(pos, level.getGameTime() + 5, arrow.getOwner().getUUID()));
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.PI / 12;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x + Math.cos(angle) * 1.5, pos.y + .2,
                pos.z + Math.sin(angle) * 1.5, 1, 0, 0, 0, 0);
        }
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level))
            return;
        var pending = STRIKES.get(level);
        if (pending == null || pending.isEmpty())
            return;
        pending.removeIf(strike -> {
            if (level.getGameTime() < strike.due())
                return false;
            var bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.setPos(strike.at());
                if (level.getEntity(strike.owner()) instanceof ServerPlayer player)
                    bolt.setCause(player);
                level.addFreshEntity(bolt);
            }
            return true;
        });
    }

    public static boolean orb(LivingEntity owner, Vec3 direction, float damage) {
        var orb = ModEntities.MAGIC_ORB.get().create(owner.level());
        if (orb == null)
            return false;
        orb.setOwner(owner);
        orb.thunder(damage);
        orb.setPos(owner.getEyePosition().add(direction));
        orb.setDeltaMovement(direction.scale(.15));
        return owner.level().addFreshEntity(orb);
    }

    public static void pulse(SpellProjectile orb, float damage) {
        if (!(orb.level() instanceof ServerLevel level) || !(orb.getOwner() instanceof LivingEntity owner))
            return;
        for (var target : level.getEntitiesOfClass(LivingEntity.class, orb.getBoundingBox().inflate(8),
                e -> e != owner && e.isAlive() && !e.isSpectator() && e.distanceToSqr(orb) <= 64)) {
            if (owner instanceof Player player && target instanceof Player other && !player.canHarmPlayer(other))
                continue;
            target.hurt(level.damageSources().indirectMagic(orb, owner), damage);
            level.sendParticles(CastingParticles.THUNDER_IMPACT.get(), target.getX(), target.getEyeY(),
                target.getZ(), 1, 0, 0, 0, 0);
        }
    }
}
