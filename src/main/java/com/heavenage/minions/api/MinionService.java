package com.heavenage.minions.api;

import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.List;
import java.util.UUID;

public interface MinionService {
    boolean place(PlayerRef playerRef, String minionId);
    boolean remove(PlayerRef playerRef, int slot);

    boolean placePlacedEntity(
            PlayerRef playerRef,
            String minionId,
            UUID worldUuid,
            UUID entityUuid,
            double x,
            double y,
            double z,
            float yaw
    );

    PlayerMinion placePlacedEntityAndGet(
            PlayerRef playerRef,
            String minionId,
            UUID worldUuid,
            UUID entityUuid,
            double x,
            double y,
            double z,
            float yaw
    );

    PlayerMinion placePlacedEntityAndGet(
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
    );

    MinionCollectResult collect(PlayerRef playerRef, int slot);

    List<PlayerMinion> list(UUID playerUuid);

    PlayerMinion get(UUID playerUuid, int slot);

    void calculate(PlayerMinion minion);

    List<MinionConfig> getConfigs();

    int getUsedSlots(UUID playerUuid);

    int getMaxSlots(PlayerRef playerRef);

    boolean canUpgradeTier(PlayerRef playerRef, int slot);

    MinionUpgradeResult upgradeTier(PlayerRef playerRef, int slot);
}