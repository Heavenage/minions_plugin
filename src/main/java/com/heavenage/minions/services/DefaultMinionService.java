package com.heavenage.minions.services;

import com.heavenage.collections.CollectionApi;
import com.heavenage.collections.api.CollectionCategory;
import com.heavenage.collections.api.CollectionContribution;
import com.heavenage.collections.api.CollectionSource;
import com.heavenage.minions.api.*;
import com.heavenage.minions.storage.MinionRepository;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.List;
import java.util.UUID;

public class DefaultMinionService implements MinionService {
    private final MinionRegistry registry;
    private final MinionRepository repository;
    private final MinionSlotService slotService;
    private final MinionProductionCalculator productionCalculator;

    public DefaultMinionService(
            MinionRegistry registry,
            MinionRepository repository,
            MinionSlotService slotService,
            MinionProductionCalculator productionCalculator
    ) {
        this.registry = registry;
        this.repository = repository;
        this.slotService = slotService;
        this.productionCalculator = productionCalculator;
    }

    @Override
    public boolean place(PlayerRef playerRef, String minionId) {
        if (playerRef == null || minionId == null || minionId.isBlank()) {
            return false;
        }

        MinionConfig config = registry.get(minionId);

        if (config == null) {
            return false;
        }

        int slot = findFreeSlot(playerRef);

        if (slot < 0) {
            return false;
        }

        PlayerMinion minion = new PlayerMinion(
                UUID.randomUUID(),
                playerRef.getUuid(),
                slot,
                config.id,
                1,
                null,
                null,
                0,
                0,
                0,
                0,
                0,
                System.currentTimeMillis()
        );

        repository.saveMinion(minion);

        return true;
    }

    @Override
    public boolean placePlacedEntity(
            PlayerRef playerRef,
            String minionId,
            UUID worldUuid,
            UUID entityUuid,
            double x,
            double y,
            double z,
            float yaw
    ) {
        return placePlacedEntityAndGet(
                playerRef,
                minionId,
                worldUuid,
                entityUuid,
                x,
                y,
                z,
                yaw
        ) != null;
    }

    @Override
    public PlayerMinion placePlacedEntityAndGet(
            PlayerRef playerRef,
            String minionId,
            UUID worldUuid,
            UUID entityUuid,
            double x,
            double y,
            double z,
            float yaw
    ) {
        return placePlacedEntityAndGet(
                playerRef,
                minionId,
                1,
                "",
                worldUuid,
                entityUuid,
                x,
                y,
                z,
                yaw
        );
    }

    @Override
    public PlayerMinion placePlacedEntityAndGet(
            PlayerRef playerRef,
            String minionId,
            int tier,
            String evolutionId,
            UUID worldUuid,
            UUID entityUuid,
            double x,
            double y,
            double z,
            float yaw
    ) {
        if (playerRef == null || minionId == null || minionId.isBlank()) {
            return null;
        }

        MinionConfig config = registry.get(minionId);

        if (config == null) {
            return null;
        }

        int normalizedTier = Math.max(1, tier);

        if (config.getTier(normalizedTier) == null) {
            return null;
        }

        String normalizedEvolutionId = normalize(evolutionId);

        if (!normalizedEvolutionId.isBlank()
                && config.getEvolution(normalizedEvolutionId) == null) {
            return null;
        }

        int slot = findFreeSlot(playerRef);

        if (slot < 0) {
            return null;
        }

        PlayerMinion minion = new PlayerMinion(
                UUID.randomUUID(),
                playerRef.getUuid(),
                slot,
                config.id,
                normalizedTier,
                worldUuid,
                entityUuid,
                x,
                y,
                z,
                yaw,
                0,
                System.currentTimeMillis(),
                "",
                normalizedEvolutionId
        );

        repository.saveMinion(minion);

        return minion;
    }

    @Override
    public boolean canUpgradeTier(PlayerRef playerRef, int slot) {
        if (playerRef == null || slot < 0) {
            return false;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return false;
        }

        MinionConfig config = registry.get(minion.minionId);

        if (config == null) {
            return false;
        }

        return config.getTier(minion.tier + 1) != null;
    }

    @Override
    public MinionUpgradeResult upgradeTier(PlayerRef playerRef, int slot) {
        if (playerRef == null || slot < 0) {
            return MinionUpgradeResult.fail("Invalid player or slot.");
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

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

        calculate(minion);

        minion.tier += 1;
        minion.lastCalculatedAtMs = System.currentTimeMillis();

        if (minion.storedAmount > nextTier.maxStorage) {
            minion.storedAmount = nextTier.maxStorage;
        }

        repository.saveMinion(minion);

        return MinionUpgradeResult.success(minion);
    }

    @Override
    public boolean remove(PlayerRef playerRef, int slot) {
        if (playerRef == null || slot < 0) {
            return false;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return false;
        }

        return repository.deleteMinion(playerRef.getUuid(), slot);
    }

    @Override
    public MinionCollectResult collect(PlayerRef playerRef, int slot) {
        if (playerRef == null) {
            return null;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return null;
        }

        calculate(minion);

        MinionConfig config = registry.get(minion.minionId);

        if (config == null) {
            return null;
        }

        MinionProductionStats stats = productionCalculator.calculateStats(minion);

        if (stats == null || stats.resourceId == null || stats.resourceId.isBlank()) {
            return null;
        }

        String outputResourceId = stats.resourceId;
        int collected = minion.storedAmount;

        if (collected <= 0) {
            return new MinionCollectResult(
                    minion,
                    outputResourceId,
                    0
            );
        }

        minion.storedAmount = 0;
        minion.lastCalculatedAtMs = System.currentTimeMillis();

        repository.saveMinion(minion);

        if (CollectionApi.isInitialized()) {
            CollectionApi.get().contribute(CollectionContribution.ofPlayerRef(
                    playerRef,
                    CollectionCategory.RESOURCE_GAIN,
                    outputResourceId,
                    collected,
                    CollectionSource.minion(config.id)
            ));
        }

        return new MinionCollectResult(
                minion,
                outputResourceId,
                collected
        );
    }

    @Override
    public List<PlayerMinion> list(UUID playerUuid) {
        if (playerUuid == null) {
            return List.of();
        }

        List<PlayerMinion> minions = repository.findByPlayer(playerUuid);

        for (PlayerMinion minion : minions) {
            calculate(minion);
            repository.saveMinion(minion);
        }

        return minions;
    }

    @Override
    public PlayerMinion get(UUID playerUuid, int slot) {
        if (playerUuid == null) {
            return null;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerUuid, slot)
                .orElse(null);

        if (minion != null) {
            calculate(minion);
        }

        return minion;
    }

    @Override
    public void calculate(PlayerMinion minion) {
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

    @Override
    public List<MinionConfig> getConfigs() {
        return registry.getAll();
    }

    private int findFreeSlot(PlayerRef playerRef) {
        int maxSlots = slotService.getMaxSlots(playerRef);

        if (maxSlots <= 0) {
            return -1;
        }

        UUID playerUuid = playerRef.getUuid();

        for (int slot = 0; slot < maxSlots; slot++) {
            if (repository.findByPlayerAndSlot(playerUuid, slot).isEmpty()) {
                return slot;
            }
        }

        return -1;
    }

    @Override
    public int getUsedSlots(UUID playerUuid) {
        if (playerUuid == null) {
            return 0;
        }

        return repository.findByPlayer(playerUuid).size();
    }

    @Override
    public int getMaxSlots(PlayerRef playerRef) {
        if (playerRef == null) {
            return 0;
        }

        return slotService.getMaxSlots(playerRef);
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}