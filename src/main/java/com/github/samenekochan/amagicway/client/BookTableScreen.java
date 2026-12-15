package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.table.Binding;
import com.github.samenekochan.amagicway.table.WorkbenchMenu;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

@SuppressWarnings("null")
abstract class BookTableScreen extends AbstractContainerScreen<WorkbenchMenu> {
    protected static final int MAIN_WIDTH = 177;
    private static final int PANEL = 170;
    private final int toolbarX;
    protected final long openedAt = Util.getMillis();
    protected ItemStack input = ItemStack.EMPTY;
    protected ItemStack material = ItemStack.EMPTY;
    protected boolean attributes;
    protected int panelWidth;
    private boolean description;
    private int bookLine;
    private List<FormattedCharSequence> lines = List.of();

    BookTableScreen(WorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        toolbarX = MAIN_WIDTH - (menu.binding ? 58 : 85);
        imageWidth = MAIN_WIDTH;
        imageHeight = 166;
        inventoryLabelY = 74;
    }

    @Override
    protected void containerTick() {
        if (!ItemStack.matches(input, menu.input()) || !ItemStack.matches(material, menu.material())) {
            if (!ItemStack.matches(input, menu.input())) {
                inputChanged();
                bookLine = 0;
            }
            rebuildWidgets();
        }
    }

    // #anchor Tables : Layout and toolbar
    private boolean compact() {
        return width < MAIN_WIDTH + 2 * (PANEL + 2);
    }

    @Override
    protected void init() {
        super.init();
        if (compact() && attributes)
            description = false;
        panelWidth = Math.min(PANEL, width - MAIN_WIDTH - 2);
        int offset = panelWidth + 2;
        // Inventory overlays read the container width from the slot origin.
        imageWidth = MAIN_WIDTH + (attributes ? offset : 0);
        leftPos = (width - MAIN_WIDTH + (description ? offset : 0) - (attributes ? offset : 0)) / 2;
        topPos = Math.max(24, topPos);
        titleLabelX = (MAIN_WIDTH - font.width(title)) / 2;
        input = menu.input().copy();
        material = menu.material().copy();
        addTableControls();
        if (description) {
            lines = input.has(ModDataComponents.SPELL_BOOK) ? font.split(bookInfo(input, false), panelWidth - 12) : List.of();
            bookLine = Math.min(bookLine, maxLine());
        }
        toggle(toolbarX + 8, "spell_description", description, () -> {
            description = !description;
            if (compact()) attributes = false;
        });
        if (!menu.binding) {
            toggle(toolbarX + 35, "spell_attributes", attributes, () -> {
                attributes = !attributes;
                if (compact()) description = false;
            });
        }
        addRenderableWidget(new Button(Button.builder(Component.translatableWithFallback("gui.close", "Close"), b -> onClose())
            .bounds(leftPos + MAIN_WIDTH - 23, topPos - 19, 15, 18)) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
                if (isHoveredOrFocused())
                    g.fill(getX(), getY(), getX() + width, getY() + height, 0xff666666);
                g.drawCenteredString(font, "×", getX() + width / 2, getY() + 5, -1);
            }
        });
    }

    private void toggle(int x, String name, boolean selected, Runnable action) {
        var label = Component.translatable("menu.amw." + name);
        var icon = texture(name);
        addRenderableWidget(new Button(Button.builder(label, b -> {
            action.run();
            rebuildWidgets();
        }).bounds(leftPos + x, topPos - 19, 25, 18).tooltip(Tooltip.create(label))) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
                bevel(g, getX(), getY(), 25, 18, selected, selected ? 0xff898989 : isHovered() ? 0xffeeeeee : 0xffc6c6c6);
                g.blit(icon, getX() + 3, getY() + 2, 0, 0, 19, 13, 19, 13);
            }
        });
    }

    protected static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("amagicway", "textures/ui/" + name + ".png");
    }

    protected void send(int id) {
        if (menu.getCarried().isEmpty() && ItemStack.matches(input, menu.input())
            && ItemStack.matches(material, menu.material()))
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    protected abstract void addTableControls();

    protected abstract void inputChanged();

    // #anchor Tables : Book rules
    protected static MutableComponent bookInfo(ItemStack stack, boolean preview) {
        var book = stack.get(ModDataComponents.SPELL_BOOK);
        if (book == null)
            return stack.getHoverName().copy();
        var title = preview ? stack.getHoverName().copy()
            : Component.literal("[ ").append(stack.getHoverName()).append(" ]").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
        var spells = Binding.contents(stack).spells();
        long used = spells.stream().filter(id -> !Binding.EMPTY.equals(id)).count();
        var capacity = preview ? Component.translatable("menu.amw.max_spells", book.maxSpells())
            : Component.translatable("menu.amw.book_slots", used, Math.max(1, spells.size()), book.maxSpells());
        return Component.empty().append(title).append("\n\n").append(capacity)
            .append(Component.translatable("menu.amw.book_rules", names(book.compatibleAttributes()),
                names(book.incompatibleAttributes()), names(book.compatibleTypes()),
                Component.translatable("menu.amw.grade." + book.minGrade()),
                Component.translatable("menu.amw.grade." + book.maxGrade())));
    }

    static String names(List<String> values) {
        if (values.isEmpty())
            return "-";
        return values.stream().filter(name -> !name.isEmpty())
            .map(name -> Character.toUpperCase(name.charAt(0)) + name.substring(1))
            .collect(Collectors.joining(", "));
    }

    private int maxLine() {
        return Math.max(0, lines.size() - 15);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (dy != 0 && y >= topPos && y < topPos + imageHeight) {
            int step = dy > 0 ? -1 : 1;
            if (description && x >= leftPos - panelWidth - 2 && x < leftPos) {
                bookLine = Math.clamp(bookLine + step, 0, maxLine());
                return true;
            }
        }
        return super.mouseScrolled(x, y, dx, dy);
    }

    @Override
    protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
        if (x >= left + toolbarX && x < left + MAIN_WIDTH && y >= top - 23 && y < top)
            return false;
        return y < top || y >= top + imageHeight || x < left - (description ? panelWidth + 2 : 0)
            || x >= left + MAIN_WIDTH + (attributes ? panelWidth + 2 : 0);
    }

    // Raised frame for the toolbar and inventory.
    private static void panel(GuiGraphics g, int x, int y, int w, int h, int fill, int light, int dark) {
        int right = x + w, bottom = y + h;
        g.fill(x + 2, y, right - 2, bottom, 0xff101010);
        g.fill(x, y + 2, right, bottom - 2, 0xff101010);
        g.fill(x + 1, y + 1, right - 1, bottom - 1, 0xff101010);
        g.fill(x + 3, y + 1, right - 3, bottom - 1, dark);
        g.fill(x + 1, y + 3, right - 1, bottom - 3, dark);
        g.fill(x + 2, y + 2, right - 2, bottom - 2, dark);
        g.fill(x + 3, y + 1, right - 3, y + 3, light);
        g.fill(x + 1, y + 3, x + 3, bottom - 3, light);
        g.fill(x + 2, y + 2, x + 3, y + 3, light);
        g.fill(x + 3, y + 3, right - 3, bottom - 3, fill);
    }

    protected static void bevel(GuiGraphics g, int x, int y, int w, int h, boolean inset, int fill) {
        g.fill(x, y, x + w, y + h, inset ? 0xffeeeeee : 0xff464646);
        g.fill(x, y, x + w - 2, y + h - 2, inset ? 0xff464646 : 0xffeeeeee);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        g.renderOutline(x, y, w, h, 0xff171717);
    }

    protected static void scrollBar(GuiGraphics g, int x, int y, int height, int pos, int max) {
        g.fill(x, y, x + 3, y + height, 0xff171717);
        int top = max == 0 ? y : y + (height - 10) * pos / max;
        g.fill(x, top, x + 3, top + 10, 0xffdddddd);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        panel(g, x + toolbarX, y - 23, MAIN_WIDTH - toolbarX, 26, 0xff484848, 0xff686868, 0xff363636);
        panel(g, x, y, MAIN_WIDTH, imageHeight, 0xffc6c6c6, -1, 0xff555555);
        for (var slot : menu.slots) {
            int size = !menu.binding && slot.index == 0 ? 25 : 18;
            int sx = x + slot.x + 8 - size / 2, sy = y + slot.y + 8 - size / 2;
            g.fill(sx, sy, sx + size, sy + size, -1);
            g.fill(sx, sy, sx + size - 1, sy + size - 1, 0xff373737);
            g.fill(sx + 1, sy + 1, sx + size - 1, sy + size - 1, 0xff8b8b8b);
        }
        if (description) {
            int left = x - panelWidth - 2;
            sidePanel(g, left, y);
            for (int i = bookLine; i < Math.min(lines.size(), bookLine + 15); i++)
                g.drawString(font, lines.get(i), left + 5, y + 5 + (i - bookLine) * 10, -1, false);
            if (maxLine() > 0)
                scrollBar(g, left + panelWidth - 6, y + 6, 154, bookLine, maxLine());
        }
    }

    protected void sidePanel(GuiGraphics g, int x, int y) {
        // Both information panels use the same flat grey border and stepped corners.
        int right = x + panelWidth, bottom = y + imageHeight;
        g.fill(x + 2, y, right - 2, bottom, 0xff000000);
        g.fill(x, y + 2, right, bottom - 2, 0xff000000);
        g.fill(x + 1, y + 1, right - 1, bottom - 1, 0xff000000);
        g.fill(x + 2, y + 1, right - 2, bottom - 1, 0xff555555);
        g.fill(x + 1, y + 2, right - 1, bottom - 2, 0xff555555);
        g.fill(x + 4, y + 3, right - 4, bottom - 3, 0xff212121);
        g.fill(x + 3, y + 4, right - 3, bottom - 4, 0xff212121);
    }

}
