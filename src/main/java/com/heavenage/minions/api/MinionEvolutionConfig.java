package com.heavenage.minions.api;

public class MinionEvolutionConfig {
    public final String id;
    public final String displayName;
    public final String description;
    public final String outputResourceId;

    public final double intervalMultiplier;
    public final double amountPerCycleMultiplier;
    public final double storageMultiplier;

    public MinionEvolutionConfig(
            String id,
            String displayName,
            String description,
            String outputResourceId,
            double intervalMultiplier,
            double amountPerCycleMultiplier,
            double storageMultiplier
    ) {
        this.id = normalize(id);
        this.displayName = displayName == null || displayName.isBlank()
                ? this.id
                : displayName.trim();

        this.description = description == null
                ? ""
                : description.trim();

        this.outputResourceId = normalize(outputResourceId);

        this.intervalMultiplier = intervalMultiplier <= 0.0
                ? 1.0
                : intervalMultiplier;

        this.amountPerCycleMultiplier = amountPerCycleMultiplier <= 0.0
                ? 1.0
                : amountPerCycleMultiplier;

        this.storageMultiplier = storageMultiplier <= 0.0
                ? 1.0
                : storageMultiplier;
    }

    public boolean isValid() {
        return id != null
                && !id.isBlank()
                && outputResourceId != null
                && !outputResourceId.isBlank();
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}