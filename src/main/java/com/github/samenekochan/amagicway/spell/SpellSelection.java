package com.github.samenekochan.amagicway.spell;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// #anchor Spell Selection : Held Equipment Snapshot
@SuppressWarnings("null")
final class SpellSelection {
    private static final Map<UUID, SpellSelection> CYCLES = new HashMap<>();
    private final InteractionHand hand;
    private final ItemStack weapon, weaponCopy, book, bookCopy;
    final SpellBookContents contents;
    final int size;

    SpellSelection(Player player, InteractionHand hand) {
        this.hand = hand;
        weapon = player.getItemInHand(hand);
        weaponCopy = weapon.copy();
        book = CastingService.book(player);
        bookCopy = book.copy();
        contents = book.getOrDefault(ModDataComponents.SPELL_BOOK_CONTENTS, SpellBookContents.EMPTY);
        var stats = book.get(ModDataComponents.SPELL_BOOK);
        size = stats == null ? 0 : Math.min(256, Math.min(stats.maxSpells(), contents.spells().size()));
    }

    boolean valid(Player player, boolean fast) {
        var stats = weapon.get(ModDataComponents.CASTING_WEAPON);
        return player.isAlive() && !player.isSpectator() && size > 1 && stats != null && stats.fastSwap() == fast
            && player.getItemInHand(hand) == weapon && CastingService.book(player) == book
            && ItemStack.matches(weapon, weaponCopy) && ItemStack.matches(book, bookCopy);
    }

    boolean select(ServerPlayer player, int slot) {
        if (slot < 0 || slot >= size)
            return false;
        book.set(ModDataComponents.SPELL_BOOK_CONTENTS, new SpellBookContents(contents.spells(), slot));
        player.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 1.1F);
        return true;
    }

    // #anchor Spell Selection : Cycle On Release
    static void begin(ServerPlayer player, SpellSelection selection) {
        CYCLES.put(player.getUUID(), selection);
    }

    static void clear() {
        CYCLES.clear();
    }

    static void cancel(ServerPlayer player) {
        CYCLES.remove(player.getUUID());
    }

    static void tick(ServerPlayer player) {
        var cycle = CYCLES.get(player.getUUID());
        if (cycle != null && !cycle.held(player))
            cancel(player);
    }

    private boolean held(ServerPlayer player) {
        return SelectionInput.down(player) && player.isUsingItem() && player.getUsedItemHand() == hand
            && player.getUseItem() == weapon && valid(player, false);
    }

    static boolean release(ServerPlayer player, ItemStack stack) {
        var cycle = CYCLES.remove(player.getUUID());
        if (cycle == null)
            return false;
        if (cycle.weapon == stack && cycle.held(player))
            cycle.select(player, (cycle.contents.selectedSlot() + 1) % cycle.size);
        return true;
    }
}
