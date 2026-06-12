package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionConfig;
import com.heavenage.minions.api.MinionEvolutionConfig;
import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.api.MinionTierConfig;
import com.heavenage.minions.api.MinionUpgradeResult;
import com.heavenage.minions.api.PlayerMinion;
import com.heavenage.minions.inventory.MinionInventoryService;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public class MinionUpgradeService {
    private final MinionService minionService;
    private final MinionRegistry registry;
    private final MinionInventoryService inventoryService;

    public MinionUpgradeService(
            MinionService minionService,
            MinionRegistry registry,
            MinionInventoryService inventoryService
    ) {
        this.minionService = minionService;
        this.registry = registry;
        this.inventoryService = inventoryService;
    }

    public boolean canUpgrade(
            Player player,
            PlayerRef playerRef,
            int slot
    ) {
        if (player == null || playerRef == null || slot < 0) {
            return false;
        }

        PlayerMinion minion = minionService.get(
                playerRef.getUuid(),
                slot
        );

        if (minion == null) {
            return false;
        }

        MinionConfig config = registry.get(minion.minionId);

        if (config == null) {
            return false;
        }

        MinionTierConfig nextTier = config.getTier(minion.tier + 1);

        if (nextTier == null) {
            return false;
        }

        if (requiresEvolutionChoice(minion, config)) {
            return false;
        }

        if (nextTier.upgradeCostAmount <= 0) {
            return true;
        }

        String costResourceId = getUpgradeCostResourceId(
                minion,
                config
        );

        return inventoryService.has(
                player,
                costResourceId,
                nextTier.upgradeCostAmount
        );
    }

    public MinionUpgradeResult upgrade(
            Player player,
            PlayerRef playerRef,
            int slot
    ) {
        if (player == null || playerRef == null || slot < 0) {
            return MinionUpgradeResult.fail("Invalid upgrade request.");
        }

        PlayerMinion minion = minionService.get(
                playerRef.getUuid(),
                slot
        );

        if (minion == null) {
            return MinionUpgradeResult.fail("Minion not found.");
        }

        MinionConfig config = registry.get(minion.minionId);

        if (config == null) {
            return MinionUpgradeResult.fail("Minion config not found.");
        }

        MinionTierConfig nextTier = config.getTier(minion.tier + 1);

        if (nextTier == null) {
            return MinionUpgradeResult.fail("Minion is already max tier.");
        }

        if (requiresEvolutionChoice(minion, config)) {
            return MinionUpgradeResult.fail("Choose minion evolution before upgrading further.");
        }

        String costResourceId = getUpgradeCostResourceId(
                minion,
                config
        );

        int costAmount = nextTier.upgradeCostAmount;

        if (costAmount > 0) {
            boolean removed = inventoryService.remove(
                    player,
                    costResourceId,
                    costAmount
            );

            if (!removed) {
                return MinionUpgradeResult.fail(
                        "Not enough resources. Required: "
                                + costAmount
                                + " "
                                + costResourceId
                                + "."
                );
            }
        }

        return minionService.upgradeTier(
                playerRef,
                slot
        );
    }

    public String getUpgradeCostText(PlayerMinion minion) {
        if (minion == null) {
            return "Upgrade: unknown";
        }

        MinionConfig config = registry.get(minion.minionId);

        if (config == null) {
            return "Upgrade: unknown";
        }

        MinionTierConfig nextTier = config.getTier(minion.tier + 1);

        if (nextTier == null) {
            return "Upgrade: max tier";
        }

        if (requiresEvolutionChoice(minion, config)) {
            return "Upgrade: choose evolution";
        }

        if (nextTier.upgradeCostAmount <= 0) {
            return "Upgrade: free";
        }

        String costResourceId = getUpgradeCostResourceId(
                minion,
                config
        );

        return "Upgrade: "
                + nextTier.upgradeCostAmount
                + " "
                + costResourceId;
    }

    public boolean requiresEvolutionChoice(
            PlayerMinion minion,
            MinionConfig config
    ) {
        if (minion == null || config == null) {
            return false;
        }

        if (!config.isEvolutionUnlocked(minion.tier)) {
            return false;
        }

        return minion.evolutionId == null || minion.evolutionId.isBlank();
    }

    public String getUpgradeCostResourceId(
            PlayerMinion minion,
            MinionConfig config
    ) {
        if (minion == null || config == null) {
            return "";
        }

        MinionEvolutionConfig evolution = config.getEvolution(minion.evolutionId);

        if (evolution != null
                && evolution.outputResourceId != null
                && !evolution.outputResourceId.isBlank()) {
            return evolution.outputResourceId;
        }

        return config.resourceId;
    }
}