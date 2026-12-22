package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.SpellProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@SuppressWarnings("null")
final class OrbRenderer extends EntityRenderer<SpellProjectile> {
    private static final ResourceLocation FIRE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "textures/entity/fire_orb.png");
    private static final ResourceLocation THUNDER = ResourceLocation.fromNamespaceAndPath("amagicway",
        "textures/entity/magic/thunder_orb.png");
    private static final ResourceLocation WIND = ResourceLocation.fromNamespaceAndPath("amagicway",
        "textures/entity/magic/wind_orb.png");
    private static final ResourceLocation WATER = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "textures/entity/water_orb.png");
    private final ModelPart core;
    private final ModelPart shell;

    OrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        var root = model();
        core = root.getChild("core");
        shell = root.getChild("shell");
    }

    static ModelPart model() {
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("core",
            CubeListBuilder.create().texOffs(0, 8).addBox(-1, -1, -1, 2, 2, 2), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("shell", CubeListBuilder.create()
            .addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-.25F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot();
    }

    @Override
    public ResourceLocation getTextureLocation(SpellProjectile orb) {
        if (orb.windOrb())
            return WIND;
        return orb.thunderOrb() ? THUNDER : orb.waterOrb() ? WATER : FIRE;
    }

    @Override
    public void render(SpellProjectile orb, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
        int light) {
        float angle = (orb.tickCount + partial) * (45 * Mth.DEG_TO_RAD / 20);
        core.setRotation(-3 * angle, -2 * angle, angle);
        shell.setRotation(2 * angle, angle, -3 * angle);
        var texture = getTextureLocation(orb);
        core.render(pose, buffers.getBuffer(RenderType.entityCutout(texture)), LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY);
        pose.pushPose();
        core.translateAndRotate(pose);
        shell.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture, false)), light,
            OverlayTexture.NO_OVERLAY, 0x99ffffff);
        pose.popPose();
    }
}
