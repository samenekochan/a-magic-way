package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.spell.CastingParticles;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// #anchor Particles : Directional slashes and Blood Surge rings
@SuppressWarnings("null")
final class SlashParticle extends TextureSheetParticle {
    private enum Kind { BLADE, FIRE, RING, TRAIL }

    private final Kind kind;
    private final Vec3 direction;
    private final float size;
    private float u0, u1, v0, v1;

    static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(CastingParticles.BLOOD_SLASH.get(), sprites ->
            (type, world, x, y, z, dx, dy, dz) -> new SlashParticle(world, sprites, Kind.BLADE,
                new Vec3(x, y, z), new Vec3(dx, dy, dz), 1, 1, 10.1, 10));
        event.registerSpriteSet(CastingParticles.BURNING_SLASH.get(), sprites ->
            (type, world, x, y, z, dx, dy, dz) -> {
                var forward = new Vec3(dx, 0, dz);
                for (int i = 0; i < 4; i++) {
                    var ray = forward.yRot((world.random.nextFloat() - .5F) * 270 * Mth.DEG_TO_RAD);
                    Minecraft.getInstance().particleEngine.add(new SlashParticle(world, sprites, Kind.FIRE,
                        new Vec3(x, y, z), ray, 1, 1, 4, 6));
                }
                return null;
            });
        event.registerSpriteSet(CastingParticles.BLOOD_SURGE.get(), sprites ->
            (type, world, x, y, z, dx, dy, dz) -> {
                var start = new Vec3(x, y, z);
                var ray = new Vec3(dx, dy, dz);
                var engine = Minecraft.getInstance().particleEngine;
                engine.add(new SlashParticle(world, sprites, Kind.RING, start, ray, 3.5F, 1.5, 0, 7));
                engine.add(new SlashParticle(world, sprites, Kind.RING, start, ray, 1, 2, 0, 7));
                world.addParticle(CastingParticles.BLOOD_TRAIL.get(), x, y, z, dx, dy, dz);
                return new SlashParticle(world, sprites, Kind.RING, start, ray, .5F, 3.5, 0, 7);
            });
        event.registerSpriteSet(CastingParticles.BLOOD_TRAIL.get(), sprites ->
            (type, world, x, y, z, dx, dy, dz) -> new SlashParticle(world, sprites, Kind.TRAIL,
                new Vec3(x, y, z), new Vec3(dx, dy, dz), 1, 0, 20, 20));
    }

    private SlashParticle(ClientLevel world, SpriteSet sprites, Kind kind, Vec3 start, Vec3 ray,
            float size, double offset, double speed, int ticks) {
        super(world, start.x + ray.x * offset, start.y + ray.y * offset, start.z + ray.z * offset);
        this.kind = kind;
        this.size = size;
        direction = ray.normalize();
        lifetime = ticks;
        friction = 1;
        hasPhysics = kind == Kind.BLADE || kind == Kind.TRAIL;
        setSize(.02F, .02F);
        setParticleSpeed(direction.x * speed / 20, direction.y * speed / 20, direction.z * speed / 20);
        pickSprite(sprites);
        if (kind != Kind.FIRE)
            setColor(.7F, .1F, .08F);
    }

    @Override
    public void move(double dx, double dy, double dz) {
        double fromX = x, fromY = y, fromZ = z;
        super.move(dx, dy, dz);
        if ((kind == Kind.BLADE || kind == Kind.TRAIL) && (Math.abs(x - fromX - dx) > 1e-5
                || Math.abs(y - fromY - dy) > 1e-5 || Math.abs(z - fromZ - dz) > 1e-5))
            remove();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partial) {
        float progress = Math.min(.9999F, (age + partial) / lifetime);
        var ray = direction.toVector3f();
        var rotation = new Quaternionf();
        quadSize = size;
        switch (kind) {
            case FIRE -> {
                frame(0, (int) (progress * 10), 1, 10);
                rotation.rotateY((float) Math.atan2(ray.x, ray.z) + Mth.PI / 4).rotateX(-Mth.HALF_PI);
            }
            case RING -> {
                frame(0, (int) (progress * 8), 1, 8);
                rotation.rotationTo(new Vector3f(0, 0, 1), ray);
                setColor(.7F - .3F * progress, .1F * (1 - progress), .08F * (1 - progress));
                alpha = 1 - .4F * progress;
            }
            case BLADE, TRAIL -> {
                var normal = camera.getPosition().subtract(x, y, z).toVector3f();
                normal.fma(-normal.dot(ray), ray);
                if (normal.lengthSquared() < 1e-6F)
                    normal.set(camera.getUpVector()).cross(ray);
                if (normal.lengthSquared() < 1e-6F)
                    return;
                rotation.lookAlong(normal.normalize().negate(), ray).conjugate();
                if (kind == Kind.BLADE) {
                    frame(0, progress > .9F ? 3 : Math.min(2, Math.round(progress * 5)), 1, 4);
                    quadSize = .1F + Math.min(.9F, progress * 2) + progress * .15F;
                } else {
                    frame(0, 0, 64, 64);
                    float t = 1 - progress;
                    alpha = Math.max(0, t * t * (t - .33F * progress));
                    quadSize = .3F + progress * (.51F * t * t + .18F * t * progress + progress * progress);
                    var center = new Vector3f((float) (Mth.lerp(partial, xo, x) - camera.getPosition().x),
                        (float) (Mth.lerp(partial, yo, y) - camera.getPosition().y),
                        (float) (Mth.lerp(partial, zo, z) - camera.getPosition().z));
                    for (int i = 0; i < 4; i++) {
                        boolean left = i < 2, bottom = i == 0 || i == 3;
                        var corner = new Vector3f(left ? -.025F * alpha : .025F * alpha,
                            bottom ? -quadSize : quadSize, 0).rotate(rotation).add(center);
                        buffer.addVertex(corner.x, corner.y, corner.z).setUv(left ? u1 : u0, bottom ? v1 : v0)
                            .setColor(rCol, gCol, bCol, alpha).setLight(getLightColor(partial));
                    }
                    return;
                }
            }
        }
        renderRotatedQuad(buffer, camera, rotation, partial);
    }

    private void frame(int column, int row, int columns, int rows) {
        u0 = sprite.getU((float) column / columns);
        u1 = sprite.getU((column + 1F) / columns);
        v0 = sprite.getV((float) row / rows);
        v1 = sprite.getV((row + 1F) / rows);
    }

    @Override protected float getU0() { return u0; }
    @Override protected float getU1() { return u1; }
    @Override protected float getV0() { return v0; }
    @Override protected float getV1() { return v1; }
}
