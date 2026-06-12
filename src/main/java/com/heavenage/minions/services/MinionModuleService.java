package com.heavenage.minions.services;

import com.heavenage.minions.api.AvailableMinionModule;
import com.heavenage.minions.api.MinionModuleConfig;
import com.heavenage.minions.api.MinionModuleInstallResult;
import com.heavenage.minions.api.MinionProductionStats;
import com.heavenage.minions.api.PlayerMinion;
import com.heavenage.minions.inventory.MinionInventoryService;
import com.heavenage.minions.storage.MinionRepository;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.ArrayList;
import java.util.List;

public class MinionModuleService {
    private final MinionRepository repository;
    private final MinionModuleRegistry moduleRegistry;
    private final MinionProductionCalculator productionCalculator;
    private final MinionInventoryService inventoryService;

    public MinionModuleService(
            MinionRepository repository,
            MinionModuleRegistry moduleRegistry,
            MinionProductionCalculator productionCalculator,
            MinionInventoryService inventoryService
    ) {
        this.repository = repository;
        this.moduleRegistry = moduleRegistry;
        this.productionCalculator = productionCalculator;
        this.inventoryService = inventoryService;
    }

    public List<AvailableMinionModule> getAvailableModules(
            Player player,
            PlayerRef playerRef,
            int slot
    ) {
        ArrayList<AvailableMinionModule> result = new ArrayList<>();

        if (player == null || playerRef == null || slot < 0) {
            return result;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return result;
        }

        List<MinionModuleConfig> allowedModules = moduleRegistry.getAllowedForMinion(
                minion.minionId
        );

        for (MinionModuleConfig module : allowedModules) {
            if (module == null || module.itemId == null || module.itemId.isBlank()) {
                continue;
            }

            if (!module.isAllowedForEvolution(minion.evolutionId)) {
                continue;
            }

            if (module.id.equalsIgnoreCase(normalize(minion.moduleId))) {
                continue;
            }

            int amount = inventoryService.countItemId(
                    player,
                    module.itemId
            );

            if (amount <= 0) {
                continue;
            }

            result.add(new AvailableMinionModule(
                    module,
                    amount
            ));
        }

        return result;
    }

    public MinionModuleInstallResult installModuleFromInventory(
            Player player,
            PlayerRef playerRef,
            int slot,
            String moduleId
    ) {
        if (player == null || playerRef == null || slot < 0) {
            return MinionModuleInstallResult.fail("Invalid module install request.");
        }

        MinionModuleConfig newModule = moduleRegistry.get(moduleId);

        if (newModule == null) {
            return MinionModuleInstallResult.fail("Module config not found: " + moduleId);
        }

        if (newModule.itemId == null || newModule.itemId.isBlank()) {
            return MinionModuleInstallResult.fail("Module item is not configured: " + newModule.id);
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return MinionModuleInstallResult.fail("Minion not found.");
        }

        if (!newModule.isAllowedForEvolution(minion.evolutionId)) {
            return MinionModuleInstallResult.fail("This module cannot be installed with this evolution.");
        }

        if (!newModule.isAllowedForMinion(minion.minionId)) {
            return MinionModuleInstallResult.fail("This module cannot be installed into this minion.");
        }

        if (newModule.id.equalsIgnoreCase(normalize(minion.moduleId))) {
            return MinionModuleInstallResult.fail("This module is already installed.");
        }

        if (!inventoryService.hasItemId(player, newModule.itemId, 1)) {
            return MinionModuleInstallResult.fail("You don't have this module item.");
        }

        calculateForModuleSwitch(minion);

        MinionModuleConfig oldModule = moduleRegistry.get(minion.moduleId);
        MinionProductionStats oldStats = productionCalculator.calculateStats(minion);

        if (!canFlushStoredResources(player, minion, oldStats)) {
            return MinionModuleInstallResult.fail("Not enough inventory space to collect current minion resources.");
        }

        if (!canReturnModule(player, oldModule)) {
            return MinionModuleInstallResult.fail("Not enough inventory space to return old module.");
        }

        if (!inventoryService.removeItemId(player, newModule.itemId, 1)) {
            return MinionModuleInstallResult.fail("Failed to remove module item from inventory.");
        }

        if (!flushStoredResources(player, minion, oldStats)) {
            inventoryService.giveItemId(player, newModule.itemId, 1);
            return MinionModuleInstallResult.fail("Failed to collect current minion resources.");
        }

        if (!returnModule(player, oldModule)) {
            inventoryService.giveItemId(player, newModule.itemId, 1);
            return MinionModuleInstallResult.fail("Failed to return old module.");
        }

        minion.moduleId = newModule.id;
        minion.storedAmount = 0;
        minion.lastCalculatedAtMs = System.currentTimeMillis();

        repository.saveMinion(minion);

        return MinionModuleInstallResult.success(
                "Installed module: " + newModule.displayName
        );
    }

