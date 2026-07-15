package com.nearbyinventory.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The glue the mixins delegate to. Adds nearby storage contents to recipe
 * availability and sources grid ingredients from nearby storage when the
 * player inventory runs out. Server-side only: the fill overloads no-op on
 * the client, keeping client menus fully vanilla.
 */
public final class NearbyCrafting {
        private NearbyCrafting() {
        }

        /**
         * Availability fill for the crafting table, anchored at the table
         * position. The client menu's access is {@code NULL}, so this
         * inherently runs only server-side.
         */
        public static void fillFromNearby(NearbyCraftingSession session, ContainerLevelAccess access, Player player, StackedContents contents) {
                access.execute((level, pos) -> fillFromNearby(session, level, pos, player, contents));
        }

        /**
         * Availability fill for the player's 2x2 inventory grid, anchored at
         * the owning player's position.
         */
        public static void fillFromNearby(NearbyCraftingSession session, Player owner, StackedContents contents) {
                fillFromNearby(session, owner.level(), owner.blockPosition(), owner, contents);
        }

        private static void fillFromNearby(NearbyCraftingSession session, Level level, BlockPos anchor, Player player, StackedContents contents) {
                if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
                        session.refresh(serverLevel, anchor, serverPlayer);
                        session.fill(contents);
                }
        }

        /**
         * Moves up to {@code maxAmount} items matching {@code wanted} from
         * nearby storage into the given grid slot, mirroring the slot
         * handling of {@code ServerPlaceRecipe.moveItemToGrid}. Returns the
         * number of items moved, 0 when nearby storage has none.
         */
        public static int moveToGrid(NearbyCraftingSession session, Slot slot, ItemStack wanted, int maxAmount) {
                ItemStack extracted = session.extract(wanted, maxAmount);
                if (extracted.isEmpty()) {
                        return 0;
                }
                if (slot.getItem().isEmpty()) {
                        slot.set(extracted);
                } else {
                        slot.getItem().grow(extracted.getCount());
                }
                return extracted.getCount();
        }
}
