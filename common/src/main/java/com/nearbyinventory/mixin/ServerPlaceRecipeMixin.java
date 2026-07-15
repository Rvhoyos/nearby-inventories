package com.nearbyinventory.mixin;

import com.nearbyinventory.crafting.NearbyCrafting;
import com.nearbyinventory.crafting.NearbySessionHolder;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sources grid ingredients from nearby storage when the player inventory has
 * none. Vanilla {@code moveItemToGrid} returns -1 without touching the slot
 * in that case, so the fallback extracts into the slot and reports the
 * remaining amount exactly as a successful vanilla move would. Only menus
 * holding a nearby session participate; furnace recipe books are untouched.
 */
@Mixin(ServerPlaceRecipe.class)
public abstract class ServerPlaceRecipeMixin<I extends RecipeInput, R extends Recipe<I>> {
        @Shadow
        protected RecipeBookMenu<I, R> menu;

        @Inject(method = "moveItemToGrid", at = @At("RETURN"), cancellable = true)
        private void nearbyInventory$moveFromNearby(Slot slot, ItemStack stack, int maxAmount, CallbackInfoReturnable<Integer> cir) {
                if (cir.getReturnValueI() != -1 || !(this.menu instanceof NearbySessionHolder holder)) {
                        return;
                }
                int moved = NearbyCrafting.moveToGrid(holder.nearbyInventory$session(), slot, stack, maxAmount);
                if (moved > 0) {
                        cir.setReturnValue(maxAmount - moved);
                }
        }
}