    public MinionModuleInstallResult removeModuleToInventory(
            Player player,
            PlayerRef playerRef,
            int slot
    ) {
        if (player == null || playerRef == null || slot < 0) {
            return MinionModuleInstallResult.fail("Invalid module remove request.");
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return MinionModuleInstallResult.fail("Minion not found.");
        }

        if (minion.moduleId == null || minion.moduleId.isBlank()) {
            return MinionModuleInstallResult.fail("No module installed.");
        }

        calculateForModuleSwitch(minion);

        MinionModuleConfig oldModule = moduleRegistry.get(minion.moduleId);

        if (oldModule == null) {
            return MinionModuleInstallResult.fail("Installed module config not found: " + minion.moduleId);
        }

        MinionProductionStats oldStats = productionCalculator.calculateStats(minion);

        if (!canFlushStoredResources(player, minion, oldStats)) {
            return MinionModuleInstallResult.fail("Not enough inventory space to collect current minion resources.");
        }

        if (!canReturnModule(player, oldModule)) {
            return MinionModuleInstallResult.fail("Not enough inventory space to return module.");
        }

        if (!flushStoredResources(player, minion, oldStats)) {
            return MinionModuleInstallResult.fail("Failed to collect current minion resources.");
        }

        if (!returnModule(player, oldModule)) {
            return MinionModuleInstallResult.fail("Failed to return module item.");
        }

        minion.moduleId = null;
        minion.storedAmount = 0;
        minion.lastCalculatedAtMs = System.currentTimeMillis();

        repository.saveMinion(minion);

        return MinionModuleInstallResult.success(
                "Removed module: " + oldModule.displayName
        );
    }

    public boolean setModule(
            PlayerRef playerRef,
            int slot,
            String moduleId
    ) {
        if (playerRef == null || slot < 0 || moduleId == null || moduleId.isBlank()) {
            return false;
        }

        MinionModuleConfig module = moduleRegistry.get(moduleId);

        if (module == null) {
            return false;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return false;
        }

        if (!module.isAllowedForMinion(minion.minionId)) {
            return false;
        }

        calculateForModuleSwitch(minion);

        minion.moduleId = module.id;
        minion.storedAmount = 0;
        minion.lastCalculatedAtMs = System.currentTimeMillis();

        repository.saveMinion(minion);

        return true;
    }

    public boolean removeModule(
            PlayerRef playerRef,
            int slot
    ) {
        if (playerRef == null || slot < 0) {
            return false;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return false;
        }

        if (minion.moduleId == null || minion.moduleId.isBlank()) {
            return false;
        }

        calculateForModuleSwitch(minion);

        minion.moduleId = null;
        minion.storedAmount = 0;
        minion.lastCalculatedAtMs = System.currentTimeMillis();

        repository.saveMinion(minion);

        return true;
    }

    private void calculateForModuleSwitch(PlayerMinion minion) {
        if (minion == null) {
            return;
        }

        MinionProductionStats stats = productionCalculator.calculateStats(minion);

        if (stats == null) {
            return;
        }

        long now = System.currentTimeMillis();

        if (minion.lastCalculatedAtMs <= 0) {
            minion.lastCalculatedAtMs = now;
            repository.saveMinion(minion);
            return;
        }

        long elapsedMs = now - minion.lastCalculatedAtMs;

        if (elapsedMs < stats.intervalMs) {
            return;
        }

        long cycles = elapsedMs / stats.intervalMs;

        if (cycles <= 0) {
            return;
        }

        long produced = cycles * stats.amountPerCycle;

        minion.storedAmount = (int)Math.min(
                stats.maxStorage,
                minion.storedAmount + produced
        );

        minion.lastCalculatedAtMs += cycles * stats.intervalMs;

        repository.saveMinion(minion);
    }

    private boolean canFlushStoredResources(
            Player player,
            PlayerMinion minion,
            MinionProductionStats stats
    ) {
        if (player == null || minion == null) {
            return false;
        }

        if (minion.storedAmount <= 0) {
            return true;
        }

        if (stats == null || stats.resourceId == null || stats.resourceId.isBlank()) {
            return false;
        }

        return inventoryService.canGive(
                player,
                stats.resourceId,
                minion.storedAmount
        );
    }

    private boolean flushStoredResources(
            Player player,
            PlayerMinion minion,
            MinionProductionStats stats
    ) {
        if (player == null || minion == null) {
            return false;
        }

        if (minion.storedAmount <= 0) {
            return true;
        }

        if (stats == null || stats.resourceId == null || stats.resourceId.isBlank()) {
            return false;
        }

        int amount = minion.storedAmount;

        boolean given = inventoryService.give(
                player,
                stats.resourceId,
                amount
        );

        if (!given) {
            return false;
        }

        minion.storedAmount = 0;
        return true;
    }

    private boolean canReturnModule(
            Player player,
            MinionModuleConfig module
    ) {
        if (module == null) {
            return true;
        }

        if (module.itemId == null || module.itemId.isBlank()) {
            return true;
        }

        return inventoryService.canGiveItemId(
                player,
                module.itemId,
                1
        );
    }

    private boolean returnModule(
            Player player,
            MinionModuleConfig module
    ) {
        if (module == null) {
            return true;
        }

        if (module.itemId == null || module.itemId.isBlank()) {
            return true;
        }

        return inventoryService.giveItemId(
                player,
                module.itemId,
                1
        );
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}