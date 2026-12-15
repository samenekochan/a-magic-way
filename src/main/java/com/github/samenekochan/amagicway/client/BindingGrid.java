package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.client.hud.SpellDisplays;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import com.github.samenekochan.amagicway.table.Binding;
import com.github.samenekochan.amagicway.table.WorkbenchMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

// #anchor Binding : Virtual icons never enter the carried stack
@SuppressWarnings("null")
final class BindingGrid {
    static final int SIZE = 9;
    private static final int X = 7;
    private static final int Y = 54;
    private static final int STEP = 18;
    private static final ResourceLocation LOCK = ResourceLocation.fromNamespaceAndPath("amagicway", "textures/ui/magic_lock.png");
    private static final ResourceLocation SCROLL = ResourceLocation.fromNamespaceAndPath("amagicway", "textures/item/scroll.png");
    private final WorkbenchMenu menu;
    private int source = -1;

    BindingGrid(WorkbenchMenu menu) {
        this.menu = menu;
    }

    boolean dragging() {
        return source >= 0;
    }

    void cancel() {
        source = -1;
    }

    private int hit(int page, double x, double y) {
        if (x < X || x >= X + SIZE * STEP || y < Y || y >= Y + STEP)
            return -1;
        int index = page * SIZE + (int) (x - X) / STEP;
        return index < Binding.contents(menu.input()).spells().size() ? index : -1;
    }

    boolean press(int page, double x, double y, int button, IntConsumer send) {
        if (dragging()) {
            if (button == 1)
                cancel();
            return true;
        }
        int index = hit(page, x, y);
        if (index < 0 || Binding.contents(menu.input()).spells().get(index).equals(Binding.EMPTY))
            return false;
        if (button == 0)
            source = index;
        else if (button == 1 && !Binding.locked(menu.input(), index))
            send.accept(menu.extractButton(index));
        return true;
    }

    // Drop on the left/right half to insert before/after. Adjust for removing the source.
    private int boundary(int page, double x, double y) {
        int index = hit(page, x, y);
        if (index < 0)
            return -1;
        return index + ((x - X) % STEP >= STEP / 2 ? 1 : 0);
    }

    void release(int page, double x, double y, IntConsumer send) {
        int edge = boundary(page, x, y);
        int to = edge > source ? edge - 1 : edge;
        if (to >= 0 && to != source)
            send.accept(menu.moveButton(source, to));
        cancel();
    }

    void draw(GuiGraphics g, int page, int mx, int my) {
        var book = menu.input();
        var contents = Binding.contents(book);
        // A new book starts with one slot, even before its contents are written.
        int unlocked = book.has(ModDataComponents.SPELL_BOOK) ? Math.max(1, contents.spells().size()) : 0;
        int first = page * SIZE;
        g.fill(4, 51, 172, 75, 0xff494949);
        g.renderOutline(4, 51, 168, 24, 0xff101010);
        int hover = hit(page, mx, my);
        for (int i = first; i < first + SIZE; i++) {
            int x = X + (i - first) * STEP;
            g.fill(x, Y, x + STEP, Y + STEP, 0xff545454);
            g.fill(x, Y, x + STEP - 1, Y + STEP - 1, 0xff202020);
            g.fill(x + 1, Y + 1, x + STEP - 1, Y + STEP - 1, 0xff3a3a3a);
            if (unlocked == 0)
                continue;
            if (i >= unlocked) {
                g.blit(LOCK, x + 1, Y + 1, 0, 0, 16, 16, 16, 16);
                continue;
            }
            if (hover == i && !dragging())
                g.renderOutline(x, Y, STEP, STEP, 0xffffffff);
            var id = contents.spells().isEmpty() ? Binding.EMPTY : contents.spells().get(i);
            float shade = i == source ? 0.5f : 1;
            g.setColor(shade, shade, shade, 1);
            g.blit(SpellDisplays.INSTANCE.get(id).icon(), x + 1, Y + 1, 0, 0, 16, 16, 16, 16);
            g.setColor(1, 1, 1, 1);
            if (Binding.locked(book, i))
                g.blit(LOCK, x + 8, Y + 8, 0, 0, 10, 10, 10, 10);
        }
        int edge = boundary(page, mx, my);
        if (dragging() && edge >= 0) {
            int x = X + (edge - first) * STEP;
            g.fill(x - 1, Y, x + 1, Y + STEP, 0xffffffff);
        }
    }

    void overlay(GuiGraphics g, Font font, int page, int left, int top, int mx, int my) {
        if (dragging()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            RenderSystem.enableBlend();
            g.setColor(1, 1, 1, 0.65f);
            g.blit(SCROLL, mx - 8, my - 8, 0, 0, 16, 16, 16, 16);
            g.setColor(1, 1, 1, 1);
            RenderSystem.disableBlend();
            g.pose().popPose();
            return;
        }
        int index = hit(page, mx - left, my - top);
        if (index < 0 || !menu.getCarried().isEmpty())
            return;
        var id = Binding.contents(menu.input()).spells().get(index);
        if (id.equals(Binding.EMPTY))
            return;
        var title = Component.literal("[ ").append(SpellDisplays.INSTANCE.get(id).name()).append(" ]")
            .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
        var details = Component.empty().append(title);
        SpellRegistry.INSTANCE.castable(id).ifPresent(spell ->
            details.append(Component.translatable("menu.amw.binding_details",
                String.format(Locale.ROOT, "%.1f", spell.castTicks() / 20.0),
                BigDecimal.valueOf(spell.soulCost()).stripTrailingZeros().toPlainString(),
                BookTableScreen.names(spell.attributes()), Component.translatable("menu.amw.grade." + spell.grade()),
                Component.translatableWithFallback("menu.amw.type." + spell.type(), spell.type()))));
        if (Binding.locked(menu.input(), index))
            details.append("\n").append(Component.translatable("menu.amw.locked").withStyle(ChatFormatting.RED));
        g.renderTooltip(font, font.split(details, Math.min(190, g.guiWidth() - 32)), mx, my);
    }
}
