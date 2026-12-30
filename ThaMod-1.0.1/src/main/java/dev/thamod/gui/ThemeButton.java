package dev.thamod.gui;

import dev.thamod.util.Colors;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** A button whose label and highlight can change. */
final class ThemeButton extends ThemeWidget {
    private final Supplier<Component> label;
    private final BooleanSupplier selected;

    ThemeButton(int x, int y, int width, int height, Supplier<Component> label,
                BooleanSupplier selected, Runnable action) {
        super(x, y, width, height, label.get(), action);
        this.label = label;
        this.selected = selected;
    }

    @Override
    protected void draw(GuiGraphicsExtractor g, float seconds) {
        setMessage(label.get());
        boolean on = selected.getAsBoolean();
        int fill = on ? Theme.DEEP : Colors.mix(Theme.SUNK, Theme.DEEP, hover * 0.35F);
        int border = on ? Theme.NEON : Colors.mix(Theme.LINE, Theme.NEON, hover);
        Theme.box(g, getX(), getY(), getWidth(), getHeight(), fill, border);

        Font font = Minecraft.getInstance().font;
        int textX = getX() + (getWidth() - font.width(getMessage())) / 2;
        int textY = getY() + (getHeight() - font.lineHeight) / 2 + 1;
        g.text(font, getMessage(), textX, textY, Theme.TEXT, false);
    }
}
