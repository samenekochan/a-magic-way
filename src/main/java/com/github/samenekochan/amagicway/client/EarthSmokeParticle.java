package com.github.samenekochan.amagicway.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

// #anchor Particles : Earth effect with the Java campfire sprite set
@SuppressWarnings("null")
final class EarthSmokeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final int firstFrame;
    private final float speed;
    private final float tint;

    EarthSmokeParticle(ClientLevel level, SpriteSet sprites, double x, double y, double z, double tint) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.tint = (float) tint;
        float seed = random.nextFloat();
        speed = random.nextFloat();
        firstFrame = (int) (seed * 8);
        lifetime = Math.max(1, Math.round(speed * speed * 200));
        quadSize = .5F;
        hasPhysics = false;
        gravity = -.0625F;
        friction = 1 - (seed + random.nextFloat()) / 20;
        yd = -speed * .025;
        updateAppearance();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        updateAppearance();
    }

    @Override
    protected int getLightColor(float partial) {
        // Ground-level puffs can straddle a solid block. Sample the visible upper half.
        var pos = BlockPos.containing(x, y + quadSize, z);
        return level.hasChunkAt(pos) ? LevelRenderer.getLightColor(level, pos) : 0;
    }

    private void updateAppearance() {
        setSprite(sprites.get(Math.min(11, firstFrame + age * 16 / 20), 11));
        float phase = Mth.floor((age * speed / lifetime + tint * .2F) * 16) / 16F;
        int rgb = phase < .19F ? FastColor.ARGB32.lerp(phase / .19F, -1, 0xff938d84)
            : FastColor.ARGB32.lerp(
                Mth.clamp((phase - .19F) / .18F, 0, 1), 0xff938d84, 0xfffffad0);
        setColor((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }
}
