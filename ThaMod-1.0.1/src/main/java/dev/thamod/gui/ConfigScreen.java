package dev.thamod.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.thamod.config.ConfigStore;
import dev.thamod.config.ModConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The Pearl + Wind Combo settings screen. */
public final class ConfigScreen extends Screen {
    private static final int PANEL_HEIGHT = 208;
    private static final int PADDING = 12;

    private final ConfigStore configs;
    private final KeyMapping comboKey;
    private boolean waitingForKey;
    private DelaySlider slider;
    private ItemStack pearlIcon;
    private ItemStack windIcon;
    private int left;
    private int top;
    private int panelWidth;

    public ConfigScreen(ConfigStore configs, KeyMapping comboKey) {
        super(Component.translatable("thamod.title"));
        this.configs = configs;
        this.comboKey = comboKey;
    }

    @Override
    protected void init() {
        // This screen is only opened in a world, so item data is loaded.
        pearlIcon = new ItemStack(Items.ENDER_PEARL);
        windIcon = new ItemStack(Items.WIND_CHARGE);

        panelWidth = Math.min(320, width - 16);
        left = (width - panelWidth) / 2;
        top = Math.max(6, (height - PANEL_HEIGHT) / 2);
        int x = left + PADDING;
        int inner = panelWidth - PADDING * 2;

        addRenderableWidget(new ThemeButton(x + inner - 110, top + 48, 110, 18,
                () -> waitingForKey
                        ? Component.translatable("thamod.setting.key.waiting")
                        : comboKey.getTranslatedKeyMessage(),
                () -> waitingForKey,
                () -> waitingForKey = true));

        slider = addRenderableWidget(new DelaySlider(x, top + 88, inner, 12, configs));

        int[] presets = ModConfig.presets();
        for (int i = 0; i < presets.length; i++) {
            int preset = presets[i];
            int start = x + i * (inner + 3) / presets.length;
            int end = x + (i + 1) * (inner + 3) / presets.length - 3;
            addRenderableWidget(new ThemeButton(start, top + 106, end - start, 15,
                    () -> Component.literal(Integer.toString(preset)),
                    () -> configs.get().delayMs == preset,
                    () -> {
                        configs.get().setDelayMs(preset);
                        slider.sync();
                    }));
        }

        int column = (inner - 6) / 2;
        int right = x + inner - column;
        addRenderableWidget(new ThemeToggle(x, top + 130, column, 18,
                Component.translatable("thamod.setting.enabled"),
                () -> configs.get().enabled,
                () -> configs.get().enabled = !configs.get().enabled));
        addRenderableWidget(new ThemeToggle(right, top + 130, column, 18,
                Component.translatable("thamod.setting.restore"),
                () -> configs.get().restoreSlot,
                () -> configs.get().restoreSlot = !configs.get().restoreSlot));
        addRenderableWidget(new ThemeToggle(x, top + 152, column, 18,
                Component.translatable("thamod.setting.scan"),
                () -> configs.get().scanInventory,
                () -> configs.get().scanInventory = !configs.get().scanInventory));
        addRenderableWidget(new ThemeToggle(right, top + 152, column, 18,
                Component.translatable("thamod.setting.status"),
                () -> configs.get().showStatus,
                () -> configs.get().showStatus = !configs.get().showStatus));

        addRenderableWidget(new ThemeButton(x, top + 180, 80, 18,
                () -> Component.translatable("thamod.button.reset"), () -> false, this::resetAll));
        addRenderableWidget(new ThemeButton(x + inner - 80, top + 180, 80, 18,
                () -> Component.translatable("thamod.button.done"), () -> false, this::onClose));
    }

    private void resetAll() {
        configs.reset();
        slider.sync();
        bind(comboKey.getDefaultKey());
    }

    private void bind(InputConstants.Key key) {
        comboKey.setKey(key);
        KeyMapping.resetMapping();
        minecraft.options.save();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractBackground(g, mouseX, mouseY, delta);
        Theme.panel(g, left, top, panelWidth, PANEL_HEIGHT);
        g.fill(left + 1, top + 39, left + panelWidth - 1, top + 40, Theme.LINE);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = left + PADDING;
        int right = left + panelWidth - PADDING;

        g.item(pearlIcon, x, top + 12);
        g.item(windIcon, x + 18, top + 12);
        g.text(font, title, x + 42, top + 10, Theme.TEXT, true);
        g.text(font, Component.translatable("thamod.tagline"), x + 42, top + 23, Theme.NEON, false);

        g.text(font, Component.translatable("thamod.setting.key"), x, top + 53, Theme.TEXT, false);
        g.text(font, Component.translatable("thamod.setting.delay"), x, top + 75, Theme.TEXT, false);
        Component delay = DelaySlider.label(configs.get().delayMs);
        g.text(font, delay, right - font.width(delay), top + 75, Theme.NEON, false);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waitingForKey) {
            waitingForKey = false;
            if (!event.isEscape()) {
                bind(InputConstants.getKey(event));
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (waitingForKey) {
            waitingForKey = false;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void removed() {
        configs.save();
    }
}
