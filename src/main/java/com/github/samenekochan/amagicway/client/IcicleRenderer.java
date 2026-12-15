package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.SpellProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// #anchor Animation : Icicle projectile with per-face UVs
@SuppressWarnings("null")
final class IcicleRenderer extends EntityRenderer<SpellProjectile> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "textures/entity/icicle_projectile.png");

    // Each source cuboid is one pixel deep. Side faces sample the edge texels.
    private record Slice(int x, int y, int width, int height, int u, int v) {
        void draw(PoseStack.Pose pose, VertexConsumer out, int light) {
            int right = x + width, top = y + height;
            quad(pose, out, light, x, y, 1, width, 0, 0, 0, height, 0, u + width, v + height, -width, -height);
            quad(pose, out, light, right, y, 0, -width, 0, 0, 0, height, 0, u, v + height, width, -height);
            quad(pose, out, light, right, y, 1, 0, 0, -1, 0, height, 0, u, v + height, 1, -height);
            quad(pose, out, light, x, y, 0, 0, 0, 1, 0, height, 0, u + width - 1, v + height, 1, -height);
            quad(pose, out, light, x, top, 1, width, 0, 0, 0, 0, -1, u + width, v, -width, 1);
            quad(pose, out, light, x, y, 0, width, 0, 0, 0, 0, 1, u + width, v + height, -width, -1);
        }
    }

    private static final Slice[] MODEL = {
        new Slice(-2, -3, 5, 5, 11, 0), new Slice(3, -7, 2, 8, 9, 1),
        new Slice(5, -8, 1, 8, 8, 2), new Slice(6, -9, 1, 7, 7, 4),
        new Slice(0, -6, 3, 3, 11, 5), new Slice(-1, -5, 1, 2, 14, 5),
        new Slice(7, -9, 1, 5, 6, 6), new Slice(8, -10, 1, 4, 5, 8),
        new Slice(2, -7, 1, 1, 11, 8), new Slice(4, -8, 1, 1, 9, 9),
        new Slice(9, -10, 1, 2, 4, 10), new Slice(10, -11, 1, 1, 3, 12)
    };

    private static void quad(PoseStack.Pose pose, VertexConsumer out, int light, int x, int y, int z,
        int ax, int ay, int az, int bx, int by, int bz, int u, int v, int du, int dv) {
        int nx = Integer.signum(ay * bz - az * by);
        int ny = Integer.signum(az * bx - ax * bz);
        int nz = Integer.signum(ax * by - ay * bx);
        for (int i = 0; i < 4; i++) {
            int a = i == 1 || i == 2 ? 1 : 0;
            int b = i >= 2 ? 1 : 0;
            out.addVertex(pose, x + a * ax + b * bx, y + a * ay + b * by, z + a * az + b * bz)
                .setColor(-1).setUv((u + a * du) / 16F, (v + b * dv) / 16F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    IcicleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(SpellProjectile entity) {
        return TEXTURE;
    }

    @Override
    public void render(SpellProjectile entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
        int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, entity.xRotO, entity.getXRot())));
        pose.mulPose(Axis.ZP.rotationDegrees(-90));
        pose.mulPose(Axis.YP.rotationDegrees(-45));
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        var vertices = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        for (var slice : MODEL)
            slice.draw(pose.last(), vertices, light);
        pose.popPose();
    }
}
