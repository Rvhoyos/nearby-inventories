package com.nearbyinventory.fabric;

import com.nearbyinventory.platform.Platform;
import com.nearbyinventory.storage.ContainerItemSource;
import com.nearbyinventory.storage.ItemSource;
import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;

/**
 * Fabric platform services. Block storage resolves through the Transfer API,
 * which wraps every vanilla container (double chests merged) and is the API
 * Fabric storage mods implement. Fabric has no standard entity storage API,
 * so entities fall back to the vanilla {@link Container} interface, which the
 * vanilla container entities (chest boat, container minecarts) implement.
 */
public final class FabricPlatform implements Platform {
        @Override
        public Optional<ItemSource> itemSourceAt(ServerLevel level, BlockPos pos) {
                Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, null);
                return Optional.ofNullable(storage)
                        .filter(Storage::supportsExtraction)
                        .map(TransferItemSource::new);
        }

        @Override
        public Optional<ItemSource> itemSourceFor(Entity entity) {
                return entity instanceof Container container
                        ? Optional.of(ContainerItemSource.of(container))
                        : Optional.empty();
        }

        @Override
        public Path configDir() {
                return FabricLoader.getInstance().getConfigDir();
        }
}
