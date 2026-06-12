package com.heavenage.minions.api;

public class MinionProductionStats {
    public final String resourceId;
    public final int amountPerCycle;
    public final int maxStorage;
    public final long intervalMs;

    public MinionProductionStats(
            String resourceId,
            int amountPerCycle,
            int maxStorage,
            long intervalMs
    ) {
        this.resourceId = resourceId;
        this.amountPerCycle = Math.max(1, amountPerCycle);
        this.maxStorage = Math.max(1, maxStorage);
        this.intervalMs = Math.max(1L, intervalMs);
    }
}