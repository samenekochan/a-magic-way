package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.WallEntity;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.spell.CastingParticles;
import com.github.samenekochan.amagicway.spell.SpellEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

// #anchor Particles : Entity-local animation cues
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
public final class SpellEntityParticles {
    private static final ResourceLocation IMPACT = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "earth_magic_cast_impact");
    private static final ResourceLocation TRAIL = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "magic_orb_trails");

    private static final ResourceLocation LIGHT = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "light_source");
    private static final ResourceLocation FIRE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "fireball_effect");

    private SpellEntityParticles() {
    }

    static boolean uses(ResourceLocation id) {
        return CastingParticles.EFFECTS.values().stream().anyMatch(type -> type.getId().equals(id))
            || LIGHT.equals(id) || FIRE.equals(id) || CastingParticles.WATER_BOMB.getId().equals(id)
            || CastingParticles.FIRE_IMPACT.getId().equals(id) || CastingParticles.WIND_MAGIC_EFFECT.getId().equals(id)
            || IMPACT.equals(id) || TRAIL.equals(id) || CastingParticles.THUNDER_IMPACT.getId().equals(id);
    }

    @SubscribeEvent
    public static void tick(EntityTickEvent.Post event) {
        var entity = event.getEntity();
        if (!(entity.level() instanceof ClientLevel level) || entity.isRemoved())
            return;
        boolean orb = entity.getType() == ModEntities.MAGIC_ORB.get();
        boolean light = entity.getType() == ModEntities.LIGHT_SOURCE.get();
        boolean tornado = entity.getType() == ModEntities.TORNADO.get();
        boolean gust = entity.getType() == ModEntities.GUSTING_ARROW.get();
        if (!gust && !orb && !light && !tornado && entity.getType() != ModEntities.DIRT_WALL.get())
            return;
        var client = Minecraft.getInstance();
        if (client.options.particles().get() == ParticleStatus.MINIMAL
            || client.gameRenderer.getMainCamera().getPosition().distanceToSqr(entity.position()) > 64 * 64)
            return;
        if (gust) {
            var velocity = entity.getDeltaMovement();
            if (velocity.lengthSqr() > .0001) {
                level.addParticle(CastingParticles.EFFECTS.get(SpellEffect.WIND_CIRCLE_EFFECT).get(),
                    entity.getX(), entity.getY(), entity.getZ(), velocity.x, velocity.y, velocity.z);
                // A planar ring is nearly invisible edge-on. Give it a short, camera-facing trail.
                if (entity.tickCount % 5 == 0)
                    level.addParticle(CastingParticles.WIND_MAGIC_EFFECT.get(),
                        entity.getX(), entity.getY(), entity.getZ(), 0, 0, 0);
            }
            return;
        }
        if (light || tornado) {
            CastingParticleRenderer.spawn(level, light ? LIGHT : IMPACT,
                entity.position().add(0, light ? 0 : 1.5, 0), CastingParticles.Color.WHITE, level.getGameTime());
            return;
        }
        if (orb) {
            var projectile = (com.github.samenekochan.amagicway.entity.SpellProjectile) entity;
            if (projectile.windOrb())
                level.addParticle(net.minecraft.core.particles.ParticleTypes.POOF,
                    entity.getX(), entity.getY(), entity.getZ(), 0, 0, 0);
            else if (entity.isNoGravity() && !projectile.thunderOrb())
                CastingParticleRenderer.spawn(level, FIRE, entity.position(), CastingParticles.Color.WHITE, level.getGameTime());
            // Eight moving emission points per second, without a persistent emitter.
            if (entity.tickCount % 5 == 1 || entity.tickCount % 5 == 3)
                CastingParticleRenderer.spawn(level, TRAIL, entity.position(), CastingParticles.Color.WHITE,
                    level.getGameTime());
            return;
        }
        var wall = (WallEntity) entity;
        if (wall.age() > 20)
            return;
        int tick = (int) wall.age();
        if (wall.tickCount == 1 && tick < 4) {
            smoke(level, wall.position().add(0, 1.0 / 16, 0));
            impact(level, wall, 0, .0333F, 3);
        }
        switch (tick) {
            case 4 -> smoke(level, locator(wall, 0, .2F));
            case 5 -> impact(level, wall, 1, .2333F, 3);
            case 8 -> impact(level, wall, 2, .4F, 3);
            case 9 -> smoke(level, locator(wall, 1, .4333F));
            case 11 -> impact(level, wall, 0, .5333F, 0);
            case 13 -> {
                impact(level, wall, 1, .6333F, 0);
                smoke(level, locator(wall, 2, .6667F));
            }
            case 15 -> smoke(level, locator(wall, 0, .7667F));
            case 17 -> impact(level, wall, 2, .8667F, 0);
            case 19 -> smoke(level, locator(wall, 1, .9333F));
            case 20 -> smoke(level, locator(wall, 2, 1));
        }
    }

    private static Vec3 locator(WallEntity wall, int column, float time) {
        var offset = DirtWallRenderer.column(column, time).multiply(1, -1, -1).scale(1.0 / 16);
        return wall.position().add(offset.yRot(-wall.getYRot() * Mth.DEG_TO_RAD));
    }

    private static void impact(ClientLevel level, WallEntity wall, int column, float time, int height) {
        var at = locator(wall, column, time).add(0, height, 0);
        CastingParticleRenderer.spawn(level, IMPACT, at, CastingParticles.Color.WHITE, level.getGameTime());
    }

    private static void smoke(ClientLevel level, Vec3 at) {
        var random = level.random;
        float tint = random.nextFloat();
        for (int i = 0; i < 50; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            double radius = Math.sqrt(random.nextDouble()) * 2;
            level.addParticle(CastingParticles.EARTH_SMOKE.get(), at.x + radius * Mth.cos(angle), at.y,
                at.z + radius * Mth.sin(angle), tint, 0, 0);
        }
    }
}
