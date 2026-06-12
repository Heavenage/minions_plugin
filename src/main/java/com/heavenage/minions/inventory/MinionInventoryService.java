package com.heavenage.minions.inventory;

import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;

import java.util.List;

public interface MinionInventoryService {
    String getItemIdForResource(String resourceId);

    boolean canGive(
            Player player,
            String resourceId,
            int amount
    );

    boolean give(
            Player player,
            String resourceId,
            int amount
    );

    int count(
            Player player,
            String resourceId
    );

    boolean has(
            Player player,
            String resourceId,
            int amount
    );

    boolean remove(
            Player player,
            String resourceId,
            int amount
    );

    boolean canGiveItemId(
            Player player,
            String itemId,
            int amount
    );

    boolean giveItemId(
            Player player,
            String itemId,
            int amount
    );

    int countItemId(
            Player player,
            String itemId
    );

    boolean hasItemId(
            Player player,
            String itemId,
            int amount
    );

    boolean removeItemId(
            Player player,
            String itemId,
            int amount
    );

    boolean canGiveItemStack(
            Player player,
            ItemStack stack
    );

    boolean giveItemStack(
            Player player,
            ItemStack stack
    );

    boolean canGiveItemStacks(
            Player player,
            List<ItemStack> stacks
    );

    boolean giveItemStacks(
            Player player,
            List<ItemStack> stacks
    );
}