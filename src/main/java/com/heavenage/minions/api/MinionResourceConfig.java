package com.heavenage.minions.api;

public class MinionResourceConfig {
    public final String id;
    public final String itemId;
    public final String displayNameKey;

    public MinionResourceConfig(
            String id,
            String itemId,
            String displayNameKey
    ) {
        this.id = normalize(id);
        this.itemId = itemId == null ? "" : itemId.trim();
        this.displayNameKey = displayNameKey == null ? "" : displayNameKey.trim();
    }

    public boolean isValid() {
        return id != null
                && !id.isBlank()
                && itemId != null
                && !itemId.isBlank();
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}