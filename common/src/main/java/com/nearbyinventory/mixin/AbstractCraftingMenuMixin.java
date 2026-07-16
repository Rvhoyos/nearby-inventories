package com.nearbyinventory.mixin;

import com.nearbyinventory.crafting.NearbyCrafting;
import com.nearbyinventory.crafting.NearbyCraftingSession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds nearby storage to crafting recipe availability. The crafting table
 * anchors at the table position, the 2x2 inventory grid at the owning
 * player; other menus extending this base are left vanilla. Around recipe
 * placement the session is published so the placement hook can source
 * missing ingredients from the same scan.
 */
@Mixin(AbstractCraftingMenu.class)
public abstract class AbstractCraftingMenuMixin {
        @Shadow
        protected abstract Player owner();

        @Unique
        private final NearbyCraftingSession nearbyInventory$session = new NearbyCraftingSession();

        @Inject(method = "fillCraftSlotsStackedContents", at = @At("TAIL"))
        private void nearbyInventory$fillFromNearby(StackedItemContents stackedContents, CallbackInfo ci) {
                if ((Object) this instanceof CraftingMenu menu) {
                        NearbyCrafting.fillFromNearby(this.nearbyInventory$session, ((CraftingMenuAccessor) menu).nearbyInventory$access(), this.owner(), stackedContents);
                } else if ((Object) this instanceof InventoryMenu) {
                        NearbyCrafting.fillFromNearby(this.nearbyInventory$session, this.owner(), stackedContents);
                }
        }

        @Inject(method = "handlePlacement", at = @At("HEAD"))
        private void nearbyInventory$beginPlacement(CallbackInfoReturnable<?> cir) {
                NearbyCrafting.beginPlacement(this.nearbyInventory$session);
        }

        @Inject(method = "handlePlacement", at = @At("RETURN"))
        private void nearbyInventory$endPlacement(CallbackInfoReturnable<?> cir) {
                NearbyCrafting.endPlacement();
        }
}
