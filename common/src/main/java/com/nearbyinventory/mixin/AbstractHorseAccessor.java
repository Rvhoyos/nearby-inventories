package com.nearbyinventory.mixin;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the protected horse inventory so chested donkeys, llamas, and mules
 * can act as storage sources.
 */
@Mixin(AbstractHorse.class)
public interface AbstractHorseAccessor {
        @Accessor("inventory")
        SimpleContainer nearbyInventory$inventory();
}
