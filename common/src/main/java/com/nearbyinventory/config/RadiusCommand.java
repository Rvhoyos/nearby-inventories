package com.nearbyinventory.config;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.nearbyinventory.NearbyInventory;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * The {@code /nearby <blocks>} command. Operator-only: applies the new
 * radius immediately and persists it to the config file.
 */
public final class RadiusCommand {
        private static final String NAME = "nearby";
        private static final String ARG_BLOCKS = "blocks";

        private RadiusCommand() {
        }

        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
                dispatcher.register(Commands.literal(NAME)
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument(ARG_BLOCKS, IntegerArgumentType.integer(NearbyInventoryConfig.MIN_RADIUS, NearbyInventoryConfig.MAX_RADIUS))
                                .executes(context -> setRadius(context.getSource(), IntegerArgumentType.getInteger(context, ARG_BLOCKS)))));
        }

        private static int setRadius(CommandSourceStack source, int radius) {
                NearbyInventory.updateRadius(radius);
                source.sendSuccess(() -> Component.literal("Nearby inventory radius set to " + radius + " blocks"), true);
                return radius;
        }
}
