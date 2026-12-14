package com.github.samenekochan.amagicway.client.hud;

// #anchor HUD : Viewport Layout
/** Pure layout calculations, shared by the renderer and local tests. */
public final class HudLayout {
    public record Panel(double x, double y, double scale) {
    }

    private HudLayout() {
    }

    public static Panel spells(int width, int height, double scale, int offsetX, int offsetY) {
        double actualScale = fitScale(width, height, scale, 64, 64);
        double halfWidth = 32 * actualScale;
        double x = width / 2.0 + offsetX;
        double bottom = height + offsetY;
        if (x - halfWidth < 2 || x + halfWidth > width - 2) {
            // Narrow screens cannot fit the original side panel next to the hotbar.
            bottom = Math.min(bottom, height - 70);
        }
        x = Math.clamp(x, halfWidth + 2, width - halfWidth - 2);
        bottom = Math.clamp(bottom, 64 * actualScale + 2, height - 2);
        return new Panel(x, bottom - 12 * actualScale, actualScale);
    }

    public static Panel soul(int width, int height, double scale, int offsetX, int offsetY, int textWidth) {
        int contentWidth = 16 + (textWidth > 0 ? textWidth + 4 : 0);
        double actualScale = fitScale(width, height, scale, contentWidth, 32);
        double left = width / 2.0 + offsetX - 8 * actualScale;
        double top = height + offsetY - 16 * actualScale;
        if (left < 2 || left + contentWidth * actualScale > width - 2) {
            top = Math.min(top, height - 70 - 16 * actualScale);
        }
        left = Math.clamp(left, 2, width - contentWidth * actualScale - 2);
        top = Math.clamp(top, 2, height - 16 * actualScale - 2);
        return new Panel(left, top, actualScale);
    }

    private static double fitScale(int width, int height, double requested, int contentWidth, int contentHeight) {
        return Math.max(0.01,
            Math.min(requested, Math.min((width - 4.0) / contentWidth, (height - 4.0) / contentHeight)));
    }

    public static float blink(double ticks) {
        double seconds = (ticks / 20.0) % 1.1;
        double t = seconds < 0.7 ? seconds / 0.7 : (seconds - 0.7) / 0.4;
        double eased = 1.0 - Math.cos(t * Math.PI / 2.0);
        return (float) (seconds < 0.7 ? 1.0 - 0.6 * eased : 0.4 + 0.6 * eased);
    }
}
