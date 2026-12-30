package dev.thamod.gui;

import dev.thamod.util.Colors;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Colors and shapes shared by the settings screen and the HUD. */
final class Theme {
    static final int PANEL_TOP = 0xF51F1930;
    static final int PANEL_BOTTOM = 0xF5100D17;
    static final int SUNK = 0xFF0A090E;
    static final int LINE = 0xFF2F2840;
    static final int NEON = 0xFFB06CFF;
    static final int DEEP = 0xFF6A2BD9;
    static final int TEXT = 0xFFECE8F5;
    static final int DIM = 0xFFA79FBA;
    static final int SUCCESS = 0xFF5FDCA4;
    static final int ERROR = 0xFFFF7A86;

    private Theme() {
    }

    static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill, int border) {
        g.fill(x, y, x + w, y + h, fill);
        outline(g, x, y, w, h, border);
    }

    /** The main panel with a soft purple glow around it. */
    static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        for (int i = 1; i <= 5; i++) {
            outline(g, x - i, y - i, w + i * 2, h + i * 2, Colors.withAlpha(NEON, 0.24F / i));
        }
        g.fillGradient(x, y, x + w, y + h, PANEL_TOP, PANEL_BOTTOM);
        outline(g, x, y, w, h, DEEP);
    }

    /** Moves a value from 0 to 1 toward its target, independent of frame rate. */
    static float approach(float current, boolean on, float seconds) {
        float step = Math.min(1F, seconds * 14F);
        return current + ((on ? 1F : 0F) - current) * step;
    }
}
