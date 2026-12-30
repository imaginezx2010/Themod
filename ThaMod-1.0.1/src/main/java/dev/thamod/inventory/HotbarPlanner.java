package dev.thamod.inventory;

/** Decides which hotbar slots the combo uses. Has no Minecraft code, so it can be unit tested. */
public final class HotbarPlanner {
    public static final int HOTBAR_SIZE = 9;

    private HotbarPlanner() {
    }

    public record Plan(int pearlSlot, int windSlot) {
    }

    /**
     * Items already in the hotbar stay where they are. Others get an empty slot, or
     * a borrowed one if the hotbar is full. The held slot is never used for a move.
     */
    public static Plan plan(int pearl, int wind, int heldSlot, boolean[] empty) {
        boolean[] reserved = new boolean[HOTBAR_SIZE];
        reserved[heldSlot] = true;
        if (pearl < HOTBAR_SIZE) {
            reserved[pearl] = true;
        }
        if (wind < HOTBAR_SIZE) {
            reserved[wind] = true;
        }
        int pearlSlot = pearl < HOTBAR_SIZE ? pearl : claim(empty, reserved);
        int windSlot = wind < HOTBAR_SIZE ? wind : claim(empty, reserved);
        return new Plan(pearlSlot, windSlot);
    }

    private static int claim(boolean[] empty, boolean[] reserved) {
        int choice = -1;
        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            if (reserved[slot]) {
                continue;
            }
            choice = slot;
            if (empty[slot]) {
                break;
            }
        }
        if (choice < 0) {
            throw new IllegalStateException("No hotbar slot is available");
        }
        reserved[choice] = true;
        return choice;
    }
}
