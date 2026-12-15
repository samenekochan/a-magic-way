package com.github.samenekochan.amagicway.client.hud;

import java.util.Locale;
import com.github.samenekochan.amagicway.config.HudConfig;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;

// #anchor HUD : Original Artwork And Rendering
public final class MagicHudRenderer {
    private static final ResourceLocation SOUL_EMPTY = texture("soul/soul_empty");
    private static final ResourceLocation SOUL_FULL = texture("soul/soul_full");
    private static final ResourceLocation SOUL_DENIED = texture("soul/soul_denied");
    private static final ResourceLocation SELECTED = texture("magic_menu/selected_magic");
    private static final ResourceLocation SINGLE = texture("magic_menu/select_magic_single");
    private static final ResourceLocation SELECT = texture("magic_menu/select_magic");
    private static final ResourceLocation START = texture("magic_menu/magic_cooldown_start");
    private static final ResourceLocation READY = texture("magic_menu/magic_cooldown_finish");
    private static final ResourceLocation LOCKED = texture("magic_menu/locked");
    private static final ResourceLocation COOLDOWN = texture("magic_menu/magic_duration/duration_full");
    private static final ResourceLocation CHARGE_EMPTY = texture("magic_menu/cooldown_empty");
    private static final ResourceLocation CHARGE_FULL = texture("magic_menu/cooldown_full");
    private static final ResourceLocation CHARGE_READY = texture("magic_menu/cooldown_complete");

    private MagicHudRenderer() {
    }

    public static void render(GuiGraphics graphics, Font font, MagicHudModel model, double time, boolean showSoul) {
        boolean blending = GL11.glIsEnabled(GL11.GL_BLEND);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            if (showSoul)
                soul(graphics, font, model, time);
            if (model.hasBook()) {
                // Drawing soul text can end a font batch and disable blending.
                // The collapsed frame has translucent windows over both icons.
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                spells(graphics, font, model);
            }
        } finally {
            graphics.setColor(1, 1, 1, 1);
            if (blending)
                RenderSystem.enableBlend();
            else
                RenderSystem.disableBlend();
        }
    }

    // #anchor HUD : Soul Gauge
    @SuppressWarnings("null") // Fonts and resource IDs are checked at the render boundary or resource reload.
    private static void soul(GuiGraphics graphics, Font font, MagicHudModel model, double time) {
        String numbers = HudConfig.SOUL_NUMBERS.get() ? number(model.soul()) + "/" + number(model.capacity()) : "";
        HudLayout.Panel panel = HudLayout.soul(graphics.guiWidth(), graphics.guiHeight(), HudConfig.SCALE.get(),
            HudConfig.SOUL_X.get(), HudConfig.SOUL_Y.get(), font.width(numbers));
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(panel.x(), panel.y(), 0);
            graphics.pose().scale((float) panel.scale(), (float) panel.scale(), 1);
            image(graphics, SOUL_EMPTY, 0, 0, 16, 16, 1);
            double ratio = model.capacity() > 0 ? Math.clamp(model.soul() / model.capacity(), 0.0, 1.0) : 0.0;
            int filled = (int) Math.ceil(16 * ratio);
            if (filled > 0)
                graphics.blit(SOUL_FULL, 0, 16 - filled, 0, 16 - filled, 16, filled, 16, 16);
            boolean denied = model.insufficientSoul();
            float alpha = denied ? HudLayout.blink(time) : 1;
            if (denied)
                image(graphics, SOUL_DENIED, 0, 0, 16, 16, alpha);
            if (!numbers.isEmpty()) {
                int color = denied ? (Math.round(alpha * 255) << 24) | 0xFF1A6B : 0xFF6EEBEB;
                graphics.drawString(font, numbers, 20, 4, color);
            }
        } finally {
            graphics.setColor(1, 1, 1, 1);
            graphics.pose().popPose();
        }
    }

    // #anchor HUD : Current And Neighboring Spells
    @SuppressWarnings("null") // Spell display fallbacks and texture IDs are always present.
    private static void spells(GuiGraphics graphics, Font font, MagicHudModel model) {
        HudLayout.Panel panel = HudLayout.spells(graphics.guiWidth(), graphics.guiHeight(), HudConfig.SCALE.get(),
            HudConfig.SPELL_X.get(), HudConfig.SPELL_Y.get());
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(panel.x(), panel.y(), 0);
            graphics.pose().scale((float) panel.scale(), (float) panel.scale(), 1);
            boolean neighbors = model.spells().size() > 1;
            if (neighbors) {
                ResourceLocation left = SpellDisplays.INSTANCE.get(model.neighbor(-1)).icon();
                ResourceLocation right = SpellDisplays.INSTANCE.get(model.neighbor(1)).icon();
                if (model.selecting()) {
                    graphics.blit(left, -29, -7, 14, 14, 0, 0, 16, 16, 16, 16);
                    graphics.blit(right, 15, -7, 14, 14, 0, 0, 16, 16, 16, 16);
                } else {
                    graphics.blit(left, -17, -7, 7, 14, 0, 0, 8, 16, 16, 16);
                    graphics.blit(right, 10, -7, 7, 14, 8, 0, 8, 16, 16, 16);
                }
            }
            ResourceLocation frame = !neighbors ? SINGLE : model.selecting() ? SELECT : SELECTED;
            image(graphics, frame, -32, -12, 64, 24, 1);
            var display = SpellDisplays.INSTANCE.get(model.selected());
            image(graphics, display.icon(), -8, -8, 16, 16, 1);
            status(graphics, model.casting());
            if (model.selecting()) {
                int maxWidth = Math.max(12,
                    (int) (Math.min(panel.x() - 2, graphics.guiWidth() - panel.x() - 2) * 2 / panel.scale()) - 12);
                String text = display.name().getString();
                if (font.width(text) > maxWidth)
                    text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("…"))) + "…";
                int x = -font.width(text) / 2;
                graphics.fill(x - 6, -39, x + font.width(text) + 6, -27, 0x80000000);
                graphics.drawString(font, text, x, -37, 0xFFFFFF);
            }
        } finally {
            graphics.setColor(1, 1, 1, 1);
            graphics.pose().popPose();
        }
    }

    // #anchor HUD : Server-Confirmed Cast And Cooldown States
    @SuppressWarnings("null") // Texture constants are initialized before rendering.
    private static void status(GuiGraphics graphics, CastingHudState state) {
        switch (state.phase()) {
        case IDLE, COOLDOWN -> {
        }
        case CHARGING -> {
            image(graphics, START, -11, -11, 22, 22, 1);
            image(graphics, CHARGE_EMPTY, -10, -23, 21, 5, 1);
            int width = (int) Math.floor(21 * state.progress());
            if (width > 0)
                graphics.blit(CHARGE_FULL, -10, -23, 0, 0, width, 5, 21, 5);
        }
        case READY -> {
            image(graphics, READY, -11, -11, 22, 22, 1);
            image(graphics, CHARGE_READY, -10, -23, 21, 5, 1);
        }
        case LOCKED -> image(graphics, LOCKED, -11, -11, 22, 22, 1);
        case SPELL_DURATION -> {
            int height = (int) Math.ceil(22 * (1.0 - state.progress()));
            if (height > 0)
                graphics.blit(COOLDOWN, -11, -11, 0, 0, 22, height, 22, 22);
        }
        }
    }

    @SuppressWarnings("null") // All callers supply resource IDs, including a validated icon fallback.
    private static void image(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height,
        float alpha) {
        graphics.setColor(1, 1, 1, alpha);
        try {
            graphics.blit(texture, x, y, 0, 0, width, height, width, height);
        } finally {
            graphics.setColor(1, 1, 1, 1);
        }
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath("amagicway", "textures/ui/" + path + ".png");
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.0f", Math.floor(value));
    }
}
