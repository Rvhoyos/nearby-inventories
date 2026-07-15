package com.nearbyinventory.crafting;

import com.nearbyinventory.storage.ItemSource;
import com.nearbyinventory.storage.NearbyStorageScanner;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;

/**
 * Per-menu crafting state, attached to the crafting menus via
 * {@link NearbySessionHolder}. Sources are rescanned on every availability
 * fill (each recipe book click starts with one) and reused by the extraction
 * that follows within the same click, so a click always works against fresh
 * storage.
 */
public final class NearbyCraftingSession {
        private List<ItemSource> sources = List.of();

        public void refresh(ServerLevel level, BlockPos anchor, ServerPlayer player) {
                this.sources = NearbyStorageScanner.scan(level, anchor, player);
        }

        public void fill(StackedContents contents) {
                for (ItemSource source : sources) {
                        source.fill(contents);
                }
        }

        public ItemStack extract(ItemStack like, int maxAmount) {
                for (ItemSource source : sources) {
                        ItemStack extracted = source.extract(like, maxAmount);
                        if (!extracted.isEmpty()) {
                                return extracted;
                        }
                }
                return ItemStack.EMPTY;
        }
}
