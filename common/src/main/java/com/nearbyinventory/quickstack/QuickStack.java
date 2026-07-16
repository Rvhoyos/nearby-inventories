package com.nearbyinventory.quickstack;

import com.nearbyinventory.storage.ItemSource;
import com.nearbyinventory.storage.NearbyStorageScanner;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Dumps the player's main inventory into nearby storage that already holds
 * the same item type, Terraria quick-stack style. The hotbar, armor, and
 * offhand are never touched. Targets are exactly the crafting sources: the
 * same scanner, radius, and deny tags.
 */
public final class QuickStack {
        private QuickStack() {
        }

        /**
         * Returns the number of items moved into nearby storage.
         */
        public static int dumpInventory(ServerPlayer player) {
                List<ItemSource> sources = NearbyStorageScanner.scan(player.level(), player.blockPosition(), player);
                Inventory inventory = player.getInventory();
                int dumped = 0;
                for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
                        if (Inventory.isHotbarSlot(slot) || inventory.getNonEquipmentItems().get(slot).isEmpty()) {
                                continue;
                        }
                        dumped += dumpSlot(inventory, slot, sources);
                }
                return dumped;
        }

        private static int dumpSlot(Inventory inventory, int slot, List<ItemSource> sources) {
                ItemStack stack = inventory.getNonEquipmentItems().get(slot);
                int before = stack.getCount();
                ItemStack remainder = insertWhereContained(sources, stack.copy());
                inventory.setItem(slot, remainder);
                return before - remainder.getCount();
        }

        private static ItemStack insertWhereContained(List<ItemSource> sources, ItemStack stack) {
                for (ItemSource source : sources) {
                        if (stack.isEmpty()) {
                                break;
                        }
                        if (source.containsSameItem(stack)) {
                                stack = source.insert(stack);
                        }
                }
                return stack;
        }
}
