package com.heavenage.minions.api;

public class MinionCollectResult {
    public final PlayerMinion minion;
    public final String resourceId;
    public final int collectedAmount;

    public MinionCollectResult(
            PlayerMinion minion,
            String resourceId,
            int collectedAmount
    ) {
        this.minion = minion;
        this.resourceId = resourceId;
        this.collectedAmount = collectedAmount;
    }

    public boolean hasCollected() {
        return collectedAmount > 0;
    }
}