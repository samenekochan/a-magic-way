package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.MageArmorItem;
import com.github.samenekochan.amagicway.registry.ModArmor;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
public final class MageArmorModels implements IClientItemExtensions {
    private final HumanoidModel<LivingEntity> model;

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        ModArmor.PIECES.forEach(item -> event.registerItem(new MageArmorModels(item.getId().getPath()), item.get()));
    }

    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item event) {
        // Battlemage icons keep opaque trim underneath the original Bedrock dye mask.
        ModArmor.PIECES.forEach(item -> {
            int clothLayer = item.get().clothLayer();
            event.register((stack, tint) -> tint == clothLayer ? color(stack) : -1, item.get());
        });
    }

    private static int color(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, MageArmorItem.DEFAULT_COLOR) | 0xff000000;
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, LivingEntity entity, ArmorMaterial.Layer layer, int index,
        int fallback) {
        return layer.dyeable() ? color(stack) : -1;
    }

    // #anchor Armor : The source uses alpha 2 for undyed details, which Java cuts out.
    @SubscribeEvent
    public static void textures(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> {
            var source = ResourceLocation.fromNamespaceAndPath("amagicway", "textures/models/magic_armor/battlemage_set.png");
            try (var stream = resources.open(source); var image = NativeImage.read(stream)) {
                var trim = new NativeImage(image.getWidth(), image.getHeight(), true);
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 0; x < image.getWidth(); x++) {
                        int pixel = image.getPixelRGBA(x, y);
                        if ((pixel >>> 24) == 2)
                            trim.setPixelRGBA(x, y, pixel | 0xff000000);
                    }
                }
                Minecraft.getInstance().getTextureManager().register(MageArmorItem.BATTLE_TRIM, new DynamicTexture(trim));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
        HumanoidModel<?> original) {
        return model;
    }

    // #anchor Armor : Source cubes relative to the vanilla skeleton
    private MageArmorModels(String name) {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        for (String part : new String[] { "head", "hat", "body", "left_arm", "right_arm", "left_leg", "right_leg" })
            root.addOrReplaceChild(part, CubeListBuilder.create(), PartPose.ZERO);
        switch (name) {
            case "battlemage_boots" -> {
                cube(root, "left_leg", 16, 55, -2F, 0F, -2F, 4F, 12F, 4F, 0.75F, false);
                cube(root, "right_leg", 56, 24, -2F, 0F, -2F, 4F, 12F, 4F, 0.75F, false);
            }
            case "battlemage_hat" -> {
                cube(root, "head", 0, 17, -4F, -5F, -4F, 8F, 5F, 8F, 0.65F, false, 0F, -7F, 0F, 5F);
                cube(root, "head", 52, 49, -2F, -4F, -2F, 4F, 5F, 4F, 0.6F, false, 0F, -13F, 1F, 20F);
                cube(root, "head", 32, 17, -1F, -3F, -1F, 2F, 3F, 2F, 0.5F, false, 0F, -17F, 3F, 37.5F);
                cube(root, "head", 0, 0, -8F, -7F, -8F, 16F, 1F, 16F, 0F, false);
            }
            case "battlemage_leggings" -> {
                cube(root, "left_leg", 24, 30, -2F, 0F, -2F, 4F, 12F, 4F, 0.5F, false);
                cube(root, "right_leg", 40, 17, -2F, 0F, -2F, 4F, 12F, 4F, 0.5F, false);
            }
            case "battlemage_robe" -> {
                cube(root, "body", 64, 0, -5F, 0F, -2F, 10F, 20F, 4F, 0.57F, false);
                cube(root, "body", 0, 30, -4F, 0F, -2F, 8F, 12F, 4F, 0.55F, false);
                cube(root, "left_arm", 16, 46, -2F, -3F, -2F, 5F, 5F, 4F, 0.75F, false);
                cube(root, "left_arm", 40, 33, -1F, -2F, -2F, 4F, 12F, 4F, 0.5F, false);
                cube(root, "right_arm", 34, 49, -3F, -3F, -2F, 5F, 5F, 4F, 0.75F, false);
                cube(root, "right_arm", 0, 46, -3F, -2F, -2F, 4F, 12F, 4F, 0.5F, false);
            }
            case "mage_boots" -> {
                cube(root, "left_leg", 0, 0, -2F, 0F, -2F, 4F, 12F, 4F, 0.75F, false);
                cube(root, "right_leg", 0, 0, -2F, 0F, -2F, 4F, 12F, 4F, 0.75F, true);
            }
            case "mage_hat" -> {
                cube(root, "head", 0, 19, -4F, -20F, -4F, 8F, 11F, 8F, 0.5F, false);
                cube(root, "head", 24, 19, -4F, -20F, 5F, 8F, 2F, 2F, 0.5F, false);
                cube(root, "head", 0, 0, -8F, -8F, -9F, 16F, 1F, 18F, 0.5F, false);
            }
            case "mage_leggings" -> {
                cube(root, "left_leg", 40, 39, -2F, 0F, -2F, 4F, 12F, 4F, 0.5F, false);
                cube(root, "right_leg", 40, 39, -2F, 0F, -2F, 4F, 12F, 4F, 0.5F, true);
                cube(root, "body", 40, 23, -4F, 8F, -2F, 8F, 12F, 4F, 0.501F, false);
            }
            case "mage_robe" -> {
                cube(root, "body", 0, 38, -4F, 0F, -2F, 8F, 16F, 4F, 0.75F, false);
                cube(root, "body", 50, 0, -4F, 0F, -2F, 8F, 8F, 4F, 1F, false);
                cube(root, "left_arm", 24, 38, -1F, -2F, -2F, 4F, 12F, 4F, 0.5F, false);
                cube(root, "right_arm", 24, 38, -3F, -2F, -2F, 4F, 12F, 4F, 0.5F, true);
            }
            default -> throw new IllegalArgumentException(name);
        }
        int height = name.startsWith("battlemage") ? 128 : 64;
        model = new HumanoidModel<>(LayerDefinition.create(mesh, 128, height).bakeRoot());
    }

    private static void cube(PartDefinition root, String part, int u, int v, float x, float y, float z,
        float w, float h, float d, float inflate, boolean mirror, float... pivot) {
        var pose = pivot.length == 0 ? PartPose.ZERO : PartPose.offsetAndRotation(pivot[0], pivot[1], pivot[2],
            (float) Math.toRadians(pivot[3]), 0, 0);
        root.getChild(part).addOrReplaceChild("cube_" + u + "_" + v,
            CubeListBuilder.create().texOffs(u, v).mirror(mirror).addBox(x, y, z, w, h, d, new CubeDeformation(inflate)),
            pose);
    }
}
