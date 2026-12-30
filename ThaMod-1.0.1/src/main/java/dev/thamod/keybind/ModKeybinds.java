package dev.thamod.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import dev.thamod.ThaMod;
import dev.thamod.combo.ComboController;
import dev.thamod.gui.ConfigScreen;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Registers the key binds and turns presses into actions. */
public final class ModKeybinds {
    private final ComboController combo;
    private final KeyMapping comboKey;
    private final KeyMapping settingsKey;
    private boolean comboHeld;

    public ModKeybinds(ComboController combo) {
        this.combo = combo;
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(ThaMod.MOD_ID, "main"));
        this.comboKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.thamod.combo", InputConstants.Type.KEYSYM, InputConstants.KEY_G, category));
        this.settingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.thamod.settings", InputConstants.Type.KEYSYM, InputConstants.KEY_K, category));
    }

    public void tick(Minecraft client) {
        // Always drain the queues, so a press made in a menu cannot fire later.
        boolean comboPressed = drain(comboKey);
        boolean settingsPressed = drain(settingsKey);
        boolean playing = client.player != null && client.gui.screen() == null;

        // Holding a key makes the system repeat it. Only the first press counts.
        if (comboPressed && !comboHeld && playing) {
            combo.trigger(client);
        }
        comboHeld = comboKey.isDown();

        if (settingsPressed && playing) {
            client.gui.setScreen(new ConfigScreen(ThaMod.config(), comboKey));
        }
    }

    private static boolean drain(KeyMapping key) {
        boolean pressed = false;
        while (key.consumeClick()) {
            pressed = true;
        }
        return pressed;
    }
}
