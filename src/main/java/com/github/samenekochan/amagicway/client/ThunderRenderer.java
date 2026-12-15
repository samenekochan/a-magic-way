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
import net.minecraft.client.renderer.RenderStateShard;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.math.Axis;
import java.io.IOException;
import java.io.UncheckedIOException;

// #anchor Animation : Stepped 12 FPS lightning segments
@SuppressWarnings("null")
final class ThunderRenderer extends EntityRenderer<TimedSpellEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "textures/entity/thunder_effect.png");
    private final ModelPart[] frames = new ModelPart[8];
    private final ModelPart[] nearFrames = new ModelPart[8];

    ThunderRenderer(EntityRendererProvider.Context context) {
        super(context);
        var path = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "bedrock/thunder_effect.animation.json");
        try (var reader = context.getResourceManager().openAsReader(path)) {
            var bones = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("animations")
                .getAsJsonObject("animation.thunder_effect.cycle").getAsJsonObject("bones");
            int i = 0;
            for (String time : bones.getAsJsonObject("rot").getAsJsonObject("rotation").keySet()) {
                if (i == frames.length)
                    break; // The final key repeats frame zero.
                frames[i] = bake(bones, time, false);
                nearFrames[i++] = bake(bones, time, true);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static float[] key(JsonObject bone, String channel, String time) {
        var value = bone.getAsJsonObject(channel).get(time);
        var vector = value.isJsonArray() ? value.getAsJsonArray() : value.getAsJsonObject().getAsJsonArray("post");
        return new float[] { vector.get(0).getAsFloat(), vector.get(1).getAsFloat(), vector.get(2).getAsFloat() };
    }

    private static ModelPart bake(JsonObject bones, String time, boolean near) {
        var mesh = new MeshDefinition();
        var rotation = bones.getAsJsonObject("rot");
        var r = key(rotation, "rotation", time);
        float rad = Mth.DEG_TO_RAD;
        var root = mesh.getRoot().addOrReplaceChild("rot", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0, 0, -8, -r[0] * rad, -r[1] * rad, r[2] * rad));
        for (int i = 0; i < 9; i++) {
            String name = "stick_" + i;
            var bone = bones.getAsJsonObject(name);
            var p = key(bone, "position", time);
            // Each segment extends 16 pixels back toward the eye, plus half a block for the pivot.
            if (near && p[2] > -24)
                continue;
            var a = key(bone, "rotation", time);
            root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1, -16, -1, 2, 16, 2)
                .texOffs(0, 0).addBox(-2, -16.5F, -2, 4, 17, 4),
                PartPose.offsetAndRotation(-p[0], -p[1], p[2], -(90 + a[0]) * rad, -a[1] * rad, a[2] * rad));
        }
        var part = LayerDefinition.create(mesh, 32, 32).bakeRoot().getChild("rot");
        part.xScale = part.yScale = part.zScale = key(rotation, "scale", time)[0];
        return part;
    }

    @Override
    public ResourceLocation getTextureLocation(TimedSpellEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(TimedSpellEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
        int light) {
        int frame = (int) ((entity.age() + partial) * .6F) % frames.length;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-entity.getXRot()));
        pose.scale(-1, -1, 1);
        var type = RenderType.EYES.apply(TEXTURE, RenderStateShard.LIGHTNING_TRANSPARENCY);
        boolean near = entityRenderDispatcher.distanceToSqr(entity) < 1;
        var model = near ? nearFrames[frame] : frames[frame];
        model.render(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
