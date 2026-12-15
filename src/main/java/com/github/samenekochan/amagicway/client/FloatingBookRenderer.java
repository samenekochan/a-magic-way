package com.github.samenekochan.amagicway.client;

import java.util.Map;
import java.util.WeakHashMap;
import com.github.samenekochan.amagicway.block.LearningStationBlock.Book;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

@SuppressWarnings("null")
final class FloatingBookRenderer implements BlockEntityRenderer<Book> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "amagicway", "textures/entity/magic/floating_magic_book.png");
    private final BlockEntityRendererProvider.Context context;
    private final Map<Book, Motion> motions = new WeakHashMap<>();
    private final ModelPart model = createBook();

    FloatingBookRenderer(BlockEntityRendererProvider.Context context) {
        this.context = context;
    }

    // #anchor Learning Station : floating_magic_book.geo.json, centered on the spine
    private static ModelPart createBook() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var cover = new CubeDeformation(0.01f);
        var paper = new CubeDeformation(0.001f);
        root.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(12, 0)
            .addBox(-1, -5, 0, 2, 10, 0, cover), PartPose.ZERO);
        var inner = root.addOrReplaceChild("inner", CubeListBuilder.create(), PartPose.ZERO);
        for (boolean left : new boolean[] { true, false }) {
            String side = left ? "left" : "right";
            root.addOrReplaceChild(side + "Cover", CubeListBuilder.create().texOffs(left ? 0 : 16, 0)
                .addBox(left ? -6 : 0, -5, 0, 6, 10, 0, cover), PartPose.offset(left ? -1 : 1, 0, 0));
            inner.addOrReplaceChild(side + "Book", CubeListBuilder.create().texOffs(left ? 12 : 0, 10)
                .addBox(left ? -5 : 0, -4, 0, 5, 8, 1), PartPose.ZERO);
            inner.addOrReplaceChild(side + "Page", CubeListBuilder.create().texOffs(left ? 29 : 24, 10)
                .addBox(left ? -5 : 0, -4, 0, 5, 8, 0, paper), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 32).bakeRoot();
    }

    @Override
    public AABB getRenderBoundingBox(Book book) {
        return new AABB(book.getBlockPos()).expandTowards(0, 1, 0);
    }

    @Override
    public void render(Book book, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var level = book.getLevel();
        if (level == null)
            return;
        var origin = book.getBlockPos().getBottomCenter().add(0, 0.8, 0);
        var delta = context.getBlockEntityRenderDispatcher().camera.getPosition().subtract(origin);
        double now = (level.getGameTime() + (double) partialTick) / 20;
        var motion = motions.computeIfAbsent(book, key -> new Motion(now));
        motion.update(now, delta.lengthSqr() < 49, (float) Math.toDegrees(Math.atan2(delta.x, delta.z)));
        float closed = 1 - motion.open;
        float cover = (15 + 74.5f * closed) * Mth.DEG_TO_RAD;
        model.getChild("leftCover").yRot = -cover;
        model.getChild("rightCover").yRot = cover;
        var inner = model.getChild("inner");
        inner.z = -motion.open;
        float pages = (12.5f + 77.5f * closed) * Mth.DEG_TO_RAD;
        inner.getChild("leftBook").yRot = -pages;
        inner.getChild("rightBook").yRot = pages;
        inner.getChild("leftPage").yRot = (-20 + Mth.lerp(motion.open, -70, motion.left)) * Mth.DEG_TO_RAD;
        inner.getChild("rightPage").yRot = (20 + Mth.lerp(motion.open, 70, motion.right)) * Mth.DEG_TO_RAD;

        pose.pushPose();
        double bob = Math.sin(Math.toRadians((now - motion.start) * 74));
        pose.translate(0.5, 0.8 + (3.1 + 1 + bob) / 16, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(motion.yaw));
        pose.mulPose(Axis.XP.rotationDegrees(105));
        model.render(pose, buffers.getBuffer(RenderType.entityCutout(TEXTURE)), light, overlay);
        pose.popPose();
    }

    // #anchor Learning Station : camera transitions and one-shot page turns
    private static final class Motion {
        final double start;
        double changed;
        boolean facing;
        float open, initialOpen, yaw, initialYaw, left, right;

        Motion(double now) {
            start = changed = now;
        }

        void update(double now, boolean near, float cameraYaw) {
            if (near != facing) {
                facing = near;
                changed = now;
                initialOpen = open;
                initialYaw = yaw;
            }
            float seconds = (float) (now - changed);
            float blend = Mth.clamp(seconds / 0.5f, 0, 1);
            open = Mth.lerp(blend, initialOpen, facing ? 1 : 0);
            float target = facing ? cameraYaw : initialYaw - seconds * 50;
            yaw = Mth.rotLerp(blend, initialYaw, target);
            if (facing) {
                left = LEFT.sample(seconds);
                right = RIGHT.sample(seconds);
            }
        }
    }

    // Original rotation keys in seconds and degrees. Plain keys use linear interpolation.
    private static final Track LEFT = new Track(
        new float[] { 0, .5f, .625f, .6667f, .9167f, .9583f, 1.0417f, 1.0833f, 1.125f, 1.25f },
        new float[] { -70, -150, 7.5f, 7.5f, 7.5f, -150, 7.5f, 7.5f, -150, 0 },
        new boolean[] { true, true, true, false, false, true, true, false, true });
    private static final Track RIGHT = new Track(
        new float[] { 0, .5f, .5833f, .625f, .7083f, .75f, .7917f, .875f, .9167f, 1.0833f, 1.125f },
        new float[] { 70, -10, -7.5f, -7.5f, 147.5f, -7.5f, -7.5f, 147.5f, -7.5f, -7.5f, 0 },
        new boolean[] { true, true, false, true, true, false, true, true, false, true });

    private record Track(float[] times, float[] angles, boolean[] smooth) {
        float sample(float seconds) {
            int last = times.length - 1;
            for (int i = 0; i < last; i++) {
                if (seconds >= times[i + 1])
                    continue;
                float t = Mth.inverseLerp(seconds, times[i], times[i + 1]);
                return smooth[i] ? Mth.catmullrom(t, angles[Math.max(0, i - 1)], angles[i],
                    angles[i + 1], angles[Math.min(last, i + 2)]) : Mth.lerp(t, angles[i], angles[i + 1]);
            }
            return angles[last];
        }
    }
}
