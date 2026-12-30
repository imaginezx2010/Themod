package dev.thamod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads and saves the settings file. */
public final class ConfigStore {
    private static final Logger LOGGER = LoggerFactory.getLogger("Tha Mod Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private ModConfig config = new ModConfig();

    public ConfigStore(Path file) {
        this.file = file;
    }

    public ModConfig get() {
        return config;
    }

    /** A missing or damaged file falls back to the defaults. */
    public void load() {
        if (!Files.exists(file)) {
            save();
            return;
        }
        try {
            ModConfig loaded = GSON.fromJson(Files.readString(file), ModConfig.class);
            config = loaded == null ? new ModConfig() : loaded;
            config.setDelayMs(config.delayMs);
        } catch (IOException | JsonParseException error) {
            LOGGER.warn("Could not read {}. Using default settings.", file, error);
            config = new ModConfig();
        }
    }

    public void reset() {
        config = new ModConfig();
        save();
    }

    /** Writes a temporary file first, so a crash cannot leave half a file. */
    public void save() {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(config));
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException error) {
            LOGGER.error("Could not save {}", file, error);
        }
    }
}
