package dev.thamod.combo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;

/** Uses the held item through Minecraft's own item-use call. */
final class ItemUser {
    private ItemUser() {
    }

    /** Returns true only if the client accepted the use of the expected item. */
    static boolean use(Minecraft client, LocalPlayer player, Item expected) {
        if (client.gameMode == null || player.getMainHandItem().getItem() != expected) {
            return false;
        }
        // This also syncs the selected slot to the server before the use.
        InteractionResult result = client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        if (!(result instanceof InteractionResult.Success)) {
            return false;
        }
        player.swing(InteractionHand.MAIN_HAND);
        return true;
    }
}
