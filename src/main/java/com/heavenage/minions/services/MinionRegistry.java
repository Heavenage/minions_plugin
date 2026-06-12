package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionConfig;

import java.util.*;

public class MinionRegistry {
    private final Map<String, MinionConfig> byId = new LinkedHashMap<>();

    public void register(MinionConfig config) {
        if (config == null || config.id == null || config.id.isBlank()) {
            return;
        }

        byId.put(normalize(config.id), config);
    }

    public MinionConfig get(String id) {
        return byId.get(normalize(id));
    }

    public List<MinionConfig> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(byId.values()));
    }

    public static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}