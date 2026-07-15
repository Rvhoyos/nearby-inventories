package com.nearbyinventory.crafting;

/**
 * Duck interface implemented by the crafting menu mixins. Marks a menu as
 * participating in nearby sourcing and exposes its session; the recipe
 * placement hook only acts on menus that implement this, leaving other recipe
 * book menus (furnaces) untouched.
 */
public interface NearbySessionHolder {
        NearbyCraftingSession nearbyInventory$session();
}
