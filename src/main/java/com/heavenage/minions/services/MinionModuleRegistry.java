package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionModuleConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MinionModuleRegistry {
    private final Map<String, MinionModuleConfig> modulesById = new HashMap<>();
    private final Map<String, MinionModuleConfig> modulesByItemId = new HashMap<>();

    public void clear() {
        modulesById.clear();
        modulesByItemId.clear();
    }

    public void register(MinionModuleConfig config) {
        if (config == null || config.id == null || config.id.isBlank()) {
            return;
        }

        modulesById.put(config.id, config);

        if (config.itemId != null && !config.itemId.isBlank()) {
            modulesByItemId.put(
                    normalizeItemId(config.itemId),
                    config
            );
        }
    }

    public MinionModuleConfig get(String moduleId) {
        if (moduleId == null || moduleId.isBlank()) {
            return null;
        }

        return modulesById.get(normalize(moduleId));
    }

    public MinionModuleConfig getByItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return null;
        }

        return modulesByItemId.get(normalizeItemId(itemId));
    }

    public List<MinionModuleConfig> getAll() {
        return new ArrayList<>(modulesById.values());
    }

    public List<MinionModuleConfig> getAllowedForMinion(String minionId) {
        List<MinionModuleConfig> result = new ArrayList<>();

        for (MinionModuleConfig config : modulesById.values()) {
            if (config.isAllowedForMinion(minionId)) {
                result.add(config);
            }
        }

        return result;
    }

    public boolean exists(String moduleId) {
        return get(moduleId) != null;
    }

    public int size() {
        return modulesById.size();
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }

    private static String normalizeItemId(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}