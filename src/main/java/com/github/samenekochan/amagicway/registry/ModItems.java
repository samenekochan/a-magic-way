package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponStats;
import com.github.samenekochan.amagicway.item.CastingWeaponBehavior;
import com.github.samenekochan.amagicway.item.SpellBookItem;
import com.github.samenekochan.amagicway.table.Reinforcement;
import com.github.samenekochan.amagicway.item.SpellBookStats;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.item.SpellScrollItem;
import com.github.samenekochan.amagicway.item.SpellScrolls;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final TagKey<Item> RINGS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "rings"));

    // #anchor ItemRegistry
    public static final DeferredRegister.Items ITEMS_REGISTRY = DeferredRegister.createItems(AMagicWay.MODID);

    public static final DeferredItem<Item> TRAPPED_SOUL = ITEMS_REGISTRY.register("trapped_soul_fragment_item",
        () -> new com.github.samenekochan.amagicway.item.SoulBottleItem());
    public static final DeferredItem<Item> CHARGED_EGG = ITEMS_REGISTRY.register("charged_skeleton_spawn_egg",
        () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(ModEntities.CHARGED_SKELETON,
            0xbcbcbc, 0x75e8ff, new Item.Properties()));

    // #region Materials

    // #anchor Items : Magic Essences
    public static final List<DeferredItem<Item>> MAGIC_ESSENCES = registerItems(
        List.of("magic_essence", "fire_magic_essence", "water_magic_essence", "nature_magic_essence",
            "ice_magic_essence", "thunder_magic_essence", "wind_magic_essence", "light_magic_essence",
            "dark_magic_essence", "void_magic_essence"),
        16);

    // #anchor Items : Bones
    public static final List<DeferredItem<Item>> BONES = registerItems(List.of("electro_charged_bone", "frosted_bone"),
        64);

    // #anchor Item : Infused Electro Bottle
    @SuppressWarnings("null")
    public static final DeferredItem<Item> INFUSED_ELECTRO_BOTTLE = ITEMS_REGISTRY
        .registerSimpleItem("infused_electro_bottle", new Item.Properties().stacksTo(1));

    // #endregion

    // #region Spell Scrolls

    // #anchor Items : Spell Paper And Scrolls
    @SuppressWarnings("null")
    public static final DeferredItem<Item> SPELL_PAPER = ITEMS_REGISTRY.registerSimpleItem("spell_paper",
        new Item.Properties().stacksTo(1));
    public static final DeferredItem<SpellScrollItem> SPELL_SCROLL = ITEMS_REGISTRY.register("spell_scroll",
        () -> new SpellScrollItem(new Item.Properties().stacksTo(1)));
    public static final Map<ResourceLocation, DeferredItem<SpellScrollItem>> SCROLLS = registerScrolls();

    // #endregion

    // #region Wands and Staves

    // #anchor Items : Casting Weapons
    public static final DeferredItem<Item> WAND = registerCastingWeapon("wand", 16, 1.5, 2.0, true, 5, 20, 0.45);
    public static final DeferredItem<Item> STAFF = registerCastingWeapon("staff", 96, 2.7, 1.0, false, 5, 74, 0.25);
    public static final DeferredItem<Item> AMETHYST_STAFF = registerCastingWeapon("amethyst_staff", 128, 1.7, 0.6,
        false, 20, 40, 0.5);
    public static final DeferredItem<Item> AMETHYST_WAND = registerCastingWeapon("amethyst_wand", 64, 0.8, 1.2, true,
        20, 14, 0.95);
    public static final DeferredItem<Item> ANGELIC_WAND = registerCastingWeapon("angelic_wand", 32, 0.9, 1.5, true, 10,
        16, 0.65);
    public static final DeferredItem<Item> HOLY_STAFF = registerCastingWeapon("holy_staff", 64, 1.9, 0.9, false, 15, 56,
        0.35);
    public static final DeferredItem<Item> LAPIS_LAZULI_WAND = registerCastingWeapon("lapis_lazuli_wand", 32, 1.1, 1.7,
        true, 10, 16, 0.75);
    public static final DeferredItem<Item> REDSTONE_STAFF = registerCastingWeapon("redstone_staff", 64, 2.5, 0.8, false,
        15, 60, 0.35);
    public static final DeferredItem<Item> SATANIC_STAFF = registerCastingWeapon("satanic_staff", 154, 0.9, 0.7, false,
        25, 24, 0.75);

    public static final List<DeferredItem<Item>> CASTING_WEAPONS = List.of(WAND, STAFF, AMETHYST_STAFF, AMETHYST_WAND,
        ANGELIC_WAND, HOLY_STAFF, LAPIS_LAZULI_WAND, REDSTONE_STAFF, SATANIC_STAFF);

    // #endregion

    // #region Spell Books

    // #anchor Items : Spell Books
    public static final List<DeferredItem<Item>> SPELL_BOOKS = registerSpellBooks(List.of(
        new BookDefinition("alchemist_journal_part_1", Reinforcement.from(10, "amw:basic_spell_book"),
            new SpellBookStats(3, List.of("creation", "restoration", "conjuration", "destruction", "transmutation"),
                List.of("destruction", "restoration"), List.of("create"), 0, 2),
            20, Map.of()),
        new BookDefinition("alchemist_journal_part_2", Reinforcement.from(20, "amw:alchemist_journal_part_1"),
            new SpellBookStats(6, List.of("creation", "restoration", "conjuration", "destruction", "transmutation"),
                List.of(), List.of("create"), 0, 3),
            30, Map.of("soul_capacity", 15.0)),
        new BookDefinition("basic_spell_book", Reinforcement.from(3, "minecraft:writable_book"),
            new SpellBookStats(1,
                List.of("creation", "restoration", "conjuration", "destruction", "transmutation", "manipulation"),
                List.of(), List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 0),
            10, Map.of()),
        new BookDefinition("book_of_dharma", Reinforcement.from(19, "amw:magic_research_book"),
            new SpellBookStats(6, List.of("creation", "restoration", "conjuration"),
                List.of("destruction", "dark", "transmutation"),
                List.of("action", "create", "enchance", "summon", "combat"), 0, 3),
            20, Map.of("light_magic", 1.0)),
        new BookDefinition("book_of_witchcraft", Reinforcement.from(7, "amw:basic_spell_book"),
            new SpellBookStats(3, List.of("creation", "restoration", "conjuration", "destruction", "transmutation"),
                List.of(), List.of("curse"), 0, 2),
            30, Map.of("dark_magic", 1.0)),
        new BookDefinition("grimore", Reinforcement.from(19, "amw:magic_research_book"),
            new SpellBookStats(5,
                List.of("creation", "restoration", "conjuration", "destruction", "transmutation", "manipulation",
                    "nature", "fire", "void", "dark", "light", "ice", "thunder", "water"),
                List.of(), List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 3),
            20, Map.of()),
        new BookDefinition("holy_book", Reinforcement.from(25, "amw:book_of_dharma", "amw:grimore"),
            new SpellBookStats(9, List.of("restoration", "light"), List.of("destruction", "dark", "void"),
                List.of("enchance", "create", "summon"), 0, 4),
            20, Map.of("soul_capacity", 15.0, "light_magic", 2.0)),
        new BookDefinition("magic_research_book", Reinforcement.from(9, "amw:basic_spell_book"),
            new SpellBookStats(3, List.of("creation", "restoration", "conjuration", "destruction", "transmutation"),
                List.of(), List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 1),
            10, Map.of()),
        new BookDefinition("manuscript", Reinforcement.from(50, "amw:sacred_book"),
            new SpellBookStats(9,
                List.of("creation", "restoration", "conjuration", "destruction", "manipulation", "transmutation"),
                List.of(), List.of("action", "curse", "create", "enchance", "summon", "combat"), 3, 4),
            40, Map.of("soul_capacity", 55.0)),
        new BookDefinition("naturalist_guidance", Reinforcement.from(18, "amw:summoner_tale", "amw:wizard_knowledge_volume_1", "amw:alchemist_journal_part_1"),
            new SpellBookStats(5, List.of("nature"), List.of(),
                List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 2),
            30, Map.of("soul_capacity", 5.0, "nature_magic", 1.0)),
        new BookDefinition("pyromancer_spell_book", Reinforcement.from(27, "amw:alchemist_journal_part_2", "amw:naturalist_guidance", "amw:wizard_knowledge_volume_2", "amw:grimore"),
            new SpellBookStats(7, List.of("fire"), List.of(),
                List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 3),
            40, Map.of("soul_capacity", 25.0, "fire_magic", 2.0)),
        new BookDefinition("sacred_book", Reinforcement.from(22, "amw:alchemist_journal_part_2", "amw:grimore"),
            new SpellBookStats(8, List.of("dark", "light"), List.of("restoration"),
                List.of("action", "curse", "create", "enchance", "summon"), 1, 3),
            30, Map.of("soul_capacity", 5.0, "dark_magic", 1.0, "light_magic", 1.0)),
        new BookDefinition("sorcerer_spell_book", Reinforcement.from(29, "amw:wicked_book", "amw:wizard_knowledge_volume_2", "amw:grimore"),
            new SpellBookStats(8, List.of("creation", "restoration", "conjuration", "destruction", "transmutation"),
                List.of(), List.of("enchance", "action", "create"), 1, 3),
            40, Map.of("soul_capacity", 35.0)),
        new BookDefinition("summoner_tale", Reinforcement.from(5, "amw:basic_spell_book"),
            new SpellBookStats(3, List.of("creation", "conjuration"), List.of("destruction", "restoration"),
                List.of("summon"), 0, 2),
            20, Map.of()),
        new BookDefinition("theory_of_darkness", Reinforcement.from(22, "amw:wicked_book", "amw:naturalist_guidance"),
            new SpellBookStats(7, List.of("dark", "void"), List.of("nature", "fire", "light", "ice"),
                List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 3),
            40, Map.of("soul_capacity", 5.0, "dark_magic", 1.0, "void_magic", 1.0)),
        new BookDefinition("wicked_book", Reinforcement.from(17, "amw:book_of_witchcraft", "amw:summoner_tale", "amw:wizard_knowledge_volume_1"),
            new SpellBookStats(5,
                List.of("creation", "restoration", "conjuration", "destruction", "transmutation", "manipulation"),
                List.of(), List.of("action", "curse", "enchance"), 0, 3),
            30, Map.of("dark_magic", 1.0)),
        new BookDefinition("wizard_knowledge_volume_1", Reinforcement.from(12, "amw:basic_spell_book"),
            new SpellBookStats(3, List.of("creation", "conjuration", "destruction", "transmutation", "restoration"),
                List.of(), List.of("action"), 0, 2),
            20, Map.of()),
        new BookDefinition("wizard_knowledge_volume_2", Reinforcement.from(20, "amw:wizard_knowledge_volume_1"),
            new SpellBookStats(6, List.of("creation", "conjuration", "destruction", "restoration", "transmutation"),
                List.of(), List.of("action"), 0, 3),
            30, Map.of("soul_capacity", 15.0)),
        new BookDefinition("zeus_archive_book", Reinforcement.from(28, "amw:alchemist_journal_part_2", "amw:wizard_knowledge_volume_2"),
            new SpellBookStats(9, List.of("thunder"), List.of(),
                List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 4),
            40, Map.of("soul_capacity", 10.0, "thunder_magic", 2.0))));

    // #anchor Items : Spellswords
    public static final DeferredItem<Item> SPELLSWORD = registerSpellsword("spellsword", Tiers.IRON, 6, 128,
        new CastingWeaponStats(1.3, 1.0, false),
        new SpellBookStats(3,
            List.of("creation", "restoration", "conjuration", "destruction", "transmutation", "manipulation", "nature",
                "fire", "void", "dark", "light", "ice", "thunder"),
            List.of(), List.of("action", "curse", "create", "enchance", "summon", "combat"), 0, 3),
        15);
    public static final DeferredItem<Item> TRAINING_SPELLSWORD = registerSpellsword("training_spellsword", Tiers.WOOD,
        4, 32, new CastingWeaponStats(2.4, 1.8, false),
        new SpellBookStats(1,
            List.of("creation", "restoration", "conjuration", "destruction", "transmutation", "manipulation"),
            List.of(), List.of("action", "create", "combat"), 0, 1),
        5);

    // #endregion

    // #region Rings

    // #anchor Items : Rings
    public static final DeferredItem<Item> WIZARD_RING = registerRing("wizard_ring", 15);
    public static final DeferredItem<Item> SOUL_CATCHER_RING = registerRing("soul_catcher_ring", 5);

    // #endregion

    // #region Creative Tabs

    // #anchor ItemMap : Creative Tabs
    private static final Map<ResourceKey<CreativeModeTab>, List<DeferredItem<Item>>> TAB_ITEMS = Map.of(
        CreativeModeTabs.INGREDIENTS,
        Stream.concat(Stream.concat(MAGIC_ESSENCES.stream(), BONES.stream()),
            Stream.of(INFUSED_ELECTRO_BOTTLE, SPELL_PAPER, TRAPPED_SOUL)).toList(),
        CreativeModeTabs.SPAWN_EGGS, List.of(CHARGED_EGG),
        CreativeModeTabs.COMBAT,
        Stream.of(CASTING_WEAPONS.stream(), SPELL_BOOKS.stream(),
            Stream.of(SPELLSWORD, TRAINING_SPELLSWORD, WIZARD_RING, SOUL_CATCHER_RING))
            .flatMap(items -> items).toList());

    // #endregion

    // #region Registration Helpers

    @SuppressWarnings("null")
    private static DeferredItem<Item> registerRing(String id, int points) {
        return ITEMS_REGISTRY.register(id, () -> new Item(new Item.Properties().stacksTo(1)
            .component(ModDataComponents.ATTRIBUTE_POINTS.get(), points)));
    }

    // #anchor ItemRegistration : Original Scroll IDs
    @SuppressWarnings("null")
    private static Map<ResourceLocation, DeferredItem<SpellScrollItem>> registerScrolls() {
        var scrolls = new java.util.LinkedHashMap<ResourceLocation, DeferredItem<SpellScrollItem>>();
        for (String path : ScrollCatalog.PATHS) {
            var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, path);
            scrolls.put(id, ITEMS_REGISTRY.register(path + "_scroll", () -> new SpellScrollItem(
                new Item.Properties().stacksTo(1).component(ModDataComponents.SPELL_SCROLL.get(), id))));
        }
        return Map.copyOf(scrolls);
    }

    // #anchor ItemRegistration : Magic Equipment
    @SuppressWarnings("null") // Registration suppliers run after component types have been registered.
    private static DeferredItem<Item> registerCastingWeapon(String id, int durability, double castEfficiency,
        double soulEfficiency, boolean fastSwap, int points, int cooldownTicks, double movementMultiplier) {
        return ITEMS_REGISTRY.register(id,
            () -> new Item(new Item.Properties().durability(durability)
                .component(ModDataComponents.CASTING_WEAPON.get(),
                    new CastingWeaponStats(castEfficiency, soulEfficiency, fastSwap))
                .component(ModDataComponents.CASTING_BEHAVIOR.get(),
                    new CastingWeaponBehavior(cooldownTicks, movementMultiplier))
                .component(ModDataComponents.ATTRIBUTE_POINTS.get(), points)) {
                @Override
                public int getEnchantmentValue(ItemStack stack) {
                    return 10;
                }
            });
    }

    private record BookDefinition(String id, Reinforcement upgrade, SpellBookStats stats, int points, Map<String, Double> attributes) {
    }

    @SuppressWarnings("null") // Definitions and their attribute names come from the original item data above.
    private static List<DeferredItem<Item>> registerSpellBooks(List<BookDefinition> definitions) {
        return definitions.stream().map(definition -> ITEMS_REGISTRY.<Item>register(definition.id(), () -> {
            ItemAttributeModifiers.Builder attributes = ItemAttributeModifiers.builder();
            definition.attributes().forEach((name, amount) -> {
                var attribute = name.equals("soul_capacity") ? ModAttributes.SOUL_CAPACITY
                    : ModAttributes.MAGIC_ATTRIBUTES.get(name);
                attributes.add(attribute,
                    new AttributeModifier(
                        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, definition.id() + "/" + name), amount,
                        AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.HAND);
            });
            return new SpellBookItem(new Item.Properties().stacksTo(1).attributes(attributes.build())
                .component(ModDataComponents.REINFORCEMENT.get(), definition.upgrade())
                .component(ModDataComponents.SPELL_BOOK.get(), definition.stats())
                .component(ModDataComponents.SPELL_BOOK_CONTENTS.get(), SpellBookContents.EMPTY)
                .component(ModDataComponents.ATTRIBUTE_POINTS.get(), definition.points()));
        })).toList();
    }

    @SuppressWarnings("null") // Non-null definitions; component lookups are deferred until item registration.
    private static DeferredItem<Item> registerSpellsword(String id, Tier tier, float damage, int durability,
        CastingWeaponStats casting, SpellBookStats book, int points) {
        return ITEMS_REGISTRY
            .register(id,
                () -> new SwordItem(tier, new Item.Properties().durability(durability)
                    .attributes(SwordItem.createAttributes(tier, damage - 1.0F - tier.getAttackDamageBonus(), -2.4F))
                    .component(ModDataComponents.CASTING_WEAPON.get(), casting)
                    .component(ModDataComponents.CASTING_BEHAVIOR.get(), new CastingWeaponBehavior(20, 0.2))
                    .component(ModDataComponents.SPELL_BOOK.get(), book)
                    .component(ModDataComponents.SPELL_BOOK_CONTENTS.get(), SpellBookContents.EMPTY)
                    .component(ModDataComponents.ATTRIBUTE_POINTS.get(), points)));
    }

    // #anchor ItemRegistration : Batch
    @SuppressWarnings("null")
    private static List<DeferredItem<Item>> registerItems(List<String> ids, int stackSize) {
        return ids.stream().map(id -> ITEMS_REGISTRY.registerSimpleItem(id, new Item.Properties().stacksTo(stackSize)))
            .toList();
    }

    // #endregion

    // #region Event Handlers

    // #anchor TabPush
    @SuppressWarnings("null")
    public static void TabPush(BuildCreativeModeTabContentsEvent event) {
        TAB_ITEMS.getOrDefault(event.getTabKey(), List.of()).forEach(item -> event.accept(item));
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var spell : SpellRegistry.INSTANCE.discoverable())
                event.accept(SpellScrolls.create(spell.id()));
        }
    }
    // #endregion
}
