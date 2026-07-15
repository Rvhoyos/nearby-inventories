package com.nearbyinventory.storage;

import com.nearbyinventory.NearbyInventory;
import com.nearbyinventory.mixin.AbstractHorseAccessor;
import com.nearbyinventory.platform.Services;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

/**
 * Finds every storage within the configured radius of a crafting anchor and
 * adapts each one to an {@link ItemSource}.
 *
 * Blocks are found by iterating the block entity maps of the loaded chunks
 * touching the radius, then resolved through the platform's item storage API,
 * so modded storage qualifies without integration. Blocks in the
 * {@code #nearby_inventory:ignored} tag (machines, pipes, display blocks) are
 * skipped. Entities are found in the same radius: container entities resolve
 * through the platform, chested horses through their cargo inventory, and
 * entity types in {@code #nearby_inventory:ignored_entities} are skipped.
 * Players are never sources. An ender chest block in range contributes the
 * crafting player's own ender inventory, once.
 */
public final class NearbyStorageScanner {
        private static final TagKey<Block> IGNORED_BLOCKS =
                TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(NearbyInventory.MOD_ID, "ignored"));
        private static final TagKey<EntityType<?>> IGNORED_ENTITIES =
                TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(NearbyInventory.MOD_ID, "ignored_entities"));

        private NearbyStorageScanner() {
        }

        public static List<ItemSource> scan(ServerLevel level, BlockPos anchor, ServerPlayer player) {
                int radius = NearbyInventory.config().radius();
                List<ItemSource> sources = new ArrayList<>();
                scanBlocks(level, anchor, player, radius, sources);
                scanEntities(level, anchor, radius, sources);
                return List.copyOf(sources);
        }

        private static void scanBlocks(ServerLevel level, BlockPos anchor, ServerPlayer player, int radius, List<ItemSource> sources) {
                BoundingBox bounds = BoundingBox.fromCorners(anchor.offset(-radius, -radius, -radius), anchor.offset(radius, radius, radius));
                boolean enderChestSeen = false;
                for (BlockEntity blockEntity : blockEntitiesIn(level, bounds)) {
                        BlockState state = blockEntity.getBlockState();
                        if (state.is(Blocks.ENDER_CHEST)) {
                                if (!enderChestSeen) {
                                        enderChestSeen = true;
                                        sources.add(ContainerItemSource.of(player.getEnderChestInventory()));
                                }
                        } else if (!state.is(IGNORED_BLOCKS) && !isSecondaryChestHalf(state)) {
                                Services.PLATFORM.itemSourceAt(level, blockEntity.getBlockPos()).ifPresent(sources::add);
                        }
                }
        }

        private static List<BlockEntity> blockEntitiesIn(ServerLevel level, BoundingBox bounds) {
                List<BlockEntity> found = new ArrayList<>();
                int minChunkX = SectionPos.blockToSectionCoord(bounds.minX());
                int maxChunkX = SectionPos.blockToSectionCoord(bounds.maxX());
                int minChunkZ = SectionPos.blockToSectionCoord(bounds.minZ());
                int maxChunkZ = SectionPos.blockToSectionCoord(bounds.maxZ());
                for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                        for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                                if (chunk == null) {
                                        continue;
                                }
                                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                                        if (bounds.isInside(blockEntity.getBlockPos())) {
                                                found.add(blockEntity);
                                        }
                                }
                        }
                }
                return found;
        }

        /**
         * Both loaders resolve either half of a double chest to the same
         * merged container, so counting both halves would double the
         * contents. Every double chest has exactly one LEFT half; skip it.
         */
        private static boolean isSecondaryChestHalf(BlockState state) {
                return state.getBlock() instanceof ChestBlock && state.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.LEFT;
        }

        private static void scanEntities(ServerLevel level, BlockPos anchor, int radius, List<ItemSource> sources) {
                AABB bounds = new AABB(anchor).inflate(radius);
                for (Entity entity : level.getEntitiesOfClass(Entity.class, bounds, NearbyStorageScanner::qualifies)) {
                        sourceFor(entity).ifPresent(sources::add);
                }
        }

        private static boolean qualifies(Entity entity) {
                return !(entity instanceof Player) && entity.isAlive() && !entity.getType().is(IGNORED_ENTITIES);
        }

        private static Optional<ItemSource> sourceFor(Entity entity) {
                if (entity instanceof AbstractChestedHorse horse) {
                        return horse.hasChest()
                                ? Optional.of(new ContainerItemSource(((AbstractHorseAccessor) horse).nearbyInventory$inventory(), AbstractHorse.INV_BASE_COUNT))
                                : Optional.empty();
                }
                return Services.PLATFORM.itemSourceFor(entity);
        }
}
