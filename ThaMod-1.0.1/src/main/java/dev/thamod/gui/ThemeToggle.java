package dev.thamod.gui;

import dev.thamod.util.Colors;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** An on/off setting with a sliding switch. */
final class ThemeToggle extends ThemeWidget {
    private static final int SWITCH_WIDTH = 18;

    private final Component name;
    private final BooleanSupplier value;
    private float position;

    ThemeToggle(int x, int y, int width, int height, Component name, BooleanSupplier value, Runnable flip) {
        super(x, y, width, height, name, flip);
        this.name = name;
        this.value = value;
        this.position = value.getAsBoolean() ? 1F : 0F;
    }

    @Override
    protected void draw(GuiGraphicsExtractor g, float seconds) {
        boolean on = value.getAsBoolean();
        position = Theme.approach(position, on, seconds);
        setMessage(CommonComponents.optionStatus(name, on));

        Theme.box(g, getX(), getY(), getWidth(), getHeight(), Theme.SUNK,
                Colors.mix(Theme.LINE, Theme.NEON, hover));

        Font font = Minecraft.getInstance().font;
        g.text(font, name, getX() + 6, getY() + (getHeight() - font.lineHeight) / 2 + 1, Theme.TEXT, false);

        int trackX = getX() + getWidth() - SWITCH_WIDTH - 5;
        int trackY = getY() + (getHeight() - 8) / 2;
        g.fill(trackX, trackY, trackX + SWITCH_WIDTH, trackY + 8, Colors.mix(Theme.LINE, Theme.DEEP, position));
        int knobX = trackX + 1 + Math.round(position * (SWITCH_WIDTH - 8));
        g.fill(knobX, trackY + 1, knobX + 6, trackY + 7, Colors.mix(Theme.DIM, 0xFFFFFFFF, position));
    }
}
