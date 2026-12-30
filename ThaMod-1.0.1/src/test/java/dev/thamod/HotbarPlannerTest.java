package dev.thamod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import dev.thamod.inventory.HotbarPlanner;
import org.junit.jupiter.api.Test;

class HotbarPlannerTest {
    private static final boolean[] FULL = new boolean[HotbarPlanner.HOTBAR_SIZE];

    @Test
    void keepsItemsThatAreAlreadyInTheHotbar() {
        assertEquals(new HotbarPlanner.Plan(3, 4), HotbarPlanner.plan(3, 4, 0, FULL));
    }

    @Test
    void usesAnEmptySlotFirst() {
        boolean[] empty = new boolean[HotbarPlanner.HOTBAR_SIZE];
        empty[6] = true;
        assertEquals(new HotbarPlanner.Plan(3, 6), HotbarPlanner.plan(3, 20, 0, empty));
    }

    @Test
    void neverUsesTheHeldSlotOrTheSameSlotTwice() {
        for (int held = 0; held < HotbarPlanner.HOTBAR_SIZE; held++) {
            HotbarPlanner.Plan plan = HotbarPlanner.plan(12, 30, held, FULL);
            assertNotEquals(held, plan.pearlSlot());
            assertNotEquals(held, plan.windSlot());
            assertNotEquals(plan.pearlSlot(), plan.windSlot());
        }
    }

    @Test
    void doesNotMoveAnItemOverTheOtherComboItem() {
        assertNotEquals(8, HotbarPlanner.plan(15, 8, 0, FULL).pearlSlot());
    }
}
