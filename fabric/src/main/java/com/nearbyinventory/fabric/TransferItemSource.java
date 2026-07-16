package com.nearbyinventory.fabric;

import com.nearbyinventory.storage.ItemSource;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;

/**
 * {@link ItemSource} over a Transfer API storage. Extraction matches by
 * variant: the wanted stack is component-default, so a matching variant is
 * inherently undamaged, unenchanted, and unnamed, the same filter vanilla
 * applies to the player inventory.
 */
public record TransferItemSource(Storage<ItemVariant> storage) implements ItemSource {
        @Override
        public void fill(StackedItemContents contents) {
                for (StorageView<ItemVariant> view : storage) {
                        if (view.isResourceBlank()) {
                                continue;
                        }
                        int count = (int) Math.min(view.getAmount(), Integer.MAX_VALUE);
                        contents.accountSimpleStack(view.getResource().toStack(count));
                }
        }

        @Override
        public ItemStack extract(ItemStack like, int maxAmount) {
                ItemVariant variant = ItemVariant.of(like);
                try (Transaction transaction = Transaction.openOuter()) {
                        long extracted = storage.extract(variant, maxAmount, transaction);
                        if (extracted == 0) {
                                return ItemStack.EMPTY;
                        }
                        transaction.commit();
                        return variant.toStack((int) extracted);
                }
        }

        @Override
        public boolean containsSameItem(ItemStack like) {
                for (StorageView<ItemVariant> view : storage) {
                        if (!view.isResourceBlank() && view.getResource().isOf(like.getItem())) {
                                return true;
                        }
                }
                return false;
        }

        @Override
        public ItemStack insert(ItemStack stack) {
                try (Transaction transaction = Transaction.openOuter()) {
                        long inserted = storage.insert(ItemVariant.of(stack), stack.getCount(), transaction);
                        transaction.commit();
                        stack.shrink((int) inserted);
                        return stack;
                }
        }
}
