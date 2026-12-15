package com.github.samenekochan.amagicway.client.hud;

import com.github.samenekochan.amagicway.spell.SelectionInput;
import java.util.List;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import com.github.samenekochan.amagicway.soul.SoulService;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// #anchor HUD : Read-Only Display Model
public record MagicHudModel(double soul, double capacity, boolean hasBook, boolean selecting,
    List<ResourceLocation> spells, int selectedSlot, CastingHudState casting) {

    @SuppressWarnings("null") // Registered suppliers are initialized before a player is rendered.
    public static MagicHudModel read(Player player) {
        ItemStack book = player.getOffhandItem();
        if (!book.has(ModDataComponents.SPELL_BOOK))
            book = player.getMainHandItem();
        var stats = book.get(ModDataComponents.SPELL_BOOK);
        SpellBookContents contents = book.getOrDefault(ModDataComponents.SPELL_BOOK_CONTENTS, SpellBookContents.EMPTY);
        List<ResourceLocation> spells = stats == null ? List.of()
            : contents.spells().subList(0, Math.min(contents.spells().size(), stats.maxSpells()));
        int selected = spells.isEmpty() ? 0 : Math.clamp(contents.selectedSlot(), 0, spells.size() - 1);
        CastingHudState state = player.getExistingDataOrNull(ModAttachments.CASTING_HUD.get());
        return new MagicHudModel(SoulService.current(player), SoulService.capacity(player), stats != null,
            SelectionInput.down(player), List.copyOf(spells), selected, state == null ? CastingHudState.IDLE : state);
    }

    public ResourceLocation selected() {
        return spells.isEmpty() ? SpellDisplays.NONE : spells.get(selectedSlot);
    }

    public ResourceLocation neighbor(int direction) {
        return spells.size() < 2 ? SpellDisplays.NONE
            : spells.get(Math.floorMod(selectedSlot + direction, spells.size()));
    }

    public boolean insufficientSoul() {
        return soul < casting.soulCost();
    }
}
