package com.heavenage.minions.api;

public class MinionPickupResult {
    public final boolean success;
    public final String message;

    private MinionPickupResult(
            boolean success,
            String message
    ) {
        this.success = success;
        this.message = message;
    }

    public static MinionPickupResult success(String message) {
        return new MinionPickupResult(true, message);
    }

    public static MinionPickupResult fail(String message) {
        return new MinionPickupResult(false, message);
    }
}