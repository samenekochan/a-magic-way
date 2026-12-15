package com.github.samenekochan.amagicway.client;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.client.hud.SpellDisplays;
import com.github.samenekochan.amagicway.table.LearningMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
public final class LearningScreen extends Screen implements MenuAccess<LearningMenu> {
    private static final List<String> ELEMENTS = List.of("fire", "dark", "nature", "wind", "void",
        "ice", "water", "thunder", "light");
    private static final int ROW = 32;
    private static final int LIST_HEIGHT = 140;
    private final LearningMenu menu;
    private final Viewport list = new Viewport();
    private final Viewport details = new Viewport();
    private final Viewport materials = new Viewport();
    private Viewport dragging;
    private int filter;
    private int shelves;
    private int selected = -1;
    private int left;
    private int top;
    private int paper;
    private boolean expanded;
    private boolean pressed;
    private Button craft;

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(LearningMenu.TYPE.get(), LearningScreen::new);
    }

    private LearningScreen(LearningMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
    }

    @Override
    public LearningMenu getMenu() {
        return menu;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (minecraft.player != null && minecraft.player.containerMenu == menu)
            minecraft.player.closeContainer();
        else
            super.onClose();
    }

    private Component name(int index) {
        return SpellDisplays.INSTANCE.get(menu.recipes.get(index).spell().id()).name();
    }

    @FunctionalInterface
    private interface Draw {
        void render(GuiGraphics g, boolean hover);
    }

    private Button control(Component label, int x, int y, int w, int h, Runnable action, Draw draw) {
        return addRenderableWidget(new Button(Button.builder(label, b -> action.run()).bounds(x, y, w, h)) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
                draw.render(g, isHovered() || (isFocused() && minecraft.getLastInputType().isKeyboard()));
            }
        });
    }

    // #anchor Learning : Showcase layout, 196 x 145 list, 112 x 145 recipe panel
    @Override
    protected void init() {
        shelves = menu.bookshelves();
        // Keep the book centered and shorten the ribbons on narrow screens.
        left = Math.max((width - 312) / 2, Math.min(65, (width - 232) / 2));
        top = (height - 208) / 2 + 19;
        paper = width - left - 112;
        for (int i = 0; i < ELEMENTS.size(); i++)
            bookmark(i);
        sideButton(false, Component.translatableWithFallback("gui.close", "Close"), this::onClose);
        sideButton(true, Component.translatable("menu.amw.description"), () -> {
            expanded = !expanded;
            details.scroll = 0;
        });

        var matches = IntStream.range(0, menu.recipes.size()).filter(i -> filter < 0
            || menu.recipes.get(i).spell().attributes().contains(ELEMENTS.get(filter))).boxed().toList();
        list.place(left + 2, top + 2, paper - left - 8, LIST_HEIGHT, matches.size() * ROW);
        for (int i = 0; i < matches.size(); i++) {
            int y = list.y + i * ROW - list.scroll;
            if (y + ROW > list.y && y < list.y + LIST_HEIGHT)
                entry(matches.get(i), y);
        }
        craft = control(Component.translatable("menu.amw.craft_scroll"), paper + 5, top + 119, LearningArt.CRAFT_WIDTH, 20, () -> {
            if (canCraft()) {
                pressed = craft.isHovered();
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, menu.buttonId(selected));
            }
        }, (g, hover) -> {
            LearningArt.craft(g, paper + 5, top + 119, hover, pressed);
            var label = Component.literal(craft.getMessage().getString().toUpperCase(Locale.ROOT))
                .withStyle(ChatFormatting.BOLD);
            g.pose().pushPose();
            g.pose().translate(paper + 56, top + (pressed ? 126 : 124), 0);
            g.pose().scale(Math.min(0.75f, 94f / Math.max(1, font.width(label))), 1, 1);
            g.drawString(font, label, -font.width(label) / 2, 0, hover ? 0xffe4b0 : 0xa28b70, false);
            g.pose().popPose();
        });
        tick();
    }

    private boolean canCraft() {
        return selected >= 0 && menu.recipes.get(selected).canCraft(minecraft.player, menu.bookshelves());
    }

    @Override
    public void tick() {
        if (shelves != menu.bookshelves()) {
            rebuildWidgets();
            return;
        }
        craft.visible = craft.active = canCraft();
    }

    private void bookmark(int index) {
        String element = ELEMENTS.get(index);
        var image = LearningArt.texture(element + "_type_button");
        // The first ribbon is centered on the top edge of the list.
        int y = top - 10 + index * 17;
        var label = Component.translatableWithFallback("menu.amw.element." + element,
            Character.toUpperCase(element.charAt(0)) + element.substring(1) + " Type");
        int reach = Math.min(left, filter == index ? 65 : 61);
        control(label, left - reach, y + 1, reach - (filter == index ? 1 : 6), 17, () -> {
            filter = filter == index ? -1 : index;
            selected = -1;
            list.scroll = 0;
            rebuildWidgets();
        }, (g, hover) -> {
            boolean picked = filter == index;
            int x = left - (picked || hover ? reach : Math.min(left, 48));
            int end = left - (picked ? 1 : 6);
            // The page covers the resting tabs. The selected tab lies over the page.
            int clipTop = filter >= 0 && index - 1 == filter ? y + 3 : y;
            int clipBottom = index + 1 == filter ? y + 17 : y + 20;
            g.enableScissor(x, clipTop, end, clipBottom);
            int tabWidth = picked ? end - x : 64;
            g.blit(image, x, y, tabWidth, 20, 0, 0, 64, 20, 64, 20);
            g.disableScissor();
        }).setTooltip(Tooltip.create(Component.translatable("menu.amw.filter", label)));
    }

    private void sideButton(boolean description, Component label, Runnable action) {
        int x = paper + 118;
        int y = top - 10 + (description ? 22 : 0);
        control(label, x, y, Math.min(width - x, 52), 20, action, (g, hover) -> {
            int reach = hover || (description && expanded) ? 52 : 40;
            int end = Math.min(width, x + reach);
            g.enableScissor(x, y, end, y + 20);
            g.blit(description ? LearningArt.DESCRIPTION : LearningArt.CLOSE, end - 64, y, 0, 0, 64, 20, 64, 20);
            g.disableScissor();
        }).setTooltip(Tooltip.create(label));
    }

    private boolean unlocked(int index) {
        return minecraft.player.isCreative() || menu.bookshelves() >= menu.recipes.get(index).requiredBookshelves();
    }

    private void entry(int index, int y) {
        var recipe = menu.recipes.get(index);
        var spell = recipe.spell();
        int x = list.x;
        int w = list.w - 4;
        int start = Math.max(y, list.y);
        var button = control(name(index), x, start, w, Math.min(y + ROW, list.y + LIST_HEIGHT) - start, () -> {
            if (unlocked(index)) {
                selected = index;
                details.scroll = materials.scroll = 0;
                tick();
            }
        }, (g, hover) -> {
            boolean locked = !unlocked(index);
            int color = locked ? 0xff6666 : selected == index ? 0xffff55 : 0xffffff;
            g.enableScissor(x, list.y, x + w, list.y + LIST_HEIGHT);
            g.fill(x, y, x + w, y + ROW, hover ? 0xffffffff : 0xff101010);
            g.fill(x + 1, y + 1, x + w - 1, y + ROW - 1, locked ? 0xff2b3c48 : hover ? 0xff555555 : 0xff3a3a3a);
            g.fill(x + 1, y + 1, x + w - 1, y + 2, locked ? 0x99ffffff : 0x40ffffff);
            var text = Component.literal(name(index).getString())
                .withStyle(ChatFormatting.BOLD);
            if (locked)
                text.withStyle(ChatFormatting.OBFUSCATED);
            g.enableScissor(x, list.y, x + w - 29, list.y + LIST_HEIGHT);
            Button.renderScrollingString(g, font, text, x + 4, x + 4, y + 5, x + w - 30, y + 15, color);
            String grade = Component.translatable("menu.amw.grade." + spell.grade()).getString();
            g.drawString(font, "[ " + grade.toUpperCase(Locale.ROOT) + " ]", x + 4, y + 16, color);
            g.disableScissor();
            g.blit(LearningArt.FRAME, x + w - 28, y + 4, 0, 0, 24, 24, 24, 24);
            boolean hidden = locked && menu.bookshelves() * 4 < (spell.grade() - 1) * 25;
            g.blit(hidden ? LearningArt.LOCK : SpellDisplays.INSTANCE.get(spell.id()).icon(),
                x + w - 24, y + 8, 0, 0, 16, 16, 16, 16);
            g.disableScissor();
        });
        if (recipe.requiredBookshelves() > 0)
            button.setTooltip(Tooltip.create(Component.translatable("menu.amw.shelves", shelves,
                recipe.requiredBookshelves())));
    }

    // #anchor Learning : Scroll description and recipe independently
    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        g.blit(LearningArt.BOOK, left - 26, top - 19, paper + 112 - left + 52, 208, 0, 0, 390, 208, 390, 208);
        var heading = Component.literal(title.getString().toUpperCase(Locale.ROOT)).withStyle(ChatFormatting.BOLD);
        g.pose().pushPose();
        g.pose().translate((left + paper + 112) / 2.0, top - 10, 0);
        g.pose().scale(0.75f, 1, 1);
        g.drawString(font, heading, -font.width(heading) / 2, 0, 0x333333, false);
        g.pose().popPose();
        g.fill(left, top, paper - 4, top + 145, 0xff171717);
        g.renderOutline(left, top, paper - left - 4, 145, 0xff080808);
        list.bar(g);
        LearningArt.scroll(g, paper, top, expanded);
        if (selected < 0)
            return;
        var recipe = menu.recipes.get(selected);
        var spell = recipe.spell();
        var type = Component.translatableWithFallback("menu.amw.type." + spell.type(), spell.type());
        String key = spell.id().toLanguageKey("spell", "description");
        var description = Component.translatable("menu.amw.details", name(selected),
            String.format(Locale.ROOT, "%.1f", spell.castTicks() / 20.0),
            BigDecimal.valueOf(spell.soulCost()).stripTrailingZeros().toPlainString(),
            spell.attributes().stream().map(LearningScreen::displayAttribute).collect(Collectors.joining(", ")), type, Component.translatableWithFallback(key, ""));
        drawText(g, details, description, top + 5, expanded ? 105 : 55);
        if (!expanded) {
            var costs = Component.translatable("menu.amw.recipes");
            for (var cost : recipe.materials()) {
                var line = Component.literal("\n").append(cost.item().getDescription()).append(" x" + cost.count());
                if (!minecraft.player.isCreative() && cost.available(minecraft.player) < cost.count())
                    line.withStyle(ChatFormatting.RED);
                costs.append(line);
            }
            drawText(g, materials, costs, top + 67, 44);
        }
    }

    private static String displayAttribute(String name) {
        return name.isEmpty() ? name : Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private void drawText(GuiGraphics g, Viewport view, Component text, int y, int h) {
        var lines = font.split(text, 137);
        view.place(paper + (view == details ? 3 : 5), y, 104, h, lines.size() * 7);
        g.enableScissor(view.x, y, view.x + view.w, y + h);
        g.pose().pushPose();
        g.pose().translate(view.x, y - view.scroll, 0);
        g.pose().scale(0.7f, 0.7f, 1);
        for (int i = 0; i < lines.size(); i++)
            g.drawString(font, lines.get(i), 0, i * 10, 0xffffff, false);
        g.pose().popPose();
        g.disableScissor();
        view.bar(g);
    }

    private Viewport at(double x, double y) {
        if (list.contains(x, y))
            return list;
        if (selected >= 0) {
            if (details.contains(x, y))
                return details;
            if (!expanded && materials.contains(x, y))
                return materials;
        }
        return null;
    }

    private void scroll(Viewport view, int amount) {
        int next = Math.clamp(amount, 0, view.limit);
        if (view.scroll != next) {
            view.scroll = next;
            if (view == list)
                rebuildWidgets();
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        var view = at(x, y);
        if (view == null)
            return super.mouseScrolled(x, y, horizontal, vertical);
        scroll(view, view.scroll - (int) Math.round(vertical * (view == list ? ROW : 13)));
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        var view = at(x, y);
        if (button == 0 && view != null && view.limit > 0 && x >= view.x + view.w - 4) {
            dragging = view;
            scroll(view, view.position(y));
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragging == null)
            return super.mouseDragged(x, y, button, dx, dy);
        scroll(dragging, dragging.position(y));
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        pressed = false;
        dragging = null;
        return super.mouseReleased(x, y, button);
    }

    private static final class Viewport {
        int x, y, w, h;
        int scroll, limit, thumb;

        void place(int x, int y, int w, int h, int content) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            limit = Math.max(0, content - h);
            scroll = Math.min(scroll, limit);
            thumb = Math.max(8, h * h / (h + limit));
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        int position(double my) {
            return (int) Math.round((my - y - thumb / 2.0) * limit / (h - thumb));
        }

        void bar(GuiGraphics g) {
            if (limit <= 0)
                return;
            int offset = y + scroll * (h - thumb) / limit;
            g.fill(x + w - 4, y, x + w - 1, y + h, 0xff454545);
            g.fill(x + w - 4, offset, x + w, offset + thumb, 0xff171717);
            g.fill(x + w - 3, offset + 1, x + w - 1, offset + thumb - 1, 0xffdddddd);
        }
    }
}
