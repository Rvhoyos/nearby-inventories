package com.nearbyinventory.neoforge;

import com.nearbyinventory.platform.Platform;
import com.nearbyinventory.storage.ItemSource;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * NeoForge platform services, resolving storage through the item handler
 * capabilities, which cover every vanilla container (double chests merged),
 * the vanilla container entities, and modded storage. The scanner excludes
 * players; NeoForge exposes an item handler for them, and other players'
 * inventories must never be crafting sources.
 */
public final class NeoForgePlatform implements Platform {
        @Override
        public Optional<ItemSource> itemSourceAt(ServerLevel level, BlockPos pos) {
                ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, null);
                return Optional.ofNullable(handler).map(ItemHandlerItemSource::new);
        }

        @Override
        public Optional<ItemSource> itemSourceFor(Entity entity) {
                ResourceHandler<ItemResource> handler = entity.getCapability(Capabilities.Item.ENTITY);
                return Optional.ofNullable(handler).map(ItemHandlerItemSource::new);
        }

        @Override
        public Path configDir() {
                return FMLPaths.CONFIGDIR.get();
        }
}
