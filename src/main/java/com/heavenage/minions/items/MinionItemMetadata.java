package com.heavenage.minions.items;

public class MinionItemMetadata {
    public String minionId;
    public int tier;
    public String evolutionId;

    public MinionItemMetadata() {
    }

    public MinionItemMetadata(
            String minionId,
            int tier,
            String evolutionId
    ) {
        this.minionId = normalize(minionId);
        this.tier = Math.max(1, tier);
        this.evolutionId = normalize(evolutionId);
    }

    public boolean isValid() {
        return minionId != null && !minionId.isBlank() && tier > 0;
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}