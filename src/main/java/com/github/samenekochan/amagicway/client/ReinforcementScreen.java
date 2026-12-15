package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.registry.ModAttributes;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.table.AttributeUpgrade;
import com.github.samenekochan.amagicway.table.Reinforcement;
import com.github.samenekochan.amagicway.table.WorkbenchMenu;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

@SuppressWarnings("null")
final class ReinforcementScreen extends BookTableScreen {
    private static final ResourceLocation INPUT_HINT = texture("reinforcement_item");
    private static final int HINT_FRAMES = 5;
    private int first, maxFirst;
    private boolean hasConversions;
    private static final int GOLD = 0xffaa00;
    private List<FormattedCharSequence> preview = List.of();
    private int previewX, previewY;

    ReinforcementScreen(WorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        menu.getSlot(1).setBackground(InventoryMenu.BLOCK_ATLAS,
            ResourceLocation.withDefaultNamespace("item/empty_slot_lapis_lazuli"));
    }

    @Override
    protected void inputChanged() {
        first = 0;
    }

    @Override
    protected void addTableControls() {
        var targets = menu.targets();
        hasConversions = !targets.isEmpty();
        maxFirst = Math.max(0, targets.size() - 2);
        first = Math.min(first, maxFirst);
        for (int i = first; i < Math.min(targets.size(), first + 2); i++)
            conversion(i, targets.get(i).getDefaultInstance());
        if (attributes && input.has(ModDataComponents.ATTRIBUTE_POINTS)) {
            for (int i = 0; i < AttributeUpgrade.ALL.size(); i++)
                attribute(i, AttributeUpgrade.ALL.get(i));
        }
    }

    private boolean affordable(int cost) {
        return material.is(Items.LAPIS_LAZULI) && material.getCount() >= cost;
    }

    // #anchor Reinforcement : Conversion preview
    private void conversion(int index, ItemStack target) {
        var result = Reinforcement.upgrade(input, target);
        int cost = target.get(ModDataComponents.REINFORCEMENT).cost();
        // The original table uses the same status for the row and its hover text.
        Component label;
        if (result.isEmpty())
            label = Component.translatable("menu.amw.unsupported_spell").withStyle(ChatFormatting.RED);
        else if (!affordable(cost))
            label = Component.translatable("menu.amw.lapis", cost).withStyle(ChatFormatting.RED);
        else
            label = target.getHoverName();
        boolean available = !result.isEmpty() && affordable(cost);
        var tooltip = font.split(available ? bookInfo(target, true) : label, Math.min(210, width - 38));
        var rows = font.split(label, 90);
        var button = new Button(Button.builder(label, b -> send(AttributeUpgrade.ALL.size() + index))
            .bounds(leftPos + 42, topPos + 22 + (index - first) * 25, 120, 23)) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
                int x = getX(), y = getY();
                boolean hover = isHoveredOrFocused();
                g.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xff000000);
                if (hover && active)
                    g.fill(x, y, x + width, y + height, 0xff599832);
                else
                    darkFrame(g, x, y, width, height, false);
                if (hover)
                    g.renderOutline(x, y, width, height, -1);
                if (hover) {
                    preview = tooltip;
                    previewX = isHovered() ? mx : x + width / 2;
                    previewY = isHovered() ? my : y + height / 2;
                }
                int count = Math.min(2, rows.size());
                for (int i = 0; i < count; i++)
                    g.drawString(font, rows.get(i), x + 4, y + 8 - (count - 1) * 5 + i * 10, -1, false);
                if (!hover || !active)
                    darkFrame(g, x + 97, y + 2, 20, 20, true);
                g.renderItem(result.isEmpty() ? target : result, x + 99, y + 4);
            }
        };
        button.active = available;
        addRenderableWidget(button);
    }

    // The conversion row is raised, while the item well reverses the same bevel.
    private static void darkFrame(GuiGraphics g, int x, int y, int w, int h, boolean inset) {
        int light = 0xff4e4e4e, dark = 0xff212121;
        g.fill(x, y, x + w, y + h, inset ? light : dark);
        g.fill(x, y, x + w - 1, y + h - 1, inset ? dark : light);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xff3a3a3a);
        g.fill(x + w - 1, y, x + w, y + 1, 0xff373737);
        g.fill(x, y + h - 1, x + 1, y + h, 0xff373737);
    }

    private void conversionScrollBar(GuiGraphics g, int x, int y) {
        // Rail shares the panel color. Keep the showcase handle visible for short lists.
        int travel = 47 - 15;
        int top = maxFirst == 0 ? y : y + travel * first / maxFirst;
        g.fill(x, top, x + 5, top + 15, 0xff131311);
        g.fill(x + 1, top + 1, x + 4, top + 2, -1);
        g.fill(x + 1, top + 2, x + 4, top + 13, 0xffc6c6c6);
        g.fill(x + 1, top + 13, x + 4, top + 14, 0xff717171);
    }
    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (maxFirst > 0 && dy != 0 && x >= leftPos + 40 && x < leftPos + 170 && y >= topPos + 19 && y < topPos + 74) {
            first = Math.clamp(first + (dy > 0 ? -1 : 1), 0, maxFirst);
            rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(x, y, dx, dy);
    }

    // #anchor Reinforcement : Attribute allocation
    private void attribute(int id, AttributeUpgrade upgrade) {
        // Read one equipment slot so hand-wide bonuses and allocated points count once.
        var slot = input.getItem() instanceof ArmorItem armor ? armor.getEquipmentSlot() : EquipmentSlot.MAINHAND;
        var attribute = upgrade.name().equals("soul_capacity") ? ModAttributes.SOUL_CAPACITY
            : ModAttributes.MAGIC_ATTRIBUTES.get(upgrade.name());
        double value = input.getAttributeModifiers().modifiers().stream()
            .filter(entry -> entry.slot().test(slot) && entry.attribute().value() == attribute.get())
            .map(entry -> entry.modifier()).filter(mod -> mod.operation() == AttributeModifier.Operation.ADD_VALUE)
            .mapToDouble(AttributeModifier::amount).sum();
        boolean capped = upgrade.allocated(input) >= upgrade.limit();
        var current = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(value);
        var next = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(capped ? value : value + upgrade.step());
        var cost = Component.translatable("menu.amw.lapis", AttributeUpgrade.COST);
        var label = Component.translatable("attribute.amw." + upgrade.name());
        var icon = texture("attribute_add_button");
        // Only the 9x9 cell is interactive. The label extends to its left.
        int labelX = leftPos + MAIN_WIDTH + 9;
        var button = new Button(Button.builder(label, b -> send(id))
            .bounds(leftPos + MAIN_WIDTH + panelWidth - 15, topPos + 25 + id * 10, 9, 9)) {
            @Override
            protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
                int x = getX(), y = getY();
                int end = x - 3;
                int start = end - 55;
                if (font.width(label) <= start - labelX - 2)
                    g.drawString(font, label, labelX, y + 1, -1, false);
                else
                    renderScrollingString(g, font, label, labelX, labelX, y, start - 2, y + 10, -1);
                int color = capped ? GOLD : active ? 0x55ff55 : 0xff5555;
                g.drawString(font, "[", start, y + 1, -1, false);
                g.drawString(font, current, start + 20 - font.width(current), y + 1, capped ? GOLD : -1, false);
                g.drawString(font, ">", start + 25, y + 1, -1, false);
                g.drawString(font, next, start + 35, y + 1, color, false);
                g.drawString(font, "]", end - 4, y + 1, -1, false);
                if (capped)
                    return;
                boolean highlight = isHovered() || (isFocused() && minecraft.getLastInputType().isKeyboard());
                g.renderOutline(x, y, width, height, highlight ? -1 : 0xff000000);
                g.blit(icon, x + 1, y + 1, 0, 0, 7, 7, 7, 7);
                if (highlight)
                    g.fill(x + 1, y + 1, x + 8, y + 8, 0xcc62b531);
            }
        };
        if (!capped)
            button.setTooltip(Tooltip.create(cost));
        button.active = affordable(AttributeUpgrade.COST) && !upgrade.preview(input).isEmpty();
        addRenderableWidget(button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int x = leftPos, y = topPos;
        // Bedrock background_with_border uses a one-pixel black frame.
        g.fill(x + 40, y + 19, x + 170, y + 74, 0xff434343);
        g.renderOutline(x + 40, y + 19, 130, 55, 0xff000000);
        if (hasConversions)
            conversionScrollBar(g, x + 164, y + 23);
        // The original reinforcement overlay cycles through five horizontal frames at 1 FPS.
        var inputSlot = menu.getSlot(0);
        if (!inputSlot.hasItem()) {
            int frame = (int) ((Util.getMillis() - openedAt) / 1000 % HINT_FRAMES);
            g.blit(INPUT_HINT, x + inputSlot.x, y + inputSlot.y, frame * 16, 0, 16, 16, HINT_FRAMES * 16, 16);
        }
        if (attributes) {
            int right = x + MAIN_WIDTH + 2;
            sidePanel(g, right, y);
            if (input.has(ModDataComponents.ATTRIBUTE_POINTS))
                g.drawString(font, Component.translatable("menu.amw.remaining",
                    AttributeUpgrade.remaining(input)), right + 8, y + 6, -1, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float partialTick) {
        preview = List.of();
        super.render(g, x, y, partialTick);
        if (!preview.isEmpty())
            g.renderTooltip(font, preview, previewX, Math.max(16, previewY));
        else
            renderTooltip(g, x, y);
    }
}
