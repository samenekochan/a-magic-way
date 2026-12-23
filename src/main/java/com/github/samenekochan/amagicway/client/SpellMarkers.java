package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.spell.PrivateMarkers;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class SpellMarkers {
    private static final Map<UUID, Long> SOULS = new HashMap<>();
    private static final Map<UUID, Long> TARGETS = new HashMap<>();
    private static UUID viewer;

    private SpellMarkers() {}

    public static void show(Player player, PrivateMarkers packet) {
        long now = player.level().getGameTime();
        if (!player.getUUID().equals(viewer))
            clear();
        viewer = player.getUUID();
        var markers = packet.souls() ? SOULS : TARGETS;
        markers.values().removeIf(end -> end <= now);
        for (var id : packet.targets())
            markers.merge(id, now + packet.ticks(), Math::max);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || (SOULS.isEmpty() && TARGETS.isEmpty()))
            return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !mc.player.getUUID().equals(viewer))
            return;
        renderMarkers(event, mc, SOULS, MarkerLayer.SOUL);
        renderMarkers(event, mc, TARGETS, MarkerLayer.TARGET);
    }

    private static void renderMarkers(RenderLevelStageEvent event, Minecraft mc, Map<UUID, Long> markers, RenderType layer) {
        var level = mc.level;
        if (level == null || markers.isEmpty())
            return;
        long now = level.getGameTime();
        markers.values().removeIf(end -> end <= now);
        if (markers.isEmpty())
            return;
        var pose = event.getPoseStack();
        var camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var buffers = mc.renderBuffers().bufferSource();
        for (var entity : level.entitiesForRendering()) {
            Long end = markers.get(entity.getUUID());
            if (end == null || !entity.isAlive())
                continue;
            var pos = entity.getPosition(partial).subtract(camera);
            if (layer == MarkerLayer.TARGET) {
                // Original 2d_image scale: camera distance / 16 * size (2).
                var center = pos.add(0, 1, 0);
                float scale = (float) (center.length() / 8);
                pose.pushPose();
                pose.translate(center.x, center.y, center.z);
                pose.mulPose(event.getCamera().rotation());
                pose.scale(scale, scale, scale);
                var quad = buffers.getBuffer(layer);
                corner(quad, pose.last(), 0, 1);
                corner(quad, pose.last(), 1, 1);
                corner(quad, pose.last(), 1, 0);
                corner(quad, pose.last(), 0, 0);
                pose.popPose();
                continue;
            }
            float angle = (400 - (end - now) + partial) * (45 * Mth.DEG_TO_RAD / 20);
            var core = MarkerLayer.MODEL.getChild("core");
            var shell = MarkerLayer.MODEL.getChild("shell");
            core.setRotation(-3 * angle, -2 * angle, angle);
            shell.setRotation(2 * angle, angle, -3 * angle);
            pose.pushPose();
            pose.translate(pos.x, pos.y + entity.getEyeHeight(), pos.z);
            var vertices = buffers.getBuffer(layer);
            core.render(pose, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            core.translateAndRotate(pose);
            shell.render(pose, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0x99ffffff);
            pose.popPose();
        }
        // NO_DEPTH_TEST leaves the previous pass's depth test untouched in 1.21.1.
        RenderSystem.disableDepthTest();
        try {
            buffers.endBatch(layer);
        } finally {
            RenderSystem.enableDepthTest();
        }
    }

    private static void corner(VertexConsumer quad, PoseStack.Pose pose, int u, int v) {
        quad.addVertex(pose, u - .5F, .5F - v, 0).setColor(-1).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 0, 1);
    }

    private abstract static class MarkerLayer extends RenderType {
        static final net.minecraft.client.model.geom.ModelPart MODEL = OrbRenderer.model();
        static final RenderType SOUL = marker("amw_soul", "nature_orb");
        static final RenderType TARGET = marker("amw_target", "target");

        private static RenderType marker(String name, String texture) {
            return create(name, DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                1536, false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                    .setTextureState(new TextureStateShard(ResourceLocation.fromNamespaceAndPath("amagicway",
                        "textures/entity/magic/" + texture + ".png"), false, false))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE)
                    .setOverlayState(OVERLAY).createCompositeState(false));
        }

        private MarkerLayer() {
            super("amw_soul", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536,
                false, false, () -> {}, () -> {});
        }
    }

    public static void clear() {
        TARGETS.clear();
        SOULS.clear();
        viewer = null;
    }
}
