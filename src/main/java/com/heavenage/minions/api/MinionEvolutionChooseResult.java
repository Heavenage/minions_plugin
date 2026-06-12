package com.heavenage.minions.api;

public class MinionEvolutionChooseResult {
    public final boolean success;
    public final String message;

    private MinionEvolutionChooseResult(
            boolean success,
            String message
    ) {
        this.success = success;
        this.message = message;
    }

    public static MinionEvolutionChooseResult success(String message) {
        return new MinionEvolutionChooseResult(
                true,
                message
        );
    }

    public static MinionEvolutionChooseResult fail(String message) {
        return new MinionEvolutionChooseResult(
                false,
                message
        );
    }
}