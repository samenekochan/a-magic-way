package com.github.samenekochan.amagicway.table;

import java.util.ArrayList;
import java.util.List;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.item.SpellScrolls;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

// #anchor Binding : Slot expansion, insertion and removal
@SuppressWarnings("null")
public final class Binding {
    public static final ResourceLocation EMPTY = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "none");

    private Binding() {
    }

    public static SpellBookContents contents(ItemStack book) {
        return book.getOrDefault(ModDataComponents.SPELL_BOOK_CONTENTS, SpellBookContents.EMPTY);
    }

    public static boolean locked(ItemStack book, int slot) {
        return book.getOrDefault(ModDataComponents.LOCKED_SLOTS, List.of()).contains(slot);
    }

    public static ItemStack preview(ItemStack book, ItemStack ingredient) {
        var stats = book.get(ModDataComponents.SPELL_BOOK);
        if (book.getCount() != 1 || stats == null || ingredient.isEmpty())
            return ItemStack.EMPTY;
        var current = contents(book);
        var slots = new ArrayList<>(current.spells());
        if (slots.isEmpty())
            slots.add(EMPTY);
        if (slots.size() > stats.maxSpells())
            return ItemStack.EMPTY;
        if (ingredient.is(ModItems.SPELL_PAPER.get())) {
            if (slots.size() == stats.maxSpells())
                return ItemStack.EMPTY;
            slots.add(EMPTY);
        } else {
            var spell = SpellScrolls.resolve(ingredient).orElse(null);
            if (spell == null || spell.grade() < stats.minGrade() || spell.grade() > stats.maxGrade())
                return ItemStack.EMPTY;
            int slot = 0;
            while (slot < slots.size() && !slots.get(slot).equals(EMPTY))
                slot++;
            if (slot == slots.size())
                return ItemStack.EMPTY;
            slots.set(slot, spell.id());
        }
        var output = book.copy();
        output.set(ModDataComponents.SPELL_BOOK_CONTENTS.get(), new SpellBookContents(slots, current.selectedSlot()));
        compact(output, -1, -1);
        return output;
    }

    public static ItemStack remove(ItemStack book, int slot) {
        var stats = book.get(ModDataComponents.SPELL_BOOK);
        var current = contents(book);
        if (stats == null || book.getCount() != 1 || slot < 0 || slot >= current.spells().size()
            || current.spells().size() > stats.maxSpells() || locked(book, slot) || current.spells().get(slot).equals(EMPTY))
            return ItemStack.EMPTY;
        var scroll = SpellScrolls.create(current.spells().get(slot));
        if (!scroll.isEmpty())
            compact(book, slot, -1);
        return scroll;
    }

    // #anchor Binding : Move a spell to its final index, shifting intervening spells
    public static boolean move(ItemStack book, int from, int to) {
        var stats = book.get(ModDataComponents.SPELL_BOOK);
        var spells = contents(book).spells();
        if (stats == null || book.getCount() != 1 || spells.size() > stats.maxSpells()
            || from < 0 || to < 0 || from >= spells.size() || to >= spells.size()
            || from == to || spells.get(from).equals(EMPTY))
            return false;
        compact(book, from, to);
        return true;
    }

    // Keep original indices until the last step. Duplicate spell IDs can have different locks.
    private static void compact(ItemStack book, int from, int to) {
        var current = contents(book);
        var order = new ArrayList<Integer>();
        for (int i = 0; i < current.spells().size(); i++)
            if (!current.spells().get(i).equals(EMPTY) && i != from)
                order.add(i);
        if (to >= 0)
            order.add(Math.min(to, order.size()), from);

        var spells = new ArrayList<ResourceLocation>();
        var locks = new ArrayList<Integer>();
        for (int old : order) {
            if (locked(book, old))
                locks.add(spells.size());
            spells.add(current.spells().get(old));
        }
        int selected = order.indexOf(current.selectedSlot());
        if (selected < 0)
            selected = Math.max(0, Math.min(current.selectedSlot(), spells.size() - 1));
        while (spells.size() < current.spells().size())
            spells.add(EMPTY);
        book.set(ModDataComponents.SPELL_BOOK_CONTENTS.get(), new SpellBookContents(spells, selected));
        if (book.has(ModDataComponents.LOCKED_SLOTS))
            book.set(ModDataComponents.LOCKED_SLOTS.get(), List.copyOf(locks));
    }
}
