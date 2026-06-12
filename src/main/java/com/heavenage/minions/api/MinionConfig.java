package com.heavenage.minions.api;

import java.util.Comparator;
import java.util.List;

public class MinionConfig {
    public final String id;
    public final String displayName;
    public final String resourceId;
    public final String roleId;
    public final String itemId;

    public final int evolutionUnlockTier;
    public final List<MinionEvolutionConfig> evolutions;

    public final List<MinionTierConfig> tiers;

    public MinionConfig(
            String id,
            String displayName,
            String resourceId,
            String roleId,
            String itemId,
            int evolutionUnlockTier,
            List<MinionEvolutionConfig> evolutions,
            List<MinionTierConfig> tiers
    ) {
        this.id = normalize(id);
        this.displayName = displayName == null ? id : displayName;
        this.resourceId = normalize(resourceId);
        this.roleId = roleId == null ? "" : roleId.trim();
        this.itemId = itemId == null ? "" : itemId.trim();

        this.evolutionUnlockTier = Math.max(0, evolutionUnlockTier);

        this.evolutions = evolutions == null
                ? List.of()
                : evolutions.stream()
                .filter(e -> e != null && e.isValid())
                .toList();

        this.tiers = tiers == null
                ? List.of()
                : tiers.stream()
                .sorted(Comparator.comparingInt(x -> x.tier))
                .toList();
    }

    public MinionTierConfig getTier(int tier) {
        for (MinionTierConfig config : tiers) {
            if (config.tier == tier) {
                return config;
            }
        }

        return null;
    }

    public MinionEvolutionConfig getEvolution(String evolutionId) {
        if (evolutionId == null || evolutionId.isBlank()) {
            return null;
        }

        String normalized = normalize(evolutionId);

        for (MinionEvolutionConfig evolution : evolutions) {
            if (evolution.id.equals(normalized)) {
                return evolution;
            }
        }

        return null;
    }

    public boolean hasEvolutions() {
        return !evolutions.isEmpty();
    }

    public boolean isEvolutionUnlocked(int tier) {
        return evolutionUnlockTier > 0
                && tier >= evolutionUnlockTier
                && hasEvolutions();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}