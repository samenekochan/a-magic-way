package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.spell.MagicFreeze;
import net.minecraft.client.Minecraft;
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

@SuppressWarnings("null")
final class FreezeRenderer extends EntityRenderer<TimedSpellEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "textures/entity/freeze_effect.png");
    private final ModelPart ice;

    FreezeRenderer(EntityRendererProvider.Context context) {
        super(context);
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-4, -7, -5, 10, 7, 10)
            .texOffs(36, 11).addBox(-5, -16, -2, 12, 9, 9)
            .texOffs(0, 64).addBox(-3, -24, 1, 9, 8, 6), PartPose.ZERO);
        root.addOrReplaceChild("lower", CubeListBuilder.create().texOffs(40, 54)
            .addBox(-4.5F, -4.5F, -4.5F, 9, 9, 9), PartPose.offsetAndRotation(-3.5F, -6.5F, -2.5F, 0, -Mth.HALF_PI, 0));
        root.addOrReplaceChild("front", CubeListBuilder.create().texOffs(36, 29)
            .addBox(-3.5F, -8, -4.5F, 7, 16, 9), PartPose.offsetAndRotation(.5F, -11, -3.5F, 0, Mth.PI, 0));
        root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-6, -5, -5, 12, 10, 10), PartPose.offsetAndRotation(0, -21, -4, 0, Mth.PI, 0));
        root.addOrReplaceChild("side", CubeListBuilder.create().texOffs(0, 20)
            .addBox(-5, -9.5F, -4, 10, 19, 8), PartPose.offsetAndRotation(4, -12.5F, 0, 0, Mth.PI, 0));
        ice = LayerDefinition.create(mesh, 128, 128).bakeRoot();
    }

    @Override
    public ResourceLocation getTextureLocation(TimedSpellEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(TimedSpellEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
        int light) {
        var target = entity.frozenTarget();
        var mc = Minecraft.getInstance();
        if (target == null || (target == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()))
            return;
        float amount = MagicFreeze.amount(target, partial);
        if (amount <= 0)
            return;
        float scale = .2F + .8F * amount;
        int alpha = Math.round(255 * Math.min(1, amount / .6F));
        pose.pushPose();
        var offset = target.getPosition(partial).subtract(entity.getPosition(partial));
        pose.translate(offset.x, offset.y, offset.z);
        pose.scale(-scale, -scale, scale);
        ice.render(pose, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light, OverlayTexture.NO_OVERLAY,
            (alpha << 24) | 0xffffff);
        pose.popPose();
    }
}
