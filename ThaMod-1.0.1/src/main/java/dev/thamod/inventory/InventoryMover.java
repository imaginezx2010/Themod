package dev.thamod.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

/**
 * Moves items with the vanilla hotbar swap, the same as pressing 1-9 over a slot.
 * A swap exchanges two stacks, so it cannot delete, copy or overwrite an item.
 */
public final class InventoryMover {
    private InventoryMover() {
    }

    /** A finished move, with a copy of the stack that was displaced. */
    public record Move(int inventorySlot, int hotbarSlot, ItemStack displaced) {
    }

    /** Returns null if the inventory cannot be changed right now. */
    public static Move toHotbar(Minecraft client, LocalPlayer player, int inventorySlot, int hotbarSlot) {
        if (!canMove(client, player)) {
            return null;
        }
        ItemStack displaced = player.getInventory().getItem(hotbarSlot).copy();
        swap(client, player, inventorySlot, hotbarSlot);
        return new Move(inventorySlot, hotbarSlot, displaced);
    }

    /** Swaps a borrowed item back, but only if it is still where it was put. */
    public static void giveBack(Minecraft client, LocalPlayer player, Move move) {
        if (move.displaced().isEmpty() || !canMove(client, player)) {
            return;
        }
        Inventory inventory = player.getInventory();
        if (ItemStack.isSameItemSameComponents(inventory.getItem(move.inventorySlot()), move.displaced())) {
            swap(client, player, move.inventorySlot(), move.hotbarSlot());
        }
    }

    private static boolean canMove(Minecraft client, LocalPlayer player) {
        return client.gameMode != null
                && player.isAlive()
                && player.containerMenu == player.inventoryMenu
                && player.containerMenu.getCarried().isEmpty();
    }

    /** Slots 9-35 have the same number in the inventory and in the player's menu. */
    private static void swap(Minecraft client, LocalPlayer player, int inventorySlot, int hotbarSlot) {
        client.gameMode.handleContainerInput(
                player.inventoryMenu.containerId, inventorySlot, hotbarSlot, ContainerInput.SWAP, player);
    }
}
