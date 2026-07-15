package com.nearbyinventory;

import com.nearbyinventory.config.NearbyInventoryConfig;
import com.nearbyinventory.platform.Services;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint for the Nearby Inventories mod, called by the Fabric and
 * NeoForge loader entrypoints. Holds the mod id, logger, and configuration.
 */
public final class NearbyInventory {
        public static final String MOD_ID = "nearby_inventory";
        public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

        private static NearbyInventoryConfig config = NearbyInventoryConfig.defaults();

        private NearbyInventory() {
        }

        public static void init() {
                config = NearbyInventoryConfig.load(Services.PLATFORM.configDir());
        }

        public static NearbyInventoryConfig config() {
                return config;
        }

        /**
         * Applies the new radius immediately and persists it to the config
         * file. Called by the {@code /nearby} command.
         */
        public static void updateRadius(int radius) {
                config = new NearbyInventoryConfig(radius);
                config.save(Services.PLATFORM.configDir());
        }
}
