package dev.thamod.gui;

import dev.thamod.config.ConfigStore;
import dev.thamod.config.ModConfig;
import dev.thamod.util.Colors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** Slider for the throw delay, from 0 to 100 ms. */
final class DelaySlider extends AbstractSliderButton {
    private static final int HANDLE_WIDTH = 6;

    private final ConfigStore configs;

    DelaySlider(int x, int y, int width, int height, ConfigStore configs) {
        super(x, y, width, height, label(configs.get().delayMs), fraction(configs.get().delayMs));
        this.configs = configs;
    }

    static Component label(int delayMs) {
        return Component.translatable("thamod.setting.delay.value", delayMs);
    }

    private static double fraction(int delayMs) {
        return delayMs / (double) ModConfig.MAX_DELAY_MS;
    }

    /** Moves the handle after a preset or a reset. */
    void sync() {
        value = fraction(configs.get().delayMs);
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(label(configs.get().delayMs));
    }

    @Override
    protected void applyValue() {
        configs.get().setDelayMs((int) Math.round(value * ModConfig.MAX_DELAY_MS));
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int middle = getY() + getHeight() / 2;
        int handleX = getX() + (int) Math.round(value * (getWidth() - HANDLE_WIDTH));
        Theme.box(g, getX(), middle - 3, getWidth(), 6, Theme.SUNK, Theme.LINE);
        g.fill(getX() + 1, middle - 2, handleX + 1, middle + 2, Theme.DEEP);
        if (isHoveredOrFocused()) {
            Theme.outline(g, handleX - 1, getY() - 1, HANDLE_WIDTH + 2, getHeight() + 2,
                    Colors.withAlpha(Theme.NEON, 0.5F));
        }
        g.fill(handleX, getY(), handleX + HANDLE_WIDTH, getY() + getHeight(), Theme.NEON);
    }
}
