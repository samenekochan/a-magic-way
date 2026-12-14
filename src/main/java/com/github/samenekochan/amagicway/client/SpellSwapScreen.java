package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.client.hud.SpellDisplays;
import com.github.samenekochan.amagicway.config.HudConfig;
import com.github.samenekochan.amagicway.spell.SpellSwapMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.lwjgl.glfw.GLFW;

// #anchor Client : Fast Swap Wheel
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
public final class SpellSwapScreen extends Screen implements MenuAccess<SpellSwapMenu> {
    private static final ResourceLocation WHEEL = texture("spell_wheel/change_slot_wheel");
    private static final ResourceLocation FRAME = texture("scroll_frame_wheel");
    private static final ResourceLocation PRESSED = texture("scroll_frame_wheel_pressed");
    private static final ResourceLocation HELPER = texture("spell_wheel/button_helper");

    // Keyboard layout in fast_swap_scroll.json, relative to the 256px wheel center.
    private record Position(int x, int y) {
    }

    private static final Position[] POSITIONS = { new Position(0, -92), new Position(59, -70), new Position(91, -16),
        new Position(80, 46), new Position(31, 86), new Position(-31, 86), new Position(-80, 46),
        new Position(-91, -16), new Position(-59, -70) };
    private final SpellSwapMenu menu;
    private Range current;
    private int radius;

    // Half-open book slots. Each step groups up to nine children without reordering
    // them.
    private record Range(int start, int end, Range parent) {
        int stride() {
            int size = 1;
            while (end - start > size * POSITIONS.length)
                size *= POSITIONS.length;
            return size;
        }

        int count() {
            return Math.ceilDiv(end - start, stride());
        }

        Range child(int index) {
            int size = stride();
            int first = start + index * size;
            return new Range(first, Math.min(end, first + size), this);
        }

