package dev.thamod.config;

/** The settings saved in config/thamod.json. */
public final class ModConfig {
    public static final int MIN_DELAY_MS = 0;
    public static final int MAX_DELAY_MS = 100;
    public static final int DEFAULT_DELAY_MS = 10;
    private static final int[] PRESETS = {0, 5, 10, 15, 25, 50, 75, 100};

    public boolean enabled = true;
    public int delayMs = DEFAULT_DELAY_MS;
    public boolean restoreSlot = true;
    public boolean scanInventory = true;
    public boolean showStatus = true;

    public static int[] presets() {
        return PRESETS.clone();
    }

    public void setDelayMs(int value) {
        delayMs = Math.max(MIN_DELAY_MS, Math.min(MAX_DELAY_MS, value));
    }
}
