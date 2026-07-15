package com.nearbyinventory.neoforge;

import com.nearbyinventory.storage.ItemSource;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * {@link ItemSource} over a NeoForge item handler. Slots that refuse
 * extraction return an empty stack from {@code extractItem} and are skipped.
 */
public record ItemHandlerItemSource(IItemHandler handler) implements ItemSource {
        @Override
        public void fill(StackedContents contents) {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                        contents.accountSimpleStack(handler.getStackInSlot(slot));
                }
        }

        @Override
        public ItemStack extract(ItemStack like, int maxAmount) {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                        if (!ItemSource.matchesForCrafting(handler.getStackInSlot(slot), like)) {
                                continue;
                        }
                        ItemStack extracted = handler.extractItem(slot, maxAmount, false);
                        if (!extracted.isEmpty()) {
                                return extracted;
                        }
                }
                return ItemStack.EMPTY;
        }

        @Override
        public boolean containsSameItem(ItemStack like) {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                        if (ItemStack.isSameItem(handler.getStackInSlot(slot), like)) {
                                return true;
                        }
                }
                return false;
        }

        @Override
        public ItemStack insert(ItemStack stack) {
                return ItemHandlerHelper.insertItemStacked(handler, stack, false);
        }
}
