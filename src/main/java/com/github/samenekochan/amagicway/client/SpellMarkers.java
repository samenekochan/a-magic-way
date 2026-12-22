package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.spell.PrivateMarkers;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class SpellMarkers {
    private static final Map<UUID, Long> SOULS = new HashMap<>();
    private static final Map<UUID, Long> EXPIRY = new HashMap<>();
    private static UUID viewer;

    private SpellMarkers() {}

    public static void show(Player player, PrivateMarkers packet) {
        long now = player.level().getGameTime();
        if (!player.getUUID().equals(viewer))
            clear();
        viewer = player.getUUID();
        var markers = packet.souls() ? SOULS : EXPIRY;
        markers.values().removeIf(end -> end <= now);
        for (var id : packet.targets())
            markers.merge(id, now + packet.ticks(), Math::max);
    }

    public static boolean visible(Entity entity) {
        return !EXPIRY.isEmpty() && EXPIRY.getOrDefault(entity.getUUID(), 0L) > entity.level().getGameTime();
    }

    // Soul Detection draws only the head orb through walls. Other markers retain their outline.
    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (SOULS.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;
        var mc = Minecraft.getInstance();
        var level = mc.level;
        if (level == null)
            return;
        long now = level.getGameTime();
        SOULS.values().removeIf(end -> end <= now);
        if (SOULS.isEmpty())
            return;
        var pose = event.getPoseStack();
        var camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var buffers = mc.renderBuffers().bufferSource();
        for (var entity : level.entitiesForRendering()) {
            Long end = SOULS.get(entity.getUUID());
            if (end == null || !entity.isAlive())
                continue;
            var pos = entity.getPosition(partial).subtract(camera);
            float angle = (400 - (end - now) + partial) * (45 * Mth.DEG_TO_RAD / 20);
            var core = SoulLayer.MODEL.getChild("core");
            var shell = SoulLayer.MODEL.getChild("shell");
            core.setRotation(-3 * angle, -2 * angle, angle);
            shell.setRotation(2 * angle, angle, -3 * angle);
            pose.pushPose();
            pose.translate(pos.x, pos.y + entity.getEyeHeight(), pos.z);
            var vertices = buffers.getBuffer(SoulLayer.TYPE);
            core.render(pose, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            core.translateAndRotate(pose);
            shell.render(pose, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0x99ffffff);
            pose.popPose();
        }
        // NO_DEPTH_TEST leaves the previous pass's depth test untouched in 1.21.1.
        RenderSystem.disableDepthTest();
        try {
            buffers.endBatch(SoulLayer.TYPE);
        } finally {
            RenderSystem.enableDepthTest();
        }
    }

    private abstract static class SoulLayer extends RenderType {
        static final net.minecraft.client.model.geom.ModelPart MODEL = OrbRenderer.model();
        static final RenderType TYPE = create("amw_soul", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
            1536, false, false, CompositeState.builder()
                .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                .setTextureState(new TextureStateShard(ResourceLocation.fromNamespaceAndPath("amagicway",
                    "textures/entity/magic/nature_orb.png"), false, false))
                .setTransparencyState(LIGHTNING_TRANSPARENCY)
                .setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE)
                .setOverlayState(OVERLAY).createCompositeState(false));

        private SoulLayer() {
            super("amw_soul", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536,
                false, false, () -> {}, () -> {});
        }
    }

    public static void clear() {
        EXPIRY.clear();
        SOULS.clear();
        viewer = null;
    }
}
