package com.github.samenekochan.amagicway.client.hud;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.SpellBookContents;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

// #anchor Tooltip : Spell Book Contents
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class SpellBookTooltip {
    private static final int MAX_VISIBLE_SPELLS = 18;

    private SpellBookTooltip() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    @SuppressWarnings("null") // Registered components and the empty book fallback are initialized.
    public static void append(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (!stack.has(ModDataComponents.SPELL_BOOK) || stack.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP)
            || stack.has(DataComponents.HIDE_TOOLTIP))
            return;

        var spells = stack.getOrDefault(ModDataComponents.SPELL_BOOK_CONTENTS, SpellBookContents.EMPTY).spells();
        var lines = event.getToolTip();
        lines.add(Component.empty());
        lines.add(Component.translatable("tooltip.amw.magic_spells").withStyle(ChatFormatting.BLUE));
        if (spells.isEmpty()) {
            lines.add(Component.literal(" ").append(Component.translatable("tooltip.amw.empty_spell"))
                .withStyle(ChatFormatting.GRAY));
            return;
        }
        int visible = Math.min(spells.size(), MAX_VISIBLE_SPELLS);
        for (int i = 0; i < visible; i++) {
            var name = SpellDisplays.INSTANCE.get(spells.get(i)).name();
            lines.add(Component.literal(" ").append(name).withStyle(ChatFormatting.GRAY));
        }
        if (spells.size() > visible) {
            lines.add(Component.translatable("tooltip.amw.more_spells", spells.size() - visible)
                .withStyle(ChatFormatting.GRAY));
        }
    }
}
