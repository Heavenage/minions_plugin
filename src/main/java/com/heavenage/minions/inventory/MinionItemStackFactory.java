package com.heavenage.minions.inventory;

import com.hypixel.hytale.server.core.inventory.ItemStack;

public interface MinionItemStackFactory {
    ItemStack create(
            String itemId,
            int amount
    );
}