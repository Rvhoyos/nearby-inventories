package com.nearbyinventory.platform;

import com.nearbyinventory.storage.ItemSource;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * Loader-specific services, resolved once via {@link Services}. Each loader
 * module provides an implementation registered through
 * {@code META-INF/services}.
 */
public interface Platform {
        /**
         * Adapts the item storage at the given position to an
         * {@link ItemSource}, using the loader's canonical item storage API
         * (Fabric Transfer API, NeoForge item handler capability) so modded
         * storage is covered. Empty when the position exposes no storage.
         */
        Optional<ItemSource> itemSourceAt(ServerLevel level, BlockPos pos);

        /**
         * Adapts the given entity's item storage to an {@link ItemSource}.
         * Empty when the entity exposes no storage.
         */
        Optional<ItemSource> itemSourceFor(Entity entity);

        Path configDir();
}
