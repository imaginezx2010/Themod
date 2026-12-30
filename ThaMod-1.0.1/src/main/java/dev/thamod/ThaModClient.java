package dev.thamod;

import dev.thamod.combo.ComboController;
import dev.thamod.gui.StatusHud;
import dev.thamod.keybind.ModKeybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

/** Client entrypoint. Connects key binds, the combo and the HUD. */
public final class ThaModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        StatusHud hud = new StatusHud(ThaMod.config());
        ComboController combo = new ComboController(ThaMod.config(), hud::show);
        ModKeybinds keybinds = new ModKeybinds(combo);

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(ThaMod.MOD_ID, "status"),
                (graphics, deltaTracker) -> hud.extract(graphics));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            combo.tick(client);
            keybinds.tick(client);
        });
    }
}
