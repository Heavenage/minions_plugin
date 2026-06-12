package com.heavenage.minions.storage;

import com.heavenage.minions.api.PlayerMinion;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MinionRepository {
    Optional<PlayerMinion> findByPlayerAndSlot(UUID playerUuid, int slot);

    List<PlayerMinion> findByPlayer(UUID playerUuid);

    void saveMinion(PlayerMinion minion);

    boolean deleteMinion(UUID playerUuid, int slot);

    void load();

    void save();
}