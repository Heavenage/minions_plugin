package com.heavenage.minions.api;

public class MinionUpgradeResult {
    public final boolean upgraded;
    public final String message;
    public final PlayerMinion minion;

    public MinionUpgradeResult(
            boolean upgraded,
            String message,
            PlayerMinion minion
    ) {
        this.upgraded = upgraded;
        this.message = message;
        this.minion = minion;
    }

    public static MinionUpgradeResult success(PlayerMinion minion) {
        return new MinionUpgradeResult(
                true,
                "Minion upgraded to tier " + minion.tier + ".",
                minion
        );
    }

    public static MinionUpgradeResult fail(String message) {
        return new MinionUpgradeResult(
                false,
                message,
                null
        );
    }
}