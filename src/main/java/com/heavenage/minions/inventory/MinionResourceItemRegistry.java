package com.heavenage.minions.inventory;

import java.util.HashMap;
import java.util.Map;

public class MinionResourceItemRegistry {
    private final Map<String, String> resourceToItemId = new HashMap<>();

    public void register(
            String resourceId,
            String itemId
    ) {
        if (resourceId == null || resourceId.isBlank()) {
            return;
        }

        if (itemId == null || itemId.isBlank()) {
            return;
        }

        resourceToItemId.put(
                normalize(resourceId),
                itemId.trim()
        );
    }

    public String getItemId(String resourceId) {
        if (resourceId == null || resourceId.isBlank()) {
            return null;
        }

        return resourceToItemId.get(normalize(resourceId));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}