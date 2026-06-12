package com.heavenage.minions.api;

public class MinionModuleInstallResult {
    public final boolean success;
    public final String message;

    private MinionModuleInstallResult(
            boolean success,
            String message
    ) {
        this.success = success;
        this.message = message;
    }

    public static MinionModuleInstallResult success(String message) {
        return new MinionModuleInstallResult(
                true,
                message
        );
    }

    public static MinionModuleInstallResult fail(String message) {
        return new MinionModuleInstallResult(
                false,
                message
        );
    }
}