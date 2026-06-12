package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionResourceConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MinionResourceRegistry {
    private final Map<String, MinionResourceConfig> resourcesById = new HashMap<>();

    public void clear() {
        resourcesById.clear();
    }

    public void register(MinionResourceConfig config) {
        if (config == null || !config.isValid()) {
            return;
        }

        resourcesById.put(
                normalize(config.id),
                config
        );
    }

    public MinionResourceConfig get(String resourceId) {
        if (resourceId == null || resourceId.isBlank()) {
            return null;
        }

        return resourcesById.get(normalize(resourceId));
    }

    public String getItemId(String resourceId) {
        MinionResourceConfig config = get(resourceId);

        if (config == null) {
            return null;
        }

        return config.itemId;
    }

    public String getDisplayNameKey(String resourceId) {
        MinionResourceConfig config = get(resourceId);

        if (config == null) {
            return null;
        }

        return config.displayNameKey;
    }

    public List<MinionResourceConfig> getAll() {
        return new ArrayList<>(resourcesById.values());
    }

    public int size() {
        return resourcesById.size();
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}