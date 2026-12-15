package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.entity.SoulFragment;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

@SuppressWarnings("null")
public final class SoulRenderer extends EntityRenderer<SoulFragment> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("amagicway",
        "textures/entity/magic/soul_fragment.png");

    public SoulRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(SoulFragment soul) {
        return TEXTURE;
    }

    @Override
    public void render(SoulFragment soul, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        var vertices = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        vertex(vertices, pose.last(), 0, 1);
        vertex(vertices, pose.last(), 1, 1);
        vertex(vertices, pose.last(), 1, 0);
        vertex(vertices, pose.last(), 0, 0);
        pose.popPose();
        super.render(soul, yaw, partial, pose, buffers, light);
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, int u, int v) {
        vertices.addVertex(pose, (u - .5F) * .4375F, (1 - v) * .4375F, 0).setColor(-1).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 0, 1);
    }
}
