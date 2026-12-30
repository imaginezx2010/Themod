package dev.thamod.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;

/** Finds items. Slots 0-8 are the hotbar and 9-35 are the main inventory. */
public final class InventoryScanner {
    public static final int NOT_FOUND = -1;
    private static final int STORAGE_SIZE = 36;

    private InventoryScanner() {
    }

    /** The hotbar is always checked first. */
    public static int find(Inventory inventory, Item item, boolean includeMain) {
        int end = includeMain ? STORAGE_SIZE : HotbarPlanner.HOTBAR_SIZE;
        for (int slot = 0; slot < end; slot++) {
            if (inventory.getItem(slot).getItem() == item) {
                return slot;
            }
        }
        return NOT_FOUND;
    }

    public static boolean[] emptyHotbarSlots(Inventory inventory) {
        boolean[] empty = new boolean[HotbarPlanner.HOTBAR_SIZE];
        for (int slot = 0; slot < empty.length; slot++) {
            empty[slot] = inventory.getItem(slot).isEmpty();
        }
        return empty;
    }
}
