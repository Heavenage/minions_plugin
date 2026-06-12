package com.heavenage.minions.api;

public class AvailableMinionModule {
    public final MinionModuleConfig config;
    public final int amountInInventory;

    public AvailableMinionModule(
            MinionModuleConfig config,
            int amountInInventory
    ) {
        this.config = config;
        this.amountInInventory = Math.max(0, amountInInventory);
    }
}