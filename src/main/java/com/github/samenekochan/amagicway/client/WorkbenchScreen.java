package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.table.Binding;
import com.github.samenekochan.amagicway.table.WorkbenchMenu;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
public final class WorkbenchScreen extends BookTableScreen {
    private final BindingGrid grid;
    private int pages;
    private int page;
    private static final ResourceLocation PAGE_LEFT = texture("binding_page_left");
    private static final ResourceLocation PAGE_RIGHT = texture("binding_page_right");
    private static final ResourceLocation BRIDGE = texture("item_cell_bridge");
    private static final ResourceLocation BOOK = texture("casting_binding_item");
    private static final ResourceLocation SCROLL = texture("scroll_binding_item");

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.<WorkbenchMenu, AbstractContainerScreen<WorkbenchMenu>>register(WorkbenchMenu.TYPE.get(), (menu, inventory, title) -> menu.binding
            ? new WorkbenchScreen(menu, inventory, title) : new ReinforcementScreen(menu, inventory, title));
    }

    private WorkbenchScreen(WorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        grid = new BindingGrid(menu);
    }

    @Override
    protected void inputChanged() {
        grid.cancel();
        if (!input.is(menu.input().getItem()))
            page = 0;
    }

    @Override
    protected void addTableControls() {
        pages = Math.max(1, Math.ceilDiv(Binding.contents(input).spells().size(), BindingGrid.SIZE));
        page = Math.clamp(page, 0, pages - 1);
        if (pages > 1) {
            var position = Component.literal((page + 1) + " / " + pages);
            for (int step : new int[] { -1, 1 }) {
                boolean left = step < 0;
                var icon = left ? PAGE_LEFT : PAGE_RIGHT;
                var arrow = new Button(Button.builder(Component.literal(left ? "<" : ">"), b -> turn(step))
                    .bounds(leftPos + (left ? 5 : 164), topPos + 40, 8, 9)
                    .tooltip(Tooltip.create(position))) {
                    @Override
                    protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
                        int x = getX(), y = getY();
                        boolean highlight = active && (isHovered() || (isFocused() && minecraft.getLastInputType().isKeyboard()));
                        g.renderOutline(x, y, width, height, highlight ? -1 : 0xff101010);
                        g.blit(icon, x + 1, y + 1, 0, 0, 6, 7, 6, 7);
                        if (!active)
                            g.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0x77000000);
                    }
                };
                arrow.active = page + step >= 0 && page + step < pages;
                addRenderableWidget(arrow);
            }
        }
    }

    private void turn(int step) {
        if (page + step >= 0 && page + step < pages) {
            page += step;
            rebuildWidgets();
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (!grid.dragging() && super.mouseScrolled(x, y, horizontal, vertical))
            return true;
        if (pages > 1 && vertical != 0 && (grid.dragging() || x >= leftPos && x < leftPos + MAIN_WIDTH)) {
            turn(vertical < 0 ? 1 : -1);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (menu.getCarried().isEmpty() && grid.press(page, x - leftPos, y - topPos, button, this::send))
            return true;
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return grid.dragging() || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (grid.dragging() && button == 0) {
            grid.release(page, x - leftPos, y - topPos, this::send);
            return true;
        }
        return super.mouseReleased(x, y, button);
    }

    // #anchor Binding : Inventory and spell grid
    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        g.blit(BRIDGE, 81, 25, 0, 0, 14, 6, 14, 6);
        int frame = (int) ((Util.getMillis() - openedAt) / 1000 % 2);
        for (int i = 0; i < 2; i++) {
            var slot = menu.getSlot(i);
            if (!slot.hasItem())
                g.blit(i == 0 ? BOOK : SCROLL, slot.x, slot.y, frame * 16, 0, 16, 16, 32, 16);
        }
        grid.draw(g, page, mouseX - leftPos, mouseY - topPos);
        g.pose().popPose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (!grid.dragging())
            renderTooltip(g, mouseX, mouseY);
        grid.overlay(g, font, page, leftPos, topPos, mouseX, mouseY);
    }
}
