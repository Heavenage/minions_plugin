package com.heavenage.minions.inventory;

import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.inventory.ItemStack;

public class DefaultMinionItemStackFactory implements MinionItemStackFactory {
    @Override
    public ItemStack create(
            String itemId,
            int amount
    ) {
        if (itemId == null || itemId.isBlank()) {
            return null;
        }

        if (amount <= 0) {
            return null;
        }

        return new ItemStack(itemId, amount);
    }
}