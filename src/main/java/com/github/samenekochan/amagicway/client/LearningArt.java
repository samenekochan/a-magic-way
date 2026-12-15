package com.github.samenekochan.amagicway.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

// #anchor Learning : Bedrock learning_station texture slices
@SuppressWarnings("null")
final class LearningArt {
    static final ResourceLocation BOOK = texture("book_background_small");
    static final ResourceLocation CLOSE = texture("close_button");
    static final ResourceLocation DESCRIPTION = texture("description_toggle_button");
    static final ResourceLocation FRAME = ui("scroll_frame");
    static final ResourceLocation LOCK = ui("locked_spell");
    private static final ResourceLocation PANEL = texture("background_scroll");
    private static final ResourceLocation DIVIDER = texture("background_scroll_gap");
    private static final ResourceLocation NORMAL = texture("button_unpress");
    private static final ResourceLocation HOVER = texture("button_hover");
    private static final ResourceLocation PRESSED = texture("button_press");

    private LearningArt() {
    }

    private static ResourceLocation ui(String name) {
        return ResourceLocation.fromNamespaceAndPath("amagicway", "textures/ui/" + name + ".png");
    }

    static ResourceLocation texture(String name) {
        return ui("learning_station/" + name);
    }

    static void scroll(GuiGraphics g, int x, int y, boolean expanded) {
        panel(g, PANEL, x, y, 112, 145, 14, 4);
        divider(g, x + 10, y + 113);
        if (!expanded)
            divider(g, x + 10, y + 63);
    }

    private static void divider(GuiGraphics g, int x, int y) {
        g.blit(DIVIDER, x, y, 0, 0, 2, 2, 10, 2);
        g.blit(DIVIDER, x + 2, y, 88, 2, 2, 0, 6, 2, 10, 2);
        g.blit(DIVIDER, x + 90, y, 8, 0, 2, 2, 10, 2);
    }

    static final int CRAFT_WIDTH = 102;

    static void craft(GuiGraphics g, int x, int y, boolean hover, boolean pressed) {
        panel(g, pressed ? PRESSED : hover ? HOVER : NORMAL, x, y, CRAFT_WIDTH, 20, 16, 7);
    }

    private static void panel(GuiGraphics g, ResourceLocation texture, int x, int y, int w, int h, int size, int edge) {
        int[] src = { 0, edge, size - edge, size };
        int[] dx = { x, x + edge, x + w - edge, x + w };
        int[] dy = { y, y + edge, y + h - edge, y + h };
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                g.blit(texture, dx[i], dy[j], dx[i + 1] - dx[i], dy[j + 1] - dy[j],
                    src[i], src[j], src[i + 1] - src[i], src[j + 1] - src[j], size, size);
    }
}
