package com.heavenage.minions.api;

public class MinionUpgradeCost {
    public final String resourceId;
    public final int amount;

    public MinionUpgradeCost(
            String resourceId,
            int amount
    ) {
        this.resourceId = normalize(resourceId);
        this.amount = Math.max(0, amount);
    }

    public boolean isFree() {
        return amount <= 0;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}