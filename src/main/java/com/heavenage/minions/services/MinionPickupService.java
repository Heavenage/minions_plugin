package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionConfig;
import com.heavenage.minions.api.MinionModuleConfig;
import com.heavenage.minions.api.MinionPickupResult;
import com.heavenage.minions.api.MinionProductionStats;
import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.api.PlayerMinion;
import com.heavenage.minions.inventory.MinionInventoryService;
import com.heavenage.minions.items.MinionItemMetadataUtil;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.ArrayList;
import java.util.List;

public class MinionPickupService {
    private final MinionService minionService;
    private final MinionRegistry registry;
    private final MinionModuleRegistry moduleRegistry;
    private final MinionProductionCalculator productionCalculator;
    private final MinionInventoryService inventoryService;
    private final MinionRuntimeEntityService runtimeEntityService;

    public MinionPickupService(
            MinionService minionService,
            MinionRegistry registry,
            MinionModuleRegistry moduleRegistry,
            MinionProductionCalculator productionCalculator,
            MinionInventoryService inventoryService,
            MinionRuntimeEntityService runtimeEntityService
    ) {
        this.minionService = minionService;
        this.registry = registry;
        this.moduleRegistry = moduleRegistry;
        this.productionCalculator = productionCalculator;
        this.inventoryService = inventoryService;
        this.runtimeEntityService = runtimeEntityService;
    }

    public MinionPickupResult pickup(
            Player player,
            PlayerRef playerRef,
            int slot
    ) {
        if (player == null || playerRef == null || slot < 0) {
            return MinionPickupResult.fail("Invalid pickup request.");
        }

        PlayerMinion minion = minionService.get(
                playerRef.getUuid(),
                slot
        );

        if (minion == null) {
            return MinionPickupResult.fail("Minion not found.");
        }

        MinionConfig config = registry.get(minion.minionId);

        if (config == null) {
            return MinionPickupResult.fail("Minion config not found.");
        }

        if (config.itemId == null || config.itemId.isBlank()) {
            return MinionPickupResult.fail("Minion itemId is not configured.");
        }

        minionService.calculate(minion);

        MinionProductionStats stats = productionCalculator.calculateStats(minion);

        List<ItemStack> stacksToGive = new ArrayList<>();

        if (minion.storedAmount > 0) {
            if (stats == null || stats.resourceId == null || stats.resourceId.isBlank()) {
                return MinionPickupResult.fail("Minion production config not found.");
            }

            String resourceItemId = inventoryService.getItemIdForResource(stats.resourceId);

            if (resourceItemId == null || resourceItemId.isBlank()) {
                return MinionPickupResult.fail("Resource item is not configured: " + stats.resourceId);
            }

            stacksToGive.add(new ItemStack(
                    resourceItemId,
                    minion.storedAmount
            ));
        }

        MinionModuleConfig module = moduleRegistry.get(minion.moduleId);

        if (module != null && module.itemId != null && !module.itemId.isBlank()) {
            stacksToGive.add(new ItemStack(
                    module.itemId,
                    1
            ));
        }

        String evolutionNameKey = "";

        if (minion.evolutionId != null && !minion.evolutionId.isBlank()) {
            var evolution = config.getEvolution(minion.evolutionId);

            if (evolution != null) {
                evolutionNameKey = evolution.displayName;
            }
        }

        ItemStack minionStack = MinionItemMetadataUtil.createMinionStack(
                config.itemId,
                minion.minionId,
                minion.tier,
                minion.evolutionId,
                config.displayName,
                evolutionNameKey
        );

        stacksToGive.add(minionStack);

        if (!inventoryService.canGiveItemStacks(player, stacksToGive)) {
            return MinionPickupResult.fail("Not enough inventory space.");
        }

        boolean removed = runtimeEntityService.removePlayerMinion(
                playerRef,
                slot
        );

        if (!removed) {
            return MinionPickupResult.fail("Failed to remove minion.");
        }

        boolean given = inventoryService.giveItemStacks(
                player,
                stacksToGive
        );

        if (!given) {
            return MinionPickupResult.fail("Failed to return minion item.");
        }

        return MinionPickupResult.success("Minion picked up.");
    }
}