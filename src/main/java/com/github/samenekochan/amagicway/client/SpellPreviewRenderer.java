package com.github.samenekochan.amagicway.client;

import java.util.HashSet;
import java.util.Set;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.soul.CastingHudState.Phase;
import com.github.samenekochan.amagicway.spell.SpellPreview;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// #anchor Casting : Transient, owner-only spell previews
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
public final class SpellPreviewRenderer {
    private static final Set<ResourceLocation> REPORTED = new HashSet<>();

    private SpellPreviewRenderer() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || !player.isAlive() || player.isSpectator() || !CastingWeaponUse.isCastable(player))
            return;
        var state = player.getData(ModAttachments.CASTING_HUD);
        if (state.phase() != Phase.CHARGING && state.phase() != Phase.READY)
            return;
        var id = player.getData(ModAttachments.ACTIVE_SPELL).orElse(null);
        if (id == null)
            return;
        var spell = SpellRegistry.INSTANCE.castable(id).orElse(null);
        if (spell == null)
            return;
        var drawing = new Drawing(event.getPoseStack(), event.getCamera().getPosition(), mc.renderBuffers().bufferSource());
        try {
            spell.effect().onPreview(new SpellPreview(player, player.getUsedItemHand(), state,
                event.getPartialTick().getGameTimeDeltaPartialTick(false), drawing));
        } catch (RuntimeException error) {
            if (REPORTED.add(id))
                LogUtils.getLogger().error("Preview failed for spell {}", id, error);
        } finally {
            drawing.finish();
        }
    }

    private static final class Drawing implements SpellPreview.Drawing {
        private final PoseStack pose;
        private final Vec3 camera;
        private final MultiBufferSource.BufferSource buffers;
        private boolean used;

        Drawing(PoseStack pose, Vec3 camera, MultiBufferSource.BufferSource buffers) {
            this.pose = pose;
            this.camera = camera;
            this.buffers = buffers;
        }

        private VertexConsumer lines() {
            used = true;
            return buffers.getBuffer(RenderType.lines());
        }

        @Override
        public void box(AABB bounds, int argb) {
            LevelRenderer.renderLineBox(pose, lines(), bounds.move(-camera.x, -camera.y, -camera.z),
                (argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
        }

        @Override
        public void line(Vec3 from, Vec3 to, int argb) {
            var direction = to.subtract(from).normalize();
            if (direction.lengthSqr() == 0)
                return;
            var buffer = lines();
            vertex(buffer, from.subtract(camera), direction, argb);
            vertex(buffer, to.subtract(camera), direction, argb);
        }

        private void vertex(VertexConsumer buffer, Vec3 point, Vec3 direction, int color) {
            buffer.addVertex(pose.last(), (float) point.x, (float) point.y, (float) point.z).setColor(color)
                .setNormal(pose.last(), (float) direction.x, (float) direction.y, (float) direction.z);
        }

        void finish() {
            if (used)
                buffers.endBatch(RenderType.lines());
        }
    }
}
