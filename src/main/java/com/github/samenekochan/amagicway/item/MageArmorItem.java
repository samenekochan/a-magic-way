package com.github.samenekochan.amagicway.item;

import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.AMagicWay;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AnvilMenu;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

@SuppressWarnings("null")
@EventBusSubscriber(modid = AMagicWay.MODID)
public final class MageArmorItem extends ArmorItem {
    public static final int DEFAULT_COLOR = 0xa0432b;
    private final ResourceLocation texture;
    public final int repairAmount;
    private final int clothLayer;

    public int clothLayer() {
        return clothLayer;
    }

    public MageArmorItem(Holder<ArmorMaterial> material, Type type, int durability, int repairAmount, boolean battle) {
        super(material, type, new Properties().durability(durability)
            .component(ModDataComponents.ATTRIBUTE_POINTS.get(), battle ? 20 : 10));
        this.repairAmount = repairAmount;
        this.clothLayer = battle ? 1 : 0;
        texture = ResourceLocation.fromNamespaceAndPath("amagicway",
            "textures/models/magic_armor/" + (battle ? "battlemage" : "mage") + "_set.png");
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
        ArmorMaterial.Layer layer, boolean innerModel) {
        return layer.dyeable() ? texture : BATTLE_TRIM;
    }

    public static final ResourceLocation BATTLE_TRIM = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
        "dynamic/battlemage_trim");

    // #anchor Armor : Per-material repair amounts from the original equipment
    @SubscribeEvent
    public static void repair(AnvilUpdateEvent event) {
        var input = event.getLeft();
        var material = event.getRight();
        if (!(input.getItem() instanceof MageArmorItem armor) || !input.isDamaged()
            || !armor.isValidRepairItem(input, material) || !event.getOutput().isEmpty())
            return;
        int units = Math.min(material.getCount(), Math.ceilDiv(input.getDamageValue(), armor.repairAmount));
        var output = input.copy();
        output.setDamageValue(Math.max(0, input.getDamageValue() - units * armor.repairAmount));
        String name = event.getName();
        int extra = 0;
        if (name != null && !name.equals(input.getHoverName().getString())) {
            if (name.isBlank())
                output.remove(DataComponents.CUSTOM_NAME);
            else
                output.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            extra = 1;
        }
        long cost = event.getCost() + units + extra;
        if (cost >= 40 && !event.getPlayer().getAbilities().instabuild) {
            event.setCanceled(true);
            return;
        }
        output.set(DataComponents.REPAIR_COST,
            AnvilMenu.calculateIncreasedRepairCost(input.getOrDefault(DataComponents.REPAIR_COST, 0)));
        event.setCost(cost);
        event.setMaterialCost(units);
        event.setOutput(output);
    }
}
