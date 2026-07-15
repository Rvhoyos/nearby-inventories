package com.nearbyinventory.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.nearbyinventory.NearbyInventory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.util.Mth;

/**
 * Mod configuration, stored as JSON in the loader's config directory.
 *
 * @param radius distance in blocks around the crafting anchor (the crafting
 *               table, or the player for the inventory grid) in which storage
 *               is sourced
 */
public record NearbyInventoryConfig(int radius) {
        public static final int MIN_RADIUS = 1;
        public static final int MAX_RADIUS = 64;
        private static final String FILE_NAME = NearbyInventory.MOD_ID + ".json";
        private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
        private static final int DEFAULT_RADIUS = 8;

        public static NearbyInventoryConfig defaults() {
                return new NearbyInventoryConfig(DEFAULT_RADIUS);
        }

        /**
         * Reads the config file, creating it with defaults when absent. An
         * unreadable file is reported and replaced by defaults in memory so a
         * broken config never takes the game down.
         */
        public static NearbyInventoryConfig load(Path configDir) {
                Path file = configDir.resolve(FILE_NAME);
                if (Files.notExists(file)) {
                        NearbyInventoryConfig config = defaults();
                        config.save(configDir);
                        return config;
                }
                try {
                        NearbyInventoryConfig config = GSON.fromJson(Files.readString(file), NearbyInventoryConfig.class);
                        return config == null ? defaults() : config.sanitized();
                } catch (IOException | JsonParseException e) {
                        NearbyInventory.LOGGER.error("Could not read config {}, using defaults", file, e);
                        return defaults();
                }
        }

        /**
         * Writes this config to the config directory, overwriting the
         * existing file.
         */
        public void save(Path configDir) {
                Path file = configDir.resolve(FILE_NAME);
                try {
                        Files.writeString(file, GSON.toJson(this));
                } catch (IOException e) {
                        NearbyInventory.LOGGER.error("Could not write config {}", file, e);
                }
        }

        private NearbyInventoryConfig sanitized() {
                return new NearbyInventoryConfig(Mth.clamp(radius, MIN_RADIUS, MAX_RADIUS));
        }
}
