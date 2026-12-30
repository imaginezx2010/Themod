package dev.thamod;

import dev.thamod.config.ConfigStore;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entrypoint. Holds shared state and touches no client classes. */
public final class ThaMod implements ModInitializer {
    public static final String MOD_ID = "thamod";
    public static final Logger LOGGER = LoggerFactory.getLogger("Tha Mod");

    private static ConfigStore configStore;

    @Override
    public void onInitialize() {
        config();
        LOGGER.info("Tha Mod is ready");
    }

    /** The settings store, loaded on first use. */
    public static synchronized ConfigStore config() {
        if (configStore == null) {
            configStore = new ConfigStore(
                    FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json"));
            configStore.load();
        }
        return configStore;
    }
}
