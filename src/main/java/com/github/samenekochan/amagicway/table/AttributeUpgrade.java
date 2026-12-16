package com.github.samenekochan.amagicway.table;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModAttributes;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import com.github.samenekochan.amagicway.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

// #anchor Reinforcement : Per-stack allocations applied as equipment modifiers
@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
public record AttributeUpgrade(String name, int step, int limit) {
    public static final int COST = 3;
    public static final List<AttributeUpgrade> ALL = List.of("soul_capacity", "fire_magic", "water_magic",
        "nature_magic", "ice_magic", "void_magic", "dark_magic", "light_magic", "wind_magic", "thunder_magic")
        .stream().map(name -> name.equals("soul_capacity") ? new AttributeUpgrade(name, 5, 50)
            : new AttributeUpgrade(name, 1, 5)).toList();

    public int allocated(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ALLOCATIONS, Map.<String, Integer>of()).getOrDefault(name, 0);
    }

    @SubscribeEvent
    public static void modifiers(ItemAttributeModifierEvent event) {
        var stack = event.getItemStack();
        if (!stack.has(ModDataComponents.ALLOCATIONS) || (AMagicWay.HAS_CURIOS && stack.is(ModItems.RINGS)))
            return;
        for (var upgrade : ALL) {
            int amount = upgrade.allocated(stack);
            if (amount <= 0)
                continue;
            if (stack.getItem() instanceof ArmorItem armor) {
                upgrade.add(event, EquipmentSlotGroup.bySlot(armor.getEquipmentSlot()), amount);
            } else {
                upgrade.add(event, EquipmentSlotGroup.MAINHAND, amount);
                upgrade.add(event, EquipmentSlotGroup.OFFHAND, amount);
            }
        }
    }

    public Holder<Attribute> attribute() {
        return name.equals("soul_capacity") ? ModAttributes.SOUL_CAPACITY
            : ModAttributes.MAGIC_ATTRIBUTES.get(name);
    }

    private void add(ItemAttributeModifierEvent event, EquipmentSlotGroup slot, int amount) {
        var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "upgrade/" + slot.getSerializedName() + "/" + name);
        event.addModifier(attribute(), new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE), slot);
    }

    public static int remaining(ItemStack stack) {
        int budget = stack.getOrDefault(ModDataComponents.ATTRIBUTE_POINTS, 0);
        for (var upgrade : ALL)
            budget -= upgrade.allocated(stack) / upgrade.step;
        return Math.max(0, budget);
    }

    public ItemStack preview(ItemStack stack) {
        int amount = allocated(stack) + step;
        if (stack.getCount() != 1 || stack.getMaxStackSize() > 1 || amount > limit || remaining(stack) == 0)
            return ItemStack.EMPTY;
        var result = stack.copy();
        var values = new HashMap<>(stack.getOrDefault(ModDataComponents.ALLOCATIONS, Map.<String, Integer>of()));
        values.put(name, amount);
        result.set(ModDataComponents.ALLOCATIONS.get(), Map.copyOf(values));
        return result;
    }

    static void transfer(ItemStack input, ItemStack output) {
        if (input.has(ModDataComponents.ALLOCATIONS))
            output.set(ModDataComponents.ALLOCATIONS.get(), input.get(ModDataComponents.ALLOCATIONS));
    }
}
