package com.nearbyinventory.mixin;

import com.nearbyinventory.crafting.NearbyCrafting;
import net.minecraft.core.Holder;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sources grid ingredients from nearby storage when the player inventory has
 * none. Vanilla {@code moveItemToGrid} returns -1 without touching the slot
 * in that case, so the fallback extracts into the slot and reports the
 * remaining amount exactly as a successful vanilla move would; vanilla's own
 * placement loop then re-enters until nothing remains. Only placements
 * published by the crafting menu mixin participate; furnace recipe books
 * never publish a session and are untouched.
 */
@Mixin(ServerPlaceRecipe.class)
public abstract class ServerPlaceRecipeMixin {
        @Inject(method = "moveItemToGrid", at = @At("RETURN"), cancellable = true)
        private void nearbyInventory$moveFromNearby(Slot targetSlot, Holder<Item> item, int count, CallbackInfoReturnable<Integer> cir) {
                if (cir.getReturnValueI() != -1) {
                        return;
                }
                NearbyCrafting.currentPlacement().ifPresent(session -> {
                        ItemStack wanted = targetSlot.getItem().isEmpty() ? new ItemStack(item) : targetSlot.getItem();
                        int moved = NearbyCrafting.moveToGrid(session, targetSlot, wanted, count);
                        if (moved > 0) {
                                cir.setReturnValue(count - moved);
                        }
                });
        }
}
