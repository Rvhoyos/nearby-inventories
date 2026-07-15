package com.nearbyinventory.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import com.nearbyinventory.NearbyInventory;
import com.nearbyinventory.config.RadiusCommand;
import com.nearbyinventory.quickstack.QuickStackCommand;

public final class NearbyInventoryFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // Run our common setup.
        NearbyInventory.init();
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {
                    QuickStackCommand.register(dispatcher);
                    RadiusCommand.register(dispatcher);
                });
    }
}
