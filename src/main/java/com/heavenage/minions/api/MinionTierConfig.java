package com.heavenage.minions.api;

public class MinionTierConfig {
    public final int tier;
    public final int intervalSeconds;
    public final int amountPerCycle;
    public final int maxStorage;
    public final int upgradeCostAmount;

    public MinionTierConfig(
            int tier,
            int intervalSeconds,
            int amountPerCycle,
            int maxStorage,
            String upgradeCostResourceId,
            int upgradeCostAmount
    ) {
        this.tier = tier;
        this.intervalSeconds = intervalSeconds;
        this.amountPerCycle = amountPerCycle;
        this.maxStorage = maxStorage;
        this.upgradeCostAmount = Math.max(0, upgradeCostAmount);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}