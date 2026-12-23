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
    private final Quaternionf bladeRotation;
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
        // Keep the slash level relative to the launch direction, even when the camera turns.
        bladeRotation = kind == Kind.BLADE ? new Quaternionf()
            .rotateY((float) Math.atan2(direction.x, direction.z))
            .rotateX((float) Math.acos(Math.clamp(direction.y, -1, 1)) - .22F) : null;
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
                // The first atlas cell is empty. The normal must face the viewer on either side.
                frame(0, 1 + (int) (progress * 7), 1, 8);
                if (direction.dot(camera.getPosition().subtract(x, y, z)) < 0)
                    ray.negate();
                rotation.rotationTo(new Vector3f(0, 0, 1), ray);
                setColor(.7F - .3F * progress, .1F * (1 - progress), .08F * (1 - progress));
                alpha = 1 - .4F * progress;
            }
            case BLADE -> {
                frame(0, progress > .9F ? 3 : Math.min(2, Math.round(progress * 5)), 1, 4);
                quadSize = .1F + Math.min(.9F, progress * 2) + progress * .15F;
                rotation.set(bladeRotation);
                // Show the same plane from below without rotating it toward the camera.
                if (rotation.transformPositiveZ(new Vector3f()).dot(camera.getPosition().subtract(x, y, z).toVector3f()) < 0)
                    rotation.rotateY(Mth.PI);
            }
            case TRAIL -> {
                renderSpike(buffer, camera, partial, progress);
                return;
            }
        }
        renderRotatedQuad(buffer, camera, rotation, partial);
    }

    private void renderSpike(VertexConsumer buffer, Camera camera, float partial, float progress) {
        frame(0, 0, 64, 64);
        var center = new Vec3(Mth.lerp(partial, xo, x), Mth.lerp(partial, yo, y), Mth.lerp(partial, zo, z))
            .subtract(camera.getPosition());
        float t = 1 - progress;
        alpha = t * t;
        float length = .3F + progress * (.51F * t * t + .18F * t * progress + progress * progress);
        // A flat ribbon disappears when viewed along its axis. Give the spike a solid cross section.
        var right = direction.cross(Math.abs(direction.y) > .99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        var up = direction.cross(right);
        var front = center.add(direction.scale(length));
        var back = center.subtract(direction.scale(length));
        double radius = .085 * t;
        var a = center.add(right.scale(radius));
        var b = center.add(up.scale(radius));
        var c = center.subtract(right.scale(radius));
        var d = center.subtract(up.scale(radius));
        int light = getLightColor(partial);
        face(buffer, front, a, back, b, light);
        face(buffer, front, b, back, c, light);
        face(buffer, front, c, back, d, light);
        face(buffer, front, d, back, a, light);
    }

    private void face(VertexConsumer buffer, Vec3 tip, Vec3 left, Vec3 tail, Vec3 right, int light) {
        // Split the quad across the waist, so both pointed ends face outward.
        vertex(buffer, left, u0, v0, light);
        vertex(buffer, tail, u1, v0, light);
        vertex(buffer, right, u1, v1, light);
        vertex(buffer, tip, u0, v1, light);
    }

    private void vertex(VertexConsumer buffer, Vec3 point, float u, float v, int light) {
        buffer.addVertex((float) point.x, (float) point.y, (float) point.z).setUv(u, v)
            .setColor(rCol, gCol, bCol, alpha).setLight(light);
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
