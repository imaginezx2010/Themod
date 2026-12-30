package dev.thamod.inventory;

import net.minecraft.client.player.LocalPlayer;

/** Changes the selected hotbar slot. */
public final class HotbarSwitcher {
    private HotbarSwitcher() {
    }

    /** Minecraft sends the change with the next item use or tick. */
    public static void select(LocalPlayer player, int slot) {
        if (slot < 0 || slot >= HotbarPlanner.HOTBAR_SIZE) {
            throw new IllegalArgumentException("Not a hotbar slot: " + slot);
        }
        if (player.getInventory().getSelectedSlot() != slot) {
            player.getInventory().setSelectedSlot(slot);
        }
    }
}