        String label() {
            return end == start + 1 ? Integer.toString(end) : (start + 1) + " - " + end;
        }
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath("amagicway", "textures/ui/" + path + ".png");
    }

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(SpellSwapMenu.TYPE.get(), SpellSwapScreen::new);
    }

    private SpellSwapScreen(SpellSwapMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        current = new Range(0, menu.spells.size(), null);
    }

    @Override
    public SpellSwapMenu getMenu() {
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

    // #anchor Wheel : Layout And Groups
    private static Position position(int index, int count, boolean even) {
        if (!even || count == POSITIONS.length)
            return POSITIONS[index];
        double angle = 2 * Math.PI * index / count;
        return new Position((int) Math.round(92 * Math.sin(angle)), (int) Math.round(-92 * Math.cos(angle)));
    }

    @Override
    protected void init() {
        radius = Math.min(128, Math.min(height / 2, width / 3));
        int count = current.count();
        boolean even = HudConfig.EVEN_FAST_SWAP_SPACING.get();
        for (int i = 0; i < count; i++) {
            var pos = position(i, count, even);
            int x = width / 2 + Math.round(pos.x() * radius / 128f);
            int y = height / 2 + Math.round(pos.y() * radius / 128f);
            var range = current.child(i);
            boolean group = current.stride() > 1;
            var label = group ? Component.literal(range.label())
                : SpellDisplays.INSTANCE.get(menu.spells.get(range.start())).name();
            addRenderableWidget(new SpellButton(x, y, i, range, group, label));
        }
    }

    private boolean back() {
        if (current.parent() == null)
            return false;
        current = current.parent();
        rebuildWidgets();
        return true;
    }

    // #anchor Wheel : Input
    // Bedrock's 72 x 72 buttons overlap. Keep the 24px frames as keyboard
    // focus targets and resolve pointer hits by distance to their centers.
    private int slotAt(double mouseX, double mouseY) {
        int nearest = -1;
        double best = Double.POSITIVE_INFINITY;
        for (var child : children()) {
            if (child instanceof SpellButton spell) {
                double dx = mouseX - (spell.getX() + 12);
                double dy = mouseY - (spell.getY() + 12);
                if (dx < -36 || dx >= 36 || dy < -36 || dy >= 36)
                    continue;
                double distance = dx * dx + dy * dy;
                if (distance < best) {
                    best = distance;
                    nearest = spell.index;
                }
            }
        }
        return nearest;
    }

    private void choose(int index) {
        if (minecraft.gameMode == null || minecraft.player == null || minecraft.player.containerMenu != menu
            || index < 0 || index >= current.count())
            return;
        var target = current.child(index);
        if (current.stride() > 1) {
            current = target;
            rebuildWidgets();
            return;
        }
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, target.start());
        onClose();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_BACKSPACE && back())
            return true;
        for (int i = 0; i < POSITIONS.length; i++) {
            if (minecraft.options.keyHotbarSlots[i].matches(key, scan)) {
                choose(i);
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && back())
            return true;
        // A group click replaces all widgets. Avoid focusing the old button afterwards.
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && current.stride() > 1) {
            int index = slotAt(x, y);
            if (index >= 0) {
                choose(index);
                return true;
            }
        }
        if (super.mouseClicked(x, y, button))
            return true;
        for (int i = 0; i < POSITIONS.length; i++) {
            if (minecraft.options.keyHotbarSlots[i].matchesMouse(button)) {
                choose(i);
                return true;
            }
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            onClose();
            return true;
        }
        return false;
    }

    // #anchor Wheel : Artwork And Spell Labels
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1, 1, 1, 0.9f);
        graphics.blit(WHEEL, width / 2 - radius, height / 2 - radius, radius * 2, radius * 2, 0, 0, 128, 128, 128, 128);
        graphics.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    private final class SpellButton extends Button {
        private final int index;
        private final Range range;
        private final ResourceLocation[] icons;

        SpellButton(int x, int y, int index, Range range, boolean group, Component label) {
            super(x - 12, y - 12, 24, 24, label, button -> choose(index), DEFAULT_NARRATION);
            this.index = index;
            this.range = range;
            icons = new ResourceLocation[Math.min(3, range.end() - range.start())];
            var tip = label.copy();
            for (int i = 0; i < icons.length; i++) {
                var id = menu.spells.get(range.start() + i);
                var display = SpellDisplays.INSTANCE.get(id);
                icons[i] = display.icon();
                if (group)
                    tip.append("\n").append(display.name());
                else if (!label.getString().equals(id.toString()))
                    tip.append("\n").append(id.toString());
            }
            if (range.end() - range.start() > icons.length)
                tip.append("\n...");
            setTooltip(Tooltip.create(tip));
        }

        // #anchor Wheel : Segmented Preview
        private void drawIcons(GuiGraphics graphics, int x, int y) {
            // Sample each strip at its matching horizontal position in the original icon.
            int left = 0;
            for (int i = 0; i < icons.length; i++) {
                int right = Math.round(16f * (i + 1) / icons.length);
                int width = right - left;
                graphics.blit(icons[i], x - 8 + left, y - 8, left, 0, width, 16, 16, 16);
                left = right;
            }
        }

        @Override
        public boolean isMouseOver(double mouseX, double mouseY) {
            return active && visible && slotAt(mouseX, mouseY) == index;
        }

        @Override
        protected boolean clicked(double mouseX, double mouseY) {
            return isMouseOver(mouseX, mouseY);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // AbstractWidget initially computes hover from the visible frame.
            isHovered = isMouseOver(mouseX, mouseY);
            int x = getX() + 12;
            int y = getY() + 12;
            int side = Integer.compare(x, SpellSwapScreen.this.width / 2);
            boolean bottom = side == 0 && y > SpellSwapScreen.this.height / 2;
            int keyX = x - side * 17;
            int keyY = y + (bottom ? 17 : side == 0 ? -17 : -13);
            boolean selected = menu.selected >= range.start() && menu.selected < range.end();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.blit(selected ? PRESSED : FRAME, x - 12, y - 12, 0, 0, 24, 24, 24, 24);
            drawIcons(graphics, x, y);
            if (isHoveredOrFocused())
                graphics.renderOutline(x - 10, y - 10, 20, 20, 0xFFFFFFFF);
            var binding = minecraft.options.keyHotbarSlots[index];
            var key = binding.getTranslatedKeyMessage();
            if (!binding.isUnbound() && font.width(key) <= 11)
                graphics.blit(HELPER, keyX - 7, keyY - 7, 0, 0, 15, 15, 15, 15);
            RenderSystem.disableBlend();
            if (!binding.isUnbound() && font.width(key) <= 11)
                graphics.drawCenteredString(font, key, keyX, keyY - 4, 0xFFFFFF);
            int available = side == 0 ? 64 : Math.min(x, SpellSwapScreen.this.width - x) - 24;
            var lines = font.split(getMessage(), Math.max(16, available));
            int count = Math.min(2, lines.size());
            int centerY = side == 0 ? y + (bottom ? -1 : 1) * (14 + count * 5) : y;
            int w = 0;
            for (int i = 0; i < count; i++)
                w = Math.max(w, font.width(lines.get(i)));
            int centerX = x + side * (18 + w / 2);
            graphics.fill(centerX - w / 2 - 5, centerY - count * 5 - 1, centerX + (w + 1) / 2 + 5, centerY + count * 5,
                0x99000000);
            for (int i = 0; i < count; i++)
                graphics.drawCenteredString(font, lines.get(i), centerX, centerY - count * 5 + 1 + i * 10,
                    selected ? 0xFFDD77 : 0xFFFFFF);
        }
    }
}
