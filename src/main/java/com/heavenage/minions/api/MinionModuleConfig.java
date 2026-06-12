package com.heavenage.minions.api;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MinionModuleConfig {
    public final String id;
    public final String displayName;
    public final String description;
    public final MinionModuleType type;

    public final String itemId;
    public final Set<String> allowedMinionIds;
    public final Set<String> allowedEvolutionIds;

    public final double speedMultiplier;
    public final double storageMultiplier;

    public final String outputResourceId;
    public final double intervalMultiplier;
    public final int amountPerCycleOverride;

    public MinionModuleConfig(
            String id,
            String displayName,
            String description,
            MinionModuleType type,
            String itemId,
            Set<String> allowedMinionIds,
            Set<String> allowedEvolutionIds,
            double speedMultiplier,
            double storageMultiplier,
            String outputResourceId,
            double intervalMultiplier,
            int amountPerCycleOverride
    ) {
        this.id = normalize(id);

        this.displayName = displayName == null || displayName.isBlank()
                ? id
                : displayName.trim();

        this.description = description == null
                ? ""
                : description.trim();

        this.type = type;

        this.itemId = itemId == null
                ? ""
                : itemId.trim();

        this.allowedMinionIds = normalizeAllowedMinionIds(allowedMinionIds);
        this.allowedEvolutionIds = normalizeAllowedEvolutionIds(allowedEvolutionIds);

        this.speedMultiplier = speedMultiplier <= 0.0
                ? 1.0
                : speedMultiplier;

        this.storageMultiplier = storageMultiplier <= 0.0
                ? 1.0
                : storageMultiplier;

        this.outputResourceId = normalize(outputResourceId);

        this.intervalMultiplier = intervalMultiplier <= 0.0
                ? 1.0
                : intervalMultiplier;

        this.amountPerCycleOverride = amountPerCycleOverride;
    }

    public boolean isAllowedForEvolution(String evolutionId) {
        if (allowedEvolutionIds.contains("*")) {
            return true;
        }

        String normalized = normalize(evolutionId);

        if (normalized.isBlank()) {
            normalized = "none";
        }

        return allowedEvolutionIds.contains(normalized);
    }

    private static Set<String> normalizeAllowedEvolutionIds(Set<String> values) {
        if (values == null || values.isEmpty()) {
            return Set.of("*");
        }

        Set<String> result = new HashSet<>();

        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }

            result.add(normalize(value));
        }

        if (result.isEmpty()) {
            result.add("*");
        }

        return Collections.unmodifiableSet(result);
    }

    public boolean isAllowedForMinion(String minionId) {
        if (allowedMinionIds.contains("*")) {
            return true;
        }

        return allowedMinionIds.contains(normalize(minionId));
    }

    public boolean isOutputModule() {
        return type == MinionModuleType.Output
                && outputResourceId != null
                && !outputResourceId.isBlank();
    }

    private static Set<String> normalizeAllowedMinionIds(Set<String> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> result = new HashSet<>();

        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }

            result.add(normalize(value));
        }

        return Collections.unmodifiableSet(result);
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}