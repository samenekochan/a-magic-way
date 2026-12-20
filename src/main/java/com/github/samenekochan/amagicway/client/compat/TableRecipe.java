package com.github.samenekochan.amagicway.client.compat;

import java.util.ArrayList;
import java.util.List;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.SpellScrolls;
import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModItems;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import com.github.samenekochan.amagicway.table.AttributeUpgrade;
import com.github.samenekochan.amagicway.table.Binding;
import com.github.samenekochan.amagicway.table.Reinforcement;
import com.github.samenekochan.amagicway.table.ScrollRecipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

// #anchor Recipe viewers : Examples generated from the actual table rules
@SuppressWarnings("null")
record TableRecipe(ResourceLocation id, List<ItemStack> inputs, ItemStack output, Component note) {
    enum Station {
        LEARNING(ModBlocks.LEARNING.get()),
        REINFORCEMENT(ModBlocks.REINFORCEMENT.get()),
        BINDING(ModBlocks.BINDING.get());

        final Block block;
        final ResourceLocation id;

        Station(Block block) {
            this.block = block;
            id = BuiltInRegistries.BLOCK.getKey(block);
        }
    }

    static final int WIDTH = 144;
    static final int HEIGHT = 52;

    int x(int index) {
        return 1 + 18 * (index % 5);
    }

    int y(int index) {
        return (inputs.size() > 5 ? 1 : 10) + 18 * (index / 5);
    }

    boolean transformsItem() {
        return inputs.stream().anyMatch(stack -> stack.is(output.getItem()));
    }

    private static String path(ResourceLocation id) {
        return id.getNamespace() + "/" + id.getPath();
    }

    private static String path(ItemStack stack) {
        return path(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    static List<TableRecipe> recipes(Station station) {
        var result = new ArrayList<TableRecipe>();
        if (station == Station.LEARNING) {
            for (var spell : SpellRegistry.INSTANCE.discoverable()) {
                var recipe = ScrollRecipe.of(spell);
                var inputs = recipe.materials().stream().map(m -> new ItemStack(m.item(), m.count())).toList();
                result.add(new TableRecipe(id("learn/" + path(spell.id())), inputs, SpellScrolls.create(spell.id()),
                    Component.translatable("recipe.amw.bookshelves", recipe.requiredBookshelves())));
            }
            return result;
        }

        for (var item : BuiltInRegistries.ITEM) {
            if (station == Station.BINDING) {
                if (!item.components().has(ModDataComponents.SPELL_BOOK.get()))
                    continue;
                var book = item.getDefaultInstance();
                bind(result, book, ModItems.SPELL_PAPER.toStack(), "page");
                for (var spell : SpellRegistry.INSTANCE.discoverable())
                    bind(result, book, SpellScrolls.create(spell.id()), "bind/" + path(spell.id()));
                continue;
            }

            var upgrade = item.components().get(ModDataComponents.REINFORCEMENT.get());
            if (upgrade != null) {
                var target = item.getDefaultInstance();
                for (var source : upgrade.from().stream().distinct().toList()) {
                    var input = BuiltInRegistries.ITEM.get(source).getDefaultInstance();
                    var output = Reinforcement.upgrade(input, target);
                    if (!input.isEmpty() && !output.isEmpty())
                        result.add(new TableRecipe(id("upgrade/" + path(source) + "/" + path(target)),
                            List.of(input, new ItemStack(Items.LAPIS_LAZULI, upgrade.cost())), output, Component.empty()));
                }
            }
            if (item.components().has(ModDataComponents.ATTRIBUTE_POINTS.get())) {
                var input = item.getDefaultInstance();
                for (var stat : AttributeUpgrade.ALL) {
                    var output = stat.preview(input);
                    if (!output.isEmpty())
                        result.add(new TableRecipe(id("allocate/" + stat.name() + "/" + path(input)),
                            List.of(input, new ItemStack(Items.LAPIS_LAZULI, AttributeUpgrade.COST)), output,
                            Component.literal("+" + stat.step() + " ").append(Component.translatable(
                                stat.attribute().value().getDescriptionId()))));
                }
            }
        }
        return result;
    }

    private static void bind(List<TableRecipe> result, ItemStack book, ItemStack material, String action) {
        var output = Binding.preview(book, material);
        if (!output.isEmpty())
            result.add(new TableRecipe(id(action + "/" + path(book)), List.of(book, material), output,
                Component.translatable(material.is(ModItems.SPELL_PAPER.get()) ? "recipe.amw.page" : "recipe.amw.bind")));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "/" + path);
    }
}
