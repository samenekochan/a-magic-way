package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.WallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.minecraft.world.phys.Vec3;

// #anchor Animation : animation.wall.start (seconds, model pixels, degrees)
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
final class DirtWallRenderer extends EntityRenderer<WallEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "textures/entity/dirt_wall.png");
    private static final float[][] TIMES = {
        { 0, .3667F, .5F, .6333F, .7667F },
        { .1667F, .5333F, .6667F, .7667F, .9F },
        { .3667F, .7333F, .8667F, .9333F, 1 }
    };
    private static final float[] X = { 0, -16, 16 };
    private static final float[] HEIGHT = { 0, 31, 50, 46, 48 };
    private static final int[] X_RATE = { 2800, 1800, 800 };
    private static final int[] Z_RATE = { 2400, 1400, 200 };
    private final ModelPart pillar;

    DirtWallRenderer(EntityRendererProvider.Context context) {
        super(context);
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("pillar", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-8, -48, -8, 16, 48, 16), PartPose.ZERO);
        pillar = LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    // #anchor Dirt Wall : Local rotational shake, never change the player aim
    private static float shakeStrength;
    private static long shakeTick = -1;
    private static long pulseTick = -1;
    private static float pulseStrength;
    private static int pulseDuration = 1;

    static void pulse(net.minecraft.client.multiplayer.ClientLevel level, Vec3 point, int radius, int duration, float amplitude) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.distanceToSqr(point) >= radius * radius)
            return;
        long now = level.getGameTime();
        float strength = amplitude * (1 - (float) player.position().distanceTo(point) / radius);
        if (strength < pulseAt(now))
            return;
        pulseTick = now;
        pulseStrength = strength;
        pulseDuration = duration;
    }

    private static float pulseAt(long now) {
        long age = now - pulseTick;
        return age >= 0 && age < pulseDuration ? pulseStrength * (1 - (float) age / pulseDuration) : 0;
    }

    @SubscribeEvent
    public static void updateShake(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof WallEntity wall) || !wall.level().isClientSide
            || wall.canBeCollidedWith() || wall.age() >= 20)
            return;
        var player = Minecraft.getInstance().player;
        if (player == null)
            return;
        long now = wall.level().getGameTime();
        if (now != shakeTick) {
            shakeTick = now;
            shakeStrength = 0;
        }
        float strength = .05F * (1 - player.distanceTo(wall) / 10) * (1 - wall.age() / 20F);
        shakeStrength = Math.max(shakeStrength, strength);
    }

    @SubscribeEvent
    public static void shakeCamera(ViewportEvent.ComputeCameraAngles event) {
        var client = Minecraft.getInstance();
        if (client.level == null)
            return;
        long now = client.level.getGameTime();
        float strength = now == shakeTick ? shakeStrength : 0;
        strength = Math.max(strength, pulseAt(now));
        if (strength <= 0)
            return;
        strength *= client.options.screenEffectScale().get().floatValue();
        float t = (float) (client.level.getGameTime() % 1000 + event.getPartialTick());
        event.setPitch(event.getPitch() + Mth.sin(t * 2.31F) * strength);
        event.setYaw(event.getYaw() + Mth.cos(t * 1.73F) * strength);
    }
    static Vec3 column(int i, float time) {
        float root = -50 + 2 * Math.min(1, time / .6333F);
        float[] keys = TIMES[i];
        int k = 0;
        while (k < keys.length - 2 && time > keys[k + 1])
            k++;
        float t = Mth.clamp((time - keys[k]) / (keys[k + 1] - keys[k]), 0, 1);
        float x = X[i] + Mth.lerp(t, shake(X_RATE, k, i, time), shake(X_RATE, k + 1, i, time));
        float y = -root - Mth.lerp(t, HEIGHT[k], HEIGHT[k + 1]);
        float z = Mth.lerp(t, shake(Z_RATE, k, i, time), shake(Z_RATE, k + 1, i, time));
        return new Vec3(x, y, z);
    }

    @Override
    public ResourceLocation getTextureLocation(WallEntity wall) {
        return TEXTURE;
    }

    private static float shake(int[] rates, int frame, int column, float time) {
        if (frame >= rates.length)
            return 0;
        float angle = (rates[frame] * time + column * 500) * Mth.DEG_TO_RAD;
        return rates == X_RATE ? Mth.cos(angle) : Mth.sin(angle);
    }

    @Override
    public void render(WallEntity wall, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
        int light) {
        float time = Math.min(1, (wall.age() + partialTick) / 20);

        var vertices = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(180));
        for (int i = 0; i < TIMES.length; i++) {
            var offset = column(i, time);
            pillar.setPos((float) offset.x, (float) offset.y, (float) offset.z);
            pillar.render(pose, vertices, light, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
        super.render(wall, yaw, partialTick, pose, buffers, light);
    }
}
