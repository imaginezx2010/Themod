package dev.thamod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.thamod.config.ConfigStore;
import dev.thamod.config.ModConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigStoreTest {
    @TempDir
    Path folder;

    @Test
    void createsAFileWithDefaults() {
        ConfigStore store = new ConfigStore(folder.resolve("thamod.json"));
        store.load();
        assertTrue(Files.exists(folder.resolve("thamod.json")));
        assertEquals(ModConfig.DEFAULT_DELAY_MS, store.get().delayMs);
    }

    @Test
    void keepsSettingsAfterReloading() {
        ConfigStore store = new ConfigStore(folder.resolve("thamod.json"));
        store.get().setDelayMs(25);
        store.get().restoreSlot = false;
        store.save();

        ConfigStore reloaded = new ConfigStore(folder.resolve("thamod.json"));
        reloaded.load();
        assertEquals(25, reloaded.get().delayMs);
        assertFalse(reloaded.get().restoreSlot);
    }

    @Test
    void limitsTheDelay() throws IOException {
        Path file = folder.resolve("thamod.json");
        Files.writeString(file, "{\"delayMs\": 5000}");
        ConfigStore store = new ConfigStore(file);
        store.load();
        assertEquals(ModConfig.MAX_DELAY_MS, store.get().delayMs);
    }

    @Test
    void recoversFromADamagedFile() throws IOException {
        Path file = folder.resolve("thamod.json");
        Files.writeString(file, "{ not json");
        ConfigStore store = new ConfigStore(file);
        store.load();
        assertEquals(ModConfig.DEFAULT_DELAY_MS, store.get().delayMs);
    }
}
