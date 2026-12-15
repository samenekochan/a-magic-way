package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import com.mojang.blaze3d.vertex.PoseStack;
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
import com.mojang.math.Axis;

// #anchor Animation : animation.ice_spike.start
@SuppressWarnings("null")
final class IceSpikeRenderer extends EntityRenderer<TimedSpellEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "textures/entity/ice_spike.png");
    private final ModelPart root;
    private final ModelPart[] spikes = new ModelPart[4];

    IceSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        var mesh = new MeshDefinition();
        var base = mesh.getRoot().addOrReplaceChild("base",
            CubeListBuilder.create().texOffs(-20, 44).addBox(-10, -.01F, -10, 20, 0, 20), PartPose.ZERO);
        base.addOrReplaceChild("body_0", CubeListBuilder.create().addBox(-4, -5, -4, 8, 13, 8),
            pivot(-1.51819F, 6.83407F, 2.42371F, -20, -17.5F, 0));
        base.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(32, 0).addBox(-2, -4.5F, -2, 4, 10, 4),
            pivot(3.35318F, 4.09309F, -4.29055F, 16.73634F, -5.188F, 16.73634F));
        base.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(0, 21).addBox(-3, -5.5F, -3, 6, 11, 6),
            pivot(-5.39077F, 4.78108F, -2.2944F, 16.73634F, 37.688F, -16.73634F));
        base.addOrReplaceChild("body_3", CubeListBuilder.create().texOffs(24, 21).addBox(-2, -9.5F, -2, 4, 19, 4),
            pivot(-.24747F, 8.75175F, -3.75621F, 6.73634F, 10.188F, 3.26366F));
        root = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("base");
        for (int i = 0; i < spikes.length; i++)
            spikes[i] = root.getChild("body_" + i);
    }

    private static PartPose pivot(float x, float y, float z, float pitch, float yaw, float roll) {
        return PartPose.offsetAndRotation(-x, -y, z, -pitch * Mth.DEG_TO_RAD, -yaw * Mth.DEG_TO_RAD,
            roll * Mth.DEG_TO_RAD);
    }

    private static void rise(ModelPart part, float t, float startY, float midY, float mid, float end,
        float turnStart, float turnEnd, float pitch, float yaw, float roll) {
        part.resetPose();
        part.y -= t < mid ? Mth.lerp(t / mid, startY, midY) : Mth.clampedLerp(midY, -2, (t - mid) / (end - mid));
        float angle = Mth.clamp((turnEnd - t) / (turnEnd - turnStart), 0, 1) * Mth.DEG_TO_RAD;
        part.xRot -= pitch * angle;
        part.yRot -= yaw * angle;
        part.zRot += roll * angle;
    }

    @Override
    public ResourceLocation getTextureLocation(TimedSpellEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(TimedSpellEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
        int light) {
        float t = Math.min(.5F, (entity.age() + partial) / 20);
        float scale = t < .2F ? .5F + 3 * t : Mth.clampedLerp(1.1F, 1, (t - .2F) / .25F);
        int seed = entity.getUUID().hashCode();
        scale *= 1 + (seed & 1);
        rise(spikes[0], t, -13, -2.67F, .15F, .35F, 0, .45F, 32.0022F, 24.44821F, 5.2872F);
        rise(spikes[1], t, -11, -1.27F, .15F, .4F, .1F, .3F, -25.82087F, -19.77628F, 3.10834F);
        rise(spikes[2], t, -12, -1.75F, .2F, .35F, .05F, .5F, -42.5F, 0, 0);
        rise(spikes[3], t, -19, -3.25F, .15F, .35F, .1F, .45F, -27.5F, 0, 0);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Math.floorMod(seed, 361)));
        pose.scale(-scale, -scale, scale);
        root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
