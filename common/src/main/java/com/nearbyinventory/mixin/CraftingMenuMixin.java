package com.nearbyinventory.mixin;

import com.nearbyinventory.crafting.NearbyCrafting;
import com.nearbyinventory.crafting.NearbyCraftingSession;
import com.nearbyinventory.crafting.NearbySessionHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds nearby storage to the crafting table's recipe availability, anchored
 * at the table position.
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin implements NearbySessionHolder {
        @Shadow
        @Final
        private ContainerLevelAccess access;

        @Shadow
        @Final
        private Player player;

        @Unique
        private final NearbyCraftingSession nearbyInventory$session = new NearbyCraftingSession();

        @Override
        public NearbyCraftingSession nearbyInventory$session() {
                return this.nearbyInventory$session;
        }

        @Inject(method = "fillCraftSlotsStackedContents", at = @At("TAIL"))
        private void nearbyInventory$fillFromNearby(StackedContents itemHelper, CallbackInfo ci) {
                NearbyCrafting.fillFromNearby(this.nearbyInventory$session, this.access, this.player, itemHelper);
        }
}
