package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.entity.IceSculpture;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

final class IceSculptureRenderer extends HumanoidMobRenderer<IceSculpture, PlayerModel<IceSculpture>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "amagicway", "textures/entity/magic/ice_sculpture.png");

    IceSculptureRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), .5F);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(IceSculpture entity) {
        return TEXTURE;
    }
}
