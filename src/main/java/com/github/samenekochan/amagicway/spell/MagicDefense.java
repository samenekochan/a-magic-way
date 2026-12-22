package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.MageArmorItem;
import com.github.samenekochan.amagicway.registry.ModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
public final class MagicDefense {
    public static final ResourceKey<DamageType> MAGIC_FREEZE = ResourceKey.create(Registries.DAMAGE_TYPE, id("magic_freeze"));
    private static final TagKey<DamageType> MAGIC = TagKey.create(Registries.DAMAGE_TYPE, id("is_magic"));
    private static final TagKey<DamageType> FREEZE = TagKey.create(Registries.DAMAGE_TYPE, id("is_magic_freeze"));

    private MagicDefense() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, path);
    }

    @SubscribeEvent
    public static void defend(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        var target = event.getEntity();
        boolean freeze = source.is(FREEZE);
        double factor = freeze ? 1 - target.getAttributeValue(ModAttributes.FREEZE_DAMAGE) * .01
            : 1 - MagicFreeze.amount(target, 0) * .5;
        if (source.is(MAGIC))
            factor *= 1 - target.getAttributeValue(ModAttributes.MAGIC_RESISTANCE) * .01;
        if (factor <= 0)
            event.setCanceled(true);
        else if (factor < 1)
            event.setAmount((float) (event.getAmount() * factor));
    }

    @SubscribeEvent
    public static void armor(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof ArmorItem armor))
            return;
        var slot = EquipmentSlotGroup.bySlot(armor.getEquipmentSlot());
        int points;
        if (armor instanceof MageArmorItem mage) {
            boolean battle = mage.clothLayer() == 1;
            points = switch (armor.getEquipmentSlot()) {
                case HEAD, FEET -> battle ? 8 : 10;
                case CHEST -> battle ? 16 : 20;
                case LEGS -> battle ? 12 : 15;
                default -> 0;
            };
            add(event, slot, ModAttributes.MAGIC_RESISTANCE, "magic", battle ? 3 : 5);
        } else if (armor.getMaterial().equals(ArmorMaterials.LEATHER)) {
            points = switch (armor.getEquipmentSlot()) {
                case HEAD, FEET -> 5;
                case CHEST -> 15;
                case LEGS -> 10;
                default -> 0;
            };
        } else {
            return;
        }
        if (points > 0)
            add(event, slot, ModAttributes.FREEZE_DAMAGE, "freeze", points);
    }

    private static void add(ItemAttributeModifierEvent event, EquipmentSlotGroup slot, Holder<Attribute> attribute,
            String name, int points) {
        var key = id("defense/" + name + "/" + slot.getSerializedName());
        event.addModifier(attribute, new AttributeModifier(key, points, AttributeModifier.Operation.ADD_VALUE), slot);
    }
}
