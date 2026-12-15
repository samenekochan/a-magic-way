package com.github.samenekochan.amagicway.registry;

import java.util.List;
import java.util.Map;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.MageArmorItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("null")
public final class ModArmor {
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL,
        AMagicWay.MODID);

    // #anchor Armor : Materials and repair ingredients
    private static final DeferredHolder<ArmorMaterial, ArmorMaterial> MAGE = material("mage", 2, 3, false);
    private static final DeferredHolder<ArmorMaterial, ArmorMaterial> BATTLE = material("battlemage", 4, 5, true);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String name, int ends, int middle, boolean battle) {
        var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, name);
        var cloth = new ArmorMaterial.Layer(id, "", true);
        var layers = battle ? List.of(cloth, new ArmorMaterial.Layer(id, "_trim", false)) : List.of(cloth);
        return MATERIALS.register(name, () -> new ArmorMaterial(Map.of(Type.HELMET, ends, Type.CHESTPLATE, middle,
            Type.LEGGINGS, middle, Type.BOOTS, ends), 5, SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(battle ? Items.NETHERITE_INGOT : ModItems.MAGIC_ESSENCES.getFirst().get()),
            layers, 0, 0));
    }

    // #anchor Armor : Original durability and repair amounts
    public static final List<DeferredItem<MageArmorItem>> PIECES = List.of(
        piece("mage_hat", Type.HELMET, 175, 30, false),
        piece("mage_robe", Type.CHESTPLATE, 312, 52, false),
        piece("mage_leggings", Type.LEGGINGS, 215, 36, false),
        piece("mage_boots", Type.BOOTS, 215, 36, false),
        piece("battlemage_hat", Type.HELMET, 255, 64, true),
        piece("battlemage_robe", Type.CHESTPLATE, 512, 128, true),
        piece("battlemage_leggings", Type.LEGGINGS, 395, 99, true),
        piece("battlemage_boots", Type.BOOTS, 425, 107, true));

    private static DeferredItem<MageArmorItem> piece(String name, Type type, int durability, int repair, boolean battle) {
        return ModItems.ITEMS_REGISTRY.register(name, () ->
            new MageArmorItem(battle ? BATTLE : MAGE, type, durability, repair, battle));
    }

    public static void addArmor(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT)
            PIECES.forEach(piece -> event.accept(piece.get()));
    }

    private ModArmor() {
    }
}
