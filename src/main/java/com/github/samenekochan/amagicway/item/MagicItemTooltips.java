package com.github.samenekochan.amagicway.item;

import java.util.Locale;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class MagicItemTooltips {
    private MagicItemTooltips() {
    }

    // #anchor Tooltips : Component-Based Magic Items
    @SubscribeEvent
    @SuppressWarnings("null") // Registered component suppliers and the immutable EMPTY default are non-null.
    public static void tooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        var lines = event.getToolTip();
        CastingWeaponStats weapon = stack.get(ModDataComponents.CASTING_WEAPON);
        if (weapon != null) {
            lines.add(Component.translatable("tooltip.amw.cast_efficiency", format(weapon.castEfficiency()))
                .withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("tooltip.amw.soul_efficiency", format(weapon.soulEfficiency()))
                .withStyle(ChatFormatting.GRAY));
            lines.add(Component
                .translatable("tooltip.amw.fast_swap",
                    Component.translatable(weapon.fastSwap() ? "options.on" : "options.off"))
                .withStyle(ChatFormatting.GRAY));
        }
        SpellBookStats book = stack.get(ModDataComponents.SPELL_BOOK);
        if (book != null) {
            SpellBookContents contents = stack.getOrDefault(ModDataComponents.SPELL_BOOK_CONTENTS,
                SpellBookContents.EMPTY);
            lines.add(Component.translatable("tooltip.amw.spell_capacity", contents.spells().size(), book.maxSpells())
                .withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("tooltip.amw.spell_grade", book.minGrade(), book.maxGrade())
                .withStyle(ChatFormatting.GRAY));
        }
        Integer points = stack.get(ModDataComponents.ATTRIBUTE_POINTS);
        if (points != null) {
            lines.add(
                Component.translatable("tooltip.amw.attribute_points", points).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
