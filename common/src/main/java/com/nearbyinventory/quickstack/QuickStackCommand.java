package com.nearbyinventory.quickstack;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nearbyinventory.NearbyInventory;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * The {@code /stash} command, plus a {@code /nearby_inventory stash} alias so
 * the feature stays reachable if another mod claims the short name. Feedback
 * is literal text: translation keys would render raw on vanilla clients.
 */
public final class QuickStackCommand {
        private static final String NAME = "stash";

        private QuickStackCommand() {
        }

        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
                dispatcher.register(Commands.literal(NAME)
                        .executes(context -> execute(context.getSource())));
                dispatcher.register(Commands.literal(NearbyInventory.MOD_ID)
                        .then(Commands.literal(NAME)
                                .executes(context -> execute(context.getSource()))));
        }

        private static int execute(CommandSourceStack source) throws CommandSyntaxException {
                ServerPlayer player = source.getPlayerOrException();
                int dumped = QuickStack.dumpInventory(player);
                source.sendSuccess(() -> Component.literal("Dumped " + dumped + " items into nearby storage"), false);
                return dumped;
        }
}
