package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponStats;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    // #anchor ItemRegistry
    public static final DeferredRegister.Items ITEMS_REGISTRY = DeferredRegister.createItems(AMagicWay.MODID);

    // #region Materials

    // #anchor Items : Magic Essences
    public static final List<DeferredItem<Item>> MAGIC_ESSENCES = registerItems(List.of(
        "magic_essence",
        "fire_magic_essence",
        "water_magic_essence",
        "nature_magic_essence",
        "ice_magic_essence",
        "thunder_magic_essence",
        "wind_magic_essence",
        "light_magic_essence",
        "dark_magic_essence",
        "void_magic_essence"), 16);

    // #anchor Items : Bones
    public static final List<DeferredItem<Item>> BONES = registerItems(List.of(
        "electro_charged_bone",
        "frosted_bone"), 64);

    // #anchor Item : Infused Electro Bottle
    @SuppressWarnings("null")
    public static final DeferredItem<Item> INFUSED_ELECTRO_BOTTLE = ITEMS_REGISTRY.registerSimpleItem(
        "infused_electro_bottle", new Item.Properties().stacksTo(1));

    // #endregion

    // #region Wands and Staves

    // #anchor Item : Wand
    @SuppressWarnings("null")
    public static final DeferredItem<Item> WAND = ITEMS_REGISTRY.register("wand", () -> new Item(new Item.Properties()
        .stacksTo(1)
        .component(
            ModDataComponents.CASTING_WEAPON.get(),
            new CastingWeaponStats(1.5, 2.0, true))));

    // #anchor Item : Staff
    @SuppressWarnings("null")
    public static final DeferredItem<Item> STAFF = ITEMS_REGISTRY.register("staff", () -> new Item(new Item.Properties()
        .stacksTo(1)
        .component(
            ModDataComponents.CASTING_WEAPON.get(),
            new CastingWeaponStats(2.7, 1.0, false))));

    // #endregion

    // #region Creative Tabs

    // #anchor ItemMap : Creative Tabs
    private static final Map<ResourceKey<CreativeModeTab>, List<DeferredItem<Item>>> TAB_ITEMS = Map.of(
        CreativeModeTabs.INGREDIENTS,
        Stream.concat(
            Stream.concat(MAGIC_ESSENCES.stream(), BONES.stream()),
            Stream.of(INFUSED_ELECTRO_BOTTLE)).toList(),
        CreativeModeTabs.COMBAT,
        Stream.concat(
            Stream.of(WAND), Stream.of(STAFF)).toList());

    // #endregion

    // #region Registration Helpers

    // #anchor ItemRegistration : Batch
    @SuppressWarnings("null")
    private static List<DeferredItem<Item>> registerItems(List<String> ids, int stackSize) {
        return ids.stream()
            .map(id -> ITEMS_REGISTRY.registerSimpleItem(id, new Item.Properties().stacksTo(stackSize)))
            .toList();
    }

    // #endregion

    // #region Event Handlers

    // #anchor TabPush
    @SuppressWarnings("null")
    public static void TabPush(BuildCreativeModeTabContentsEvent event) {
        TAB_ITEMS.getOrDefault(event.getTabKey(), List.of()).forEach(item -> event.accept(item));
    }
    // #endregion
}
