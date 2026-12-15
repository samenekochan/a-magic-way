package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@SuppressWarnings("null")
final class TornadoRenderer extends EntityRenderer<TimedSpellEntity> {
    private static final ResourceLocation WIND = ResourceLocation.withDefaultNamespace("textures/entity/breeze/breeze_wind.png");
    private final ModelPart wind, bottom, middle, top;

    TornadoRenderer(EntityRendererProvider.Context context) {
        super(context);
        wind = context.bakeLayer(ModelLayers.BREEZE_WIND).getChild("wind_body");
        bottom = wind.getChild("wind_bottom");
        middle = bottom.getChild("wind_mid");
        top = middle.getChild("wind_top");
    }

    @Override
    public ResourceLocation getTextureLocation(TimedSpellEntity entity) {
        return WIND;
    }

    @Override
    public void render(TimedSpellEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
        int light) {
        float ticks = entity.age() + partial;
        float angle = -.1F * Mth.PI * ticks;
        float cos = Mth.cos(angle), sin = Mth.sin(angle);
        top.setPos(.6F * cos, -6, .6F * sin);
        middle.setPos(.4F * sin, -7, .8F * cos);
        bottom.setPos(-.25F * cos, 24, -.25F * sin);
        pose.pushPose();
        pose.translate(0, 1.5, 0);
        pose.scale(-1, -1, 1);
        wind.render(pose, buffers.getBuffer(RenderType.breezeWind(WIND, ticks * .02F % 1, 0)), light,
            OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
