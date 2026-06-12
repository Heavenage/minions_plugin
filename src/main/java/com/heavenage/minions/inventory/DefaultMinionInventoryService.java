package com.heavenage.minions.inventory;

import com.heavenage.minions.services.MinionResourceRegistry;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class DefaultMinionInventoryService implements MinionInventoryService {
    private final MinionResourceRegistry resourceRegistry;

    public DefaultMinionInventoryService(
            MinionResourceRegistry resourceRegistry
    ) {
        this.resourceRegistry = resourceRegistry;
    }

    @Override
    public String getItemIdForResource(String resourceId) {
        return resourceRegistry.getItemId(resourceId);
    }

    @Override
    public boolean canGive(
            Player player,
            String resourceId,
            int amount
    ) {
        String itemId = getItemIdForResource(resourceId);
        return canGiveItemId(player, itemId, amount);
    }

    @Override
    public boolean give(
            Player player,
            String resourceId,
            int amount
    ) {
        String itemId = getItemIdForResource(resourceId);
        return giveItemId(player, itemId, amount);
    }

    @Override
    public int count(
            Player player,
            String resourceId
    ) {
        String itemId = getItemIdForResource(resourceId);
        return countItemId(player, itemId);
    }

    @Override
    public boolean has(
            Player player,
            String resourceId,
            int amount
    ) {
        String itemId = getItemIdForResource(resourceId);
        return hasItemId(player, itemId, amount);
    }

    @Override
    public boolean remove(
            Player player,
            String resourceId,
            int amount
    ) {
        String itemId = getItemIdForResource(resourceId);
        return removeItemId(player, itemId, amount);
    }

    @Override
    public boolean canGiveItemId(
            Player player,
            String itemId,
            int amount
    ) {
        if (player == null || itemId == null || itemId.isBlank() || amount <= 0) {
            return false;
        }

        ItemStack stack = createStackByItemId(
                itemId,
                amount
        );

        if (stack == null) {
            return false;
        }

        InventoryComponent backpack = getBackpack(player);

        if (backpack == null) {
            return false;
        }

        return backpack
                .getInventory()
                .canAddItemStacks(List.of(stack));
    }

    @Override
    public boolean giveItemId(
            Player player,
            String itemId,
            int amount
    ) {
        if (player == null || itemId == null || itemId.isBlank() || amount <= 0) {
            return false;
        }

        ItemStack stack = createStackByItemId(
                itemId,
                amount
        );

        if (stack == null) {
            return false;
        }

        InventoryComponent backpack = getBackpack(player);

        if (backpack == null) {
            return false;
        }

        ArrayList<ItemStack> stacks = new ArrayList<>();
        stacks.add(stack);

        if (!backpack.getInventory().canAddItemStacks(stacks)) {
            return false;
        }

        backpack.getInventory().addItemStacks(stacks);
        return true;
    }

    @Override
    public int countItemId(
            Player player,
            String itemId
    ) {
        if (player == null || itemId == null || itemId.isBlank()) {
            return 0;
        }

        InventoryComponent backpack = getBackpack(player);

        if (backpack == null) {
            return 0;
        }

        return backpack
                .getInventory()
                .countItemStacks(itemIdEquals(itemId));
    }

    @Override
    public boolean hasItemId(
            Player player,
            String itemId,
            int amount
    ) {
        if (amount <= 0) {
            return true;
        }

        return countItemId(player, itemId) >= amount;
    }

    @Override
    public boolean removeItemId(
            Player player,
            String itemId,
            int amount
    ) {
        if (amount <= 0) {
            return true;
        }

        if (player == null || itemId == null || itemId.isBlank()) {
            return false;
        }

        InventoryComponent backpack = getBackpack(player);

        if (backpack == null) {
            return false;
        }

        int currentAmount = backpack
                .getInventory()
                .countItemStacks(itemIdEquals(itemId));

        if (currentAmount < amount) {
            return false;
        }

        ItemStack stack = createStackByItemId(
                itemId,
                amount
        );

        if (stack == null) {
            return false;
        }

        ArrayList<ItemStack> stacks = new ArrayList<>();
        stacks.add(stack);

        backpack.getInventory().removeItemStacks(stacks);

        return true;
    }

    private InventoryComponent getBackpack(Player player) {
        if (player == null) {
            return null;
        }

        Ref<EntityStore> ref = player.getReference();

        if (ref == null || !ref.isValid()) {
            return null;
        }

        Store<EntityStore> store = ref.getStore();

        if (store == null) {
            return null;
        }

        return store.getComponent(ref, InventoryComponent.getComponentTypeById(InventoryComponent.STORAGE_SECTION_ID));
    }

    private Predicate<ItemStack> itemIdEquals(String expectedItemId) {
        String expected = normalizeItemId(expectedItemId);

        return itemStack -> {
            if (ItemStack.isEmpty(itemStack)) {
                return false;
            }

            return normalizeItemId(itemStack.getItemId().toString())
                    .equals(expected);
        };
    }

    private ItemStack createStackByItemId(
            String itemId,
            int amount
    ) {
        if (itemId == null || itemId.isBlank() || amount <= 0) {
            return null;
        }

        return new ItemStack(
                itemId,
                amount
        );
    }

    private static String normalizeItemId(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }

    @Override
    public boolean canGiveItemStack(
            Player player,
            ItemStack stack
    ) {
        if (player == null || ItemStack.isEmpty(stack)) {
            return false;
        }

        return canGiveItemStacks(
                player,
                List.of(stack)
        );
    }

    @Override
    public boolean giveItemStack(
            Player player,
            ItemStack stack
    ) {
        if (player == null || ItemStack.isEmpty(stack)) {
            return false;
        }

        return giveItemStacks(
                player,
                List.of(stack)
        );
    }

    @Override
    public boolean canGiveItemStacks(
            Player player,
            List<ItemStack> stacks
    ) {
        if (player == null || stacks == null || stacks.isEmpty()) {
            return false;
        }

        InventoryComponent backpack = getBackpack(player);

        if (backpack == null) {
            return false;
        }

        ArrayList<ItemStack> validStacks = new ArrayList<>();

        for (ItemStack stack : stacks) {
            if (!ItemStack.isEmpty(stack)) {
                validStacks.add(stack);
            }
        }

        if (validStacks.isEmpty()) {
            return false;
        }

        return backpack
                .getInventory()
                .canAddItemStacks(validStacks);
    }

    @Override
    public boolean giveItemStacks(
            Player player,
            List<ItemStack> stacks
    ) {
        if (player == null || stacks == null || stacks.isEmpty()) {
            return false;
        }

        InventoryComponent backpack = getBackpack(player);

        if (backpack == null) {
            return false;
        }

        ArrayList<ItemStack> validStacks = new ArrayList<>();

        for (ItemStack stack : stacks) {
            if (!ItemStack.isEmpty(stack)) {
                validStacks.add(stack);
            }
        }

        if (validStacks.isEmpty()) {
            return false;
        }

        if (!backpack.getInventory().canAddItemStacks(validStacks)) {
            return false;
        }

        backpack.getInventory().addItemStacks(validStacks);
        return true;
    }
}