package com.heavenage.minions.inventory;

public class MinionResourceItemConfig {
    public final String resourceId;
    public final String itemId;

    public MinionResourceItemConfig(
            String resourceId,
            String itemId
    ) {
        this.resourceId = normalize(resourceId);
        this.itemId = itemId == null ? "" : itemId.trim();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}