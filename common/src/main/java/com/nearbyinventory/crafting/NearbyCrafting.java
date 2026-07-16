package com.nearbyinventory.crafting;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The glue the mixins delegate to. Adds nearby storage contents to recipe
 * availability and sources grid ingredients from nearby storage when the
 * player inventory runs out. Server-side only: the fill overloads no-op on
 * the client, keeping client menus fully vanilla.
 *
 * Recipe placement runs in {@code ServerPlaceRecipe}, which only sees an
 * anonymous menu access, never the menu itself. The menu mixin therefore
 * publishes its session for the duration of {@code handlePlacement}; the
 * placement hook reads it via {@link #currentPlacement()}. Placement is
 * single-threaded per server, and furnace menus never publish, so furnace
 * recipe books stay untouched.
 */
public final class NearbyCrafting {
        private static final ThreadLocal<NearbyCraftingSession> PLACEMENT = new ThreadLocal<>();

        private NearbyCrafting() {
        }

        /**
         * Availability fill for the crafting table, anchored at the table
         * position. The client menu's access is {@code NULL}, so this
         * inherently runs only server-side.
         */
        public static void fillFromNearby(NearbyCraftingSession session, ContainerLevelAccess access, Player player, StackedItemContents contents) {
                access.execute((level, pos) -> fillFromNearby(session, level, pos, player, contents));
        }

        /**
         * Availability fill for the player's 2x2 inventory grid, anchored at
         * the owning player's position.
         */
        public static void fillFromNearby(NearbyCraftingSession session, Player owner, StackedItemContents contents) {
                fillFromNearby(session, owner.level(), owner.blockPosition(), owner, contents);
        }

        private static void fillFromNearby(NearbyCraftingSession session, Level level, BlockPos anchor, Player player, StackedItemContents contents) {
                if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
                        session.refresh(serverLevel, anchor, serverPlayer);
                        session.fill(contents);
                }
        }

        /**
         * Publishes the given session as the one the running recipe placement
         * belongs to. Paired with {@link #endPlacement()} around
         * {@code handlePlacement}.
         */
        public static void beginPlacement(NearbyCraftingSession session) {
                PLACEMENT.set(session);
        }

        public static void endPlacement() {
                PLACEMENT.remove();
        }

        /**
         * The session of the recipe placement currently running on this
         * thread, empty outside a participating menu's placement.
         */
        public static Optional<NearbyCraftingSession> currentPlacement() {
                return Optional.ofNullable(PLACEMENT.get());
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
