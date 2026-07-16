package com.nearbyinventory.mixin;

import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the crafting table's level access so the availability fill can
 * anchor the storage scan at the table position.
 */
@Mixin(CraftingMenu.class)
public interface CraftingMenuAccessor {
        @Accessor("access")
        ContainerLevelAccess nearbyInventory$access();
}
