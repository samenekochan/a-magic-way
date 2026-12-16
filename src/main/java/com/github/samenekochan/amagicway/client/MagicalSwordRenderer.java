package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.entity.MagicalSword;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class MagicalSwordRenderer extends EntityRenderer<MagicalSword> {
    static final ModelResourceLocation MODEL = ModelResourceLocation.standalone(
        ResourceLocation.fromNamespaceAndPath("amw", "item/magical_sword_projectile"));
    private final ItemRenderer items;
    private final ModelManager models;

    MagicalSwordRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
        models = context.getModelManager();
    }

    @Override
    public void render(MagicalSword sword, float yaw, float tick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(yaw - 90));
        pose.mulPose(Axis.ZP.rotationDegrees(net.minecraft.util.Mth.lerp(tick, sword.xRotO, sword.getXRot()) - 45));
        pose.translate(-.5, -.5, -.5);
        items.renderModelLists(models.getModel(MODEL), ItemStack.EMPTY, LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(sword))));
        pose.popPose();
        super.render(sword, yaw, tick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MagicalSword entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
