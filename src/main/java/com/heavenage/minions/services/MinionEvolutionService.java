package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionConfig;
import com.heavenage.minions.api.MinionEvolutionChooseResult;
import com.heavenage.minions.api.MinionEvolutionConfig;
import com.heavenage.minions.api.MinionProductionStats;
import com.heavenage.minions.api.PlayerMinion;
import com.heavenage.minions.inventory.MinionInventoryService;
import com.heavenage.minions.storage.MinionRepository;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public class MinionEvolutionService {
    private final MinionRepository repository;
    private final MinionRegistry registry;
    private final MinionProductionCalculator productionCalculator;
    private final MinionInventoryService inventoryService;

    public MinionEvolutionService(
            MinionRepository repository,
            MinionRegistry registry,
            MinionProductionCalculator productionCalculator,
            MinionInventoryService inventoryService
    ) {
        this.repository = repository;
        this.registry = registry;
        this.productionCalculator = productionCalculator;
        this.inventoryService = inventoryService;
    }

    public MinionEvolutionChooseResult chooseEvolution(
            Player player,
            PlayerRef playerRef,
            int slot,
            String evolutionId
    ) {
        if (player == null || playerRef == null || slot < 0) {
            return MinionEvolutionChooseResult.fail("Invalid evolution request.");
        }

        if (evolutionId == null || evolutionId.isBlank()) {
            return MinionEvolutionChooseResult.fail("Evolution is not selected.");
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return MinionEvolutionChooseResult.fail("Minion not found.");
        }

        MinionConfig config = registry.get(minion.minionId);

        if (config == null) {
            return MinionEvolutionChooseResult.fail("Minion config not found.");
        }

        if (!config.isEvolutionUnlocked(minion.tier)) {
            return MinionEvolutionChooseResult.fail("Evolution is not unlocked yet.");
        }

        if (minion.evolutionId != null && !minion.evolutionId.isBlank()) {
            return MinionEvolutionChooseResult.fail("Evolution is already selected.");
        }

        MinionEvolutionConfig evolution = config.getEvolution(evolutionId);

        if (evolution == null) {
            return MinionEvolutionChooseResult.fail("Evolution config not found: " + evolutionId);
        }

        MinionProductionStats oldStats = productionCalculator.calculateStats(minion);

        if (!canFlushStoredResources(player, minion, oldStats)) {
            return MinionEvolutionChooseResult.fail("Not enough inventory space to collect current minion resources.");
        }

        if (!flushStoredResources(player, minion, oldStats)) {
            return MinionEvolutionChooseResult.fail("Failed to collect current minion resources.");
        }

        minion.evolutionId = evolution.id;
        minion.storedAmount = 0;
        minion.lastCalculatedAtMs = System.currentTimeMillis();

        repository.saveMinion(minion);

        return MinionEvolutionChooseResult.success(
                "Selected evolution: " + evolution.displayName
        );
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

        boolean given = inventoryService.give(
                player,
                stats.resourceId,
                minion.storedAmount
        );

        if (!given) {
            return false;
        }

        minion.storedAmount = 0;
        return true;
    }
}