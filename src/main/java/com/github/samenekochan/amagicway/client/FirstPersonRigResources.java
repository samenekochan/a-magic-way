package com.github.samenekochan.amagicway.client;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import com.github.samenekochan.amagicway.AMagicWay;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;

// #anchor Client : Original First-Person Resources And Coordinate Boundary
public final class FirstPersonRigResources extends SimplePreparableReloadListener<FirstPersonRigResources.Data> {
    private static final List<String> ATTACHABLES = List.of("wand", "staff", "amethyst_wand", "amethyst_staff",
        "angelic_wand", "holy_staff", "lapis_lazuli_wand", "redstone_staff", "satanic_staff");
    @Nonnull
    public static final FirstPersonRigResources INSTANCE = new FirstPersonRigResources();

    public record Data(BedrockItemAnimation rig, Set<String> staffItems) {
    }

    private Data data;

    private FirstPersonRigResources() {
        // Built-in data is available even before the first client resource reload.
        data = load(path -> {
            var stream = FirstPersonRigResources.class.getResourceAsStream("/assets/amw/bedrock/" + path);
            if (stream == null)
                throw new IllegalArgumentException("Missing original animation resource: " + path);
            return new InputStreamReader(stream, StandardCharsets.UTF_8);
        });
    }

    @FunctionalInterface
    private interface Open {
        Reader open(String path) throws Exception;
    }

    private static Data load(Open resources) {
        try {
            JsonObject animation;
            JsonObject geometry;
            JsonObject playerAnimations;
            JsonObject playerGeometry;
            JsonObject playerEntity;
            try (var reader = resources.open("animations/item_hand.animation.json")) {
                animation = JsonParser.parseReader(reader).getAsJsonObject();
            }
            try (var reader = resources.open("models/item_hand.geo.json")) {
                geometry = JsonParser.parseReader(reader).getAsJsonObject();
            }
            try (var reader = resources.open("vanilla/player_firstperson.animation.json")) {
                playerAnimations = JsonParser.parseReader(reader).getAsJsonObject();
            }
            try (var reader = resources.open("vanilla/humanoid.custom.geo.json")) {
                playerGeometry = JsonParser.parseReader(reader).getAsJsonObject();
            }
            try (var reader = resources.open("vanilla/player.entity.json")) {
                playerEntity = JsonParser.parseReader(reader).getAsJsonObject();
            }
            Set<String> staffItems = new HashSet<>();
            for (String file : ATTACHABLES) {
                try (var reader = resources.open("attachables/" + file + ".json")) {
                    var description = JsonParser.parseReader(reader).getAsJsonObject()
                        .getAsJsonObject("minecraft:attachable").getAsJsonObject("description");
                    var animations = description.getAsJsonObject("animations");
                    if (animations.has("size")
                        && animations.get("size").getAsString().equals(BedrockItemAnimation.STAFF_SIZE))
                        staffItems.add(description.get("identifier").getAsString());
                }
            }
            return new Data(
                new BedrockItemAnimation(animation, geometry, playerAnimations, playerGeometry, playerEntity),
                Set.copyOf(staffItems));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Cannot load original first-person rig", exception);
        }
    }

    @Override
    @Nonnull
    @SuppressWarnings("null")
    protected Data prepare(@Nonnull ResourceManager manager, @Nonnull ProfilerFiller profiler) {
        return load(
            path -> manager.openAsReader(ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "bedrock/" + path)));
    }

    @Override
    protected void apply(@Nonnull Data prepared, @Nonnull ResourceManager manager, @Nonnull ProfilerFiller profiler) {
        data = prepared;
    }

    public double releaseDuration() {
        return data.rig().duration(BedrockItemAnimation.RELEASE);
    }

    // #anchor First person : Swing around the hand before applying the source rig
    static void swing(Matrix4f pose, int side, float progress) {
        if (progress <= 0 || progress >= 1)
            return;
        double phase = Math.sqrt(progress) * Math.PI;
        float arc = (float) Math.sin(phase);
        float yaw = (float) Math.sin(progress * progress * Math.PI);
        float rad = (float) Math.toRadians(1);
        float x = side * 0.56f;
        pose.translate(x - side * 0.4f * arc, -0.52f + 0.2f * (float) Math.sin(2 * phase),
                -0.72f - 0.2f * (float) Math.sin(progress * Math.PI))
            .rotateY(side * (45 - 20 * yaw) * rad)
            .rotateZ(-side * 20 * arc * rad)
            .rotateX(-80 * arc * rad)
            .rotateY(-side * 45 * rad)
            .translate(-x, 0.52f, 0.72f);
    }

    @SuppressWarnings("null") // Minecraft supplies non-null model/render objects for a live hand event.
    public void draw(RenderHandEvent event, LocalPlayer player, ItemStack stack, String clip, double seconds) {
        var minecraft = Minecraft.getInstance();
        int side = (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND ? player.getMainArm()
            : player.getMainArm().getOpposite()) == HumanoidArm.RIGHT ? 1 : -1;
        boolean staff = data.staffItems().contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (clip != null && !data.rig().supports(clip))
            clip = null;
        Matrix4f change = data.rig().cameraMatrix(clip, seconds, staff, side,
            player.getEyeHeight(net.minecraft.world.entity.Pose.STANDING));
        if (!change.isFinite()) {
            LogUtils.getLogger().error("Cannot render non-finite first-person model transform for {}", stack.getItem());
            return;
        }
        var matrices = event.getPoseStack();
        matrices.pushPose();
        try {
            if (clip == null) {
                // Vanilla hand height includes attack recovery even after the swing ends.
                matrices.translate(0, -0.6f * event.getEquipProgress(), 0);
                if (event.getSwingProgress() > 0) {
                    var attack = new Matrix4f();
                    swing(attack, side, event.getSwingProgress());
                    matrices.mulPose(attack);
                }
            }
            matrices.mulPose(change);
            minecraft.getItemRenderer().renderStatic(player, stack, ItemDisplayContext.NONE, side < 0, matrices,
                event.getMultiBufferSource(), player.level(), event.getPackedLight(),
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, player.getId());
        } finally {
            matrices.popPose();
        }
        event.setCanceled(true);
    }
}
