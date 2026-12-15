package com.github.samenekochan.amagicway.table;

import java.util.Arrays;
import java.util.List;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

// #anchor Reinforcement : Incoming upgrade paths on the destination item
@SuppressWarnings("null")
public record Reinforcement(int cost, List<ResourceLocation> from) {
    public static final Codec<Reinforcement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, 64).fieldOf("cost").forGetter(Reinforcement::cost),
        ResourceLocation.CODEC.listOf().fieldOf("from").forGetter(Reinforcement::from)
    ).apply(instance, Reinforcement::new));

    public Reinforcement {
        from = List.copyOf(from);
    }

    public static Reinforcement from(int cost, String... sources) {
        return new Reinforcement(cost, Arrays.stream(sources).map(ResourceLocation::parse).toList());
    }

    public static ItemStack upgrade(ItemStack input, ItemStack target) {
        var path = target.get(ModDataComponents.REINFORCEMENT);
        var stats = target.get(ModDataComponents.SPELL_BOOK);
        if (input.getCount() != 1 || path == null || stats == null
            || !path.from.contains(BuiltInRegistries.ITEM.getKey(input.getItem())))
            return ItemStack.EMPTY;
        var contents = input.getOrDefault(ModDataComponents.SPELL_BOOK_CONTENTS, SpellBookContents.EMPTY);
        if (contents.spells().size() > stats.maxSpells())
            return ItemStack.EMPTY;
        for (var id : contents.spells()) {
            if (id.equals(Binding.EMPTY))
                continue;
            var spell = SpellRegistry.INSTANCE.castable(id).orElse(null);
            if (spell == null || spell.grade() < stats.minGrade() || spell.grade() > stats.maxGrade())
                return ItemStack.EMPTY;
        }
        var output = target.copyWithCount(1);
        output.set(ModDataComponents.SPELL_BOOK_CONTENTS.get(), contents);
        if (input.has(ModDataComponents.LOCKED_SLOTS))
            output.set(ModDataComponents.LOCKED_SLOTS.get(), input.get(ModDataComponents.LOCKED_SLOTS));
        if (input.has(DataComponents.CUSTOM_NAME))
            output.set(DataComponents.CUSTOM_NAME, input.get(DataComponents.CUSTOM_NAME));
        if (input.has(DataComponents.LORE))
            output.set(DataComponents.LORE, input.get(DataComponents.LORE));
        AttributeUpgrade.transfer(input, output);
        return output;
    }
}
