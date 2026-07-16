package com.nearbyinventory.storage;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;

/**
 * A readable and extractable view over one nearby storage. The single
 * abstraction the crafting integration works against; loader modules adapt
 * their item storage APIs to it.
 */
public interface ItemSource {
        /**
         * Accounts this source's contents into the given recipe availability
         * bag, with the same per-stack semantics vanilla uses for the player
         * inventory ({@code StackedItemContents.accountSimpleStack}).
         */
        void fill(StackedItemContents contents);

        /**
         * Extracts up to {@code maxAmount} items matching {@code like} from
         * this source, or {@link ItemStack#EMPTY} when it holds none. May
         * return fewer than requested; callers loop.
         */
        ItemStack extract(ItemStack like, int maxAmount);

        /**
         * Whether this source already holds at least one item of the same
         * type as {@code like}, ignoring components. Quick stacking only
         * targets sources where this holds.
         */
        boolean containsSameItem(ItemStack like);

        /**
         * Inserts as much of the given stack as fits and returns the
         * remainder, {@link ItemStack#EMPTY} when everything fit. The passed
         * stack must not be used afterwards.
         */
        ItemStack insert(ItemStack stack);

        /**
         * Whether a stack qualifies for automatic crafting, mirroring the
         * filter vanilla applies to the player inventory
         * ({@code Inventory.isUsableForCrafting}): not damaged, not
         * enchanted, not renamed.
         */
        static boolean isSimple(ItemStack stack) {
                return !stack.isDamaged() && !stack.isEnchanted() && !stack.has(DataComponents.CUSTOM_NAME);
        }

        /**
         * Whether a stored stack may be extracted for the wanted stack,
         * mirroring {@code Inventory.findSlotMatchingCraftingIngredient}:
         * same item and components, and {@link #isSimple}.
         */
        static boolean matchesForCrafting(ItemStack candidate, ItemStack like) {
                return !candidate.isEmpty() && ItemStack.isSameItemSameComponents(candidate, like) && isSimple(candidate);
        }
}
