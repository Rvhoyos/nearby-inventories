package com.nearbyinventory.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import com.nearbyinventory.NearbyInventory;
import com.nearbyinventory.config.RadiusCommand;
import com.nearbyinventory.quickstack.QuickStackCommand;

@Mod(NearbyInventory.MOD_ID)
public final class NearbyInventoryNeoForge {
    public NearbyInventoryNeoForge(IEventBus modEventBus) {
        // Run our common setup.
        NearbyInventory.init();
        NeoForge.EVENT_BUS.addListener(
                (RegisterCommandsEvent event) -> {
                    QuickStackCommand.register(event.getDispatcher());
                    RadiusCommand.register(event.getDispatcher());
                });
    }
}
