package com.nearbyinventory.storage;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;

/**
 * {@link ItemSource} over a vanilla {@link Container}. Used for storage that
 * has no position-based handler: the player's ender chest inventory, chested
 * horses (their cargo container is zero-indexed, saddle and armor are
 * equipment slots), and Fabric entity containers.
 *
 * @param firstSlot first slot that participates; earlier slots are equipment
 */
public record ContainerItemSource(Container container, int firstSlot) implements ItemSource {
        public static ContainerItemSource of(Container container) {
                return new ContainerItemSource(container, 0);
        }

        @Override
        public void fill(StackedItemContents contents) {
                for (int slot = firstSlot; slot < container.getContainerSize(); slot++) {
                        contents.accountSimpleStack(container.getItem(slot));
                }
        }

        @Override
        public ItemStack extract(ItemStack like, int maxAmount) {
                for (int slot = firstSlot; slot < container.getContainerSize(); slot++) {
                        ItemStack inSlot = container.getItem(slot);
                        if (ItemSource.matchesForCrafting(inSlot, like)) {
                                return container.removeItem(slot, Math.min(maxAmount, inSlot.getCount()));
                        }
                }
                return ItemStack.EMPTY;
        }

        @Override
        public boolean containsSameItem(ItemStack like) {
                for (int slot = firstSlot; slot < container.getContainerSize(); slot++) {
                        if (ItemStack.isSameItem(container.getItem(slot), like)) {
                                return true;
                        }
                }
                return false;
        }

        @Override
        public ItemStack insert(ItemStack stack) {
                for (int slot = firstSlot; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
                        mergeIntoSlot(slot, stack);
                }
                if (!stack.isEmpty()) {
                        for (int slot = firstSlot; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
                                placeInEmptySlot(slot, stack);
                        }
                }
                container.setChanged();
                return stack;
        }

        private void mergeIntoSlot(int slot, ItemStack stack) {
                ItemStack inSlot = container.getItem(slot);
                if (!ItemStack.isSameItemSameComponents(inSlot, stack)) {
                        return;
                }
                int space = container.getMaxStackSize(inSlot) - inSlot.getCount();
                int moved = Math.min(space, stack.getCount());
                if (moved > 0) {
                        inSlot.grow(moved);
                        stack.shrink(moved);
                }
        }

        private void placeInEmptySlot(int slot, ItemStack stack) {
                if (container.getItem(slot).isEmpty() && container.canPlaceItem(slot, stack)) {
                        int moved = Math.min(container.getMaxStackSize(stack), stack.getCount());
                        container.setItem(slot, stack.split(moved));
                }
        }
}
