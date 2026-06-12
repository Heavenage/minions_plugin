package com.heavenage.minions.storage;

import com.heavenage.minions.api.PlayerMinion;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMinionRepository implements MinionRepository {
    protected final ConcurrentHashMap<String, PlayerMinion> minions = new ConcurrentHashMap<>();

    @Override
    public Optional<PlayerMinion> findByPlayerAndSlot(UUID playerUuid, int slot) {
        return Optional.ofNullable(minions.get(key(playerUuid, slot)));
    }

    @Override
    public List<PlayerMinion> findByPlayer(UUID playerUuid) {
        List<PlayerMinion> result = new ArrayList<>();

        for (PlayerMinion minion : minions.values()) {
            if (minion.playerUuid.equals(playerUuid)) {
                result.add(minion);
            }
        }

        result.sort(Comparator.comparingInt(x -> x.slot));

        return result;
    }

    @Override
    public void saveMinion(PlayerMinion minion) {
        if (minion == null) {
            return;
        }

        minions.put(key(minion.playerUuid, minion.slot), minion);
    }

    @Override
    public boolean deleteMinion(UUID playerUuid, int slot) {
        return minions.remove(key(playerUuid, slot)) != null;
    }

    @Override
    public void load() {
    }

    @Override
    public void save() {
    }

    protected String key(UUID playerUuid, int slot) {
        return playerUuid + ":" + slot;
    }
}