package com.nearbyinventory.neoforge;

import com.nearbyinventory.storage.ItemSource;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * {@link ItemSource} over a NeoForge item resource handler. Extraction
 * matches by resource: the wanted stack is component-default, so a matching
 * resource is inherently undamaged, unenchanted, and unnamed, the same
 * filter vanilla applies to the player inventory.
 */
public record ItemHandlerItemSource(ResourceHandler<ItemResource> handler) implements ItemSource {
        @Override
        public void fill(StackedItemContents contents) {
                for (int index = 0; index < handler.size(); index++) {
                        ItemResource resource = handler.getResource(index);
                        if (!resource.isEmpty()) {
                                contents.accountSimpleStack(resource.toStack(handler.getAmountAsInt(index)));
                        }
                }
        }

        @Override
        public ItemStack extract(ItemStack like, int maxAmount) {
                ItemResource wanted = ItemResource.of(like);
                try (Transaction transaction = Transaction.openRoot()) {
                        int extracted = handler.extract(wanted, maxAmount, transaction);
                        if (extracted == 0) {
                                return ItemStack.EMPTY;
                        }
                        transaction.commit();
                        return wanted.toStack(extracted);
                }
        }

        @Override
        public boolean containsSameItem(ItemStack like) {
                for (int index = 0; index < handler.size(); index++) {
                        ItemResource resource = handler.getResource(index);
                        if (!resource.isEmpty() && resource.is(like.getItem())) {
                                return true;
                        }
                }
                return false;
        }

        @Override
        public ItemStack insert(ItemStack stack) {
                try (Transaction transaction = Transaction.openRoot()) {
                        int inserted = handler.insert(ItemResource.of(stack), stack.getCount(), transaction);
                        transaction.commit();
                        stack.shrink(inserted);
                        return stack;
                }
        }
}
