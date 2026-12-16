package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.entity.DecoyObelisk;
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

final class DecoyRenderer extends EntityRenderer<DecoyObelisk> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "amagicway", "textures/entity/magic/decoy_obelisk.png");
    private final ModelPart model;

    DecoyRenderer(EntityRendererProvider.Context context) {
        super(context);
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(20, 22).addBox(-3, -3, -2, 6, 3, 4)
            .texOffs(0, 22).addBox(-2, -3, -3, 4, 1, 6)
            .texOffs(0, 0).addBox(-1, -9, -4, 2, 4, 1)
            .texOffs(0, 0).addBox(-4, -13, -3, 8, 10, 6)
            .texOffs(0, 16).addBox(-6, -9, -1, 12, 4, 2), PartPose.ZERO);
        model = LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    @Override
    public void render(DecoyObelisk entity, float yaw, float tick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.scale(-1, -1, 1);
        model.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, yaw, tick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(DecoyObelisk entity) {
        return TEXTURE;
    }
}
