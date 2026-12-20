package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.spell.CastingParticles;
import com.github.samenekochan.amagicway.spell.SpellCircle;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.joml.Quaternionf;

// #anchor Particles : Source XZ circles and optional second texture
@SuppressWarnings("null")
final class CircleParticle extends TextureSheetParticle {
    static void register(RegisterParticleProvidersEvent event) {
        CastingParticles.CIRCLES.forEach((circle, type) -> event.registerSpriteSet(type.get(), sprites ->
            (particle, level, x, y, z, dx, dy, dz) -> {
                if (circle.overlay != 0)
                    Minecraft.getInstance().particleEngine.add(new CircleParticle(level, sprites, circle,
                        x, y + .003, z, true));
                return new CircleParticle(level, sprites, circle, x, y, z, false);
            }));
    }

    private CircleParticle(ClientLevel level, SpriteSet sprites, SpellCircle circle, double x, double y, double z,
            boolean overlay) {
        super(level, x, y, z);
        hasPhysics = false;
        lifetime = circle.ticks;
        quadSize = circle.radius;
        setSize(2 * quadSize, .01F);
        setSprite(sprites.get(overlay ? 1 : 0, 1));
        int color = overlay ? circle.overlay : circle.color;
        setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
        alpha = (color >>> 24) / 255F;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partial) {
        float angle = camera.getPosition().y >= y ? -Mth.HALF_PI : Mth.HALF_PI;
        renderRotatedQuad(buffer, camera, new Quaternionf().rotateX(angle), partial);
    }

    @Override
    protected int getLightColor(float partial) {
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
