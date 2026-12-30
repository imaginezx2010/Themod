package dev.thamod.gui;

import dev.thamod.combo.ComboStatus;
import dev.thamod.config.ConfigStore;
import dev.thamod.util.Colors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Shows the latest combo message above the hotbar for a moment. */
public final class StatusHud {
    private static final float VISIBLE_SECONDS = 1.4F;
    private static final float FADE_SECONDS = 0.3F;
    private static final int BOTTOM_OFFSET = 84;

    private final ConfigStore configs;
    private ComboStatus current;
    private long shownAt;

    public StatusHud(ConfigStore configs) {
        this.configs = configs;
    }

    public void show(ComboStatus status) {
        current = status;
        shownAt = System.nanoTime();
    }

    public void extract(GuiGraphicsExtractor g) {
        if (current == null || !configs.get().showStatus) {
            return;
        }
        float age = (System.nanoTime() - shownAt) / 1_000_000_000F;
        float alpha = Math.min(1F, (VISIBLE_SECONDS - age) / FADE_SECONDS);
        if (alpha <= 0.05F) {
            current = null;
            return;
        }

        Font font = Minecraft.getInstance().font;
        Component text = Component.translatable(current.translationKey());
        int accent = switch (current.kind()) {
            case PROGRESS -> Theme.NEON;
            case SUCCESS -> Theme.SUCCESS;
            case ERROR -> Theme.ERROR;
        };
        int boxWidth = font.width(text) + 16;
        int x = (g.guiWidth() - boxWidth) / 2;
        int y = g.guiHeight() - BOTTOM_OFFSET;
        Theme.box(g, x, y, boxWidth, 15,
                Colors.withAlpha(Theme.PANEL_BOTTOM, alpha * 0.85F), Colors.withAlpha(accent, alpha * 0.6F));
        g.text(font, text, x + 8, y + 4, Colors.withAlpha(accent, alpha), false);
    }
}
