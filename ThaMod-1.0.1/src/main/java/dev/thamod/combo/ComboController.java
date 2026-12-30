package dev.thamod.combo;

import dev.thamod.ThaMod;
import dev.thamod.config.ConfigStore;
import dev.thamod.config.ModConfig;
import dev.thamod.inventory.HotbarPlanner;
import dev.thamod.inventory.HotbarSwitcher;
import dev.thamod.inventory.InventoryMover;
import dev.thamod.inventory.InventoryScanner;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Runs Ender Pearl, Wind Charge, restore slot.
 * All methods run on the client thread. Only one session exists at a time.
 */
public final class ComboController {
    private static final long TIMEOUT_NANOS = 1_000_000_000L;

    private final ConfigStore configs;
    private final Consumer<ComboStatus> status;
    private final ComboScheduler scheduler = new ComboScheduler();
    private Session session;

    public ComboController(ConfigStore configs, Consumer<ComboStatus> status) {
        this.configs = configs;
        this.status = status;
    }

    /** Starts a combo. Does nothing if one is already running. */
    public void trigger(Minecraft client) {
        ModConfig config = configs.get();
        if (session != null || !config.enabled || !canAct(client)) {
            return;
        }
        status.accept(ComboStatus.SEARCHING);
        LocalPlayer player = client.player;
        Inventory inventory = player.getInventory();

        // Check both items first, so a Pearl is never wasted on half a combo.
        int pearl = InventoryScanner.find(inventory, Items.ENDER_PEARL, config.scanInventory);
        if (pearl == InventoryScanner.NOT_FOUND) {
            status.accept(ComboStatus.PEARL_MISSING);
            return;
        }
        int wind = InventoryScanner.find(inventory, Items.WIND_CHARGE, config.scanInventory);
        if (wind == InventoryScanner.NOT_FOUND) {
            status.accept(ComboStatus.WIND_MISSING);
            return;
        }
        if (player.getCooldowns().isOnCooldown(inventory.getItem(pearl))) {
            status.accept(ComboStatus.PEARL_COOLDOWN);
            return;
        }
        if (player.getCooldowns().isOnCooldown(inventory.getItem(wind))) {
            status.accept(ComboStatus.WIND_COOLDOWN);
            return;
        }

        Session started = new Session(player, inventory.getSelectedSlot(), config.delayMs, config.restoreSlot);
        session = started;
        guarded(client, started, () -> throwPearl(client, started, pearl, wind));
    }

    /** Recovers from death, disconnects, world changes and lost timers. */
    public void tick(Minecraft client) {
        Session current = session;
        if (current == null) {
            return;
        }
        if (client.player != current.player || client.level == null) {
            session = null;
        } else if (!current.player.isAlive() || System.nanoTime() - current.startedAt > TIMEOUT_NANOS) {
            finish(client, current, ComboStatus.INTERRUPTED, true);
        }
    }

    private void throwPearl(Minecraft client, Session current, int pearl, int wind) {
        Inventory inventory = current.player.getInventory();
        HotbarPlanner.Plan plan = HotbarPlanner.plan(
                pearl, wind, current.originalSlot, InventoryScanner.emptyHotbarSlots(inventory));

        // Move both items before the first throw, so nothing slows down the second.
        if (!prepare(client, current, pearl, plan.pearlSlot(), Items.ENDER_PEARL)
                || !prepare(client, current, wind, plan.windSlot(), Items.WIND_CHARGE)) {
            finish(client, current, ComboStatus.MOVE_FAILED, true);
            return;
        }

        select(current, plan.pearlSlot());
        status.accept(ComboStatus.PEARL_SELECTED);
        if (!ItemUser.use(client, current.player, Items.ENDER_PEARL)) {
            finish(client, current, ComboStatus.PEARL_FAILED, true);
            return;
        }
        status.accept(ComboStatus.PEARL_THROWN);
        scheduler.after(client, current.delayMs,
                () -> guarded(client, current, () -> throwWind(client, current, plan.windSlot())));
    }

    private void throwWind(Minecraft client, Session current, int plannedSlot) {
        if (!canAct(client) || client.player != current.player) {
            finish(client, current, ComboStatus.INTERRUPTED, true);
            return;
        }
        Inventory inventory = current.player.getInventory();
        int slot = plannedSlot;
        if (inventory.getItem(slot).getItem() != Items.WIND_CHARGE) {
            slot = InventoryScanner.find(inventory, Items.WIND_CHARGE, false);
        }
        if (slot == InventoryScanner.NOT_FOUND) {
            finish(client, current, ComboStatus.WIND_MISSING, true);
            return;
        }

        select(current, slot);
        status.accept(ComboStatus.WIND_SELECTED);
        if (!ItemUser.use(client, current.player, Items.WIND_CHARGE)) {
            finish(client, current, ComboStatus.WIND_FAILED, true);
            return;
        }
        status.accept(ComboStatus.WIND_THROWN);

        int restoreDelay = current.restoreSlot ? current.delayMs : 0;
        scheduler.after(client, restoreDelay, () -> guarded(client, current,
                () -> finish(client, current, ComboStatus.COMPLETED, current.restoreSlot)));
    }

    private boolean prepare(Minecraft client, Session current, int from, int hotbarSlot, Item item) {
        if (from == hotbarSlot) {
            return true;
        }
        InventoryMover.Move move = InventoryMover.toHotbar(client, current.player, from, hotbarSlot);
        if (move == null) {
            return false;
        }
        current.moves.push(move);
        return current.player.getInventory().getItem(hotbarSlot).getItem() == item;
    }

    private void select(Session current, int slot) {
        HotbarSwitcher.select(current.player, slot);
        current.activeSlot = slot;
    }

    /** Ends the session. The lock is released first, so an error cannot keep it. */
    private void finish(Minecraft client, Session current, ComboStatus result, boolean restore) {
        if (session != current) {
            return;
        }
        session = null;
        if (client.player == current.player) {
            // If the player picked another slot during the combo, keep their choice.
            if (restore && current.player.getInventory().getSelectedSlot() == current.activeSlot) {
                HotbarSwitcher.select(current.player, current.originalSlot);
            }
            while (!current.moves.isEmpty()) {
                InventoryMover.giveBack(client, current.player, current.moves.pop());
            }
        }
        status.accept(result);
    }

    private void guarded(Minecraft client, Session current, Runnable step) {
        if (session != current) {
            return;
        }
        try {
            step.run();
        } catch (RuntimeException error) {
            ThaMod.LOGGER.error("The combo stopped because of an error", error);
            finish(client, current, ComboStatus.INTERRUPTED, true);
        }
    }

    private static boolean canAct(Minecraft client) {
        LocalPlayer player = client.player;
        return player != null
                && client.level != null
                && client.gameMode != null
                && client.gui.screen() == null
                && player.isAlive()
                && !player.isSpectator()
                && !player.isUsingItem();
    }

    /** State of one running combo. */
    private static final class Session {
        final LocalPlayer player;
        final int originalSlot;
        final int delayMs;
        final boolean restoreSlot;
        final long startedAt = System.nanoTime();
        final java.util.ArrayDeque<InventoryMover.Move> moves = new java.util.ArrayDeque<>(2);
        int activeSlot;

        Session(LocalPlayer player, int originalSlot, int delayMs, boolean restoreSlot) {
            this.player = player;
            this.originalSlot = originalSlot;
            this.activeSlot = originalSlot;
            this.delayMs = delayMs;
            this.restoreSlot = restoreSlot;
        }
    }
}
