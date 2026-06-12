package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionConfig;
import com.heavenage.minions.api.MinionEvolutionConfig;
import com.heavenage.minions.api.MinionModuleConfig;
import com.heavenage.minions.api.MinionProductionStats;
import com.heavenage.minions.api.MinionTierConfig;
import com.heavenage.minions.api.PlayerMinion;

public class MinionProductionCalculator {
    private final MinionRegistry minionRegistry;
    private final MinionModuleRegistry moduleRegistry;

    public MinionProductionCalculator(
            MinionRegistry minionRegistry,
            MinionModuleRegistry moduleRegistry
    ) {
        this.minionRegistry = minionRegistry;
        this.moduleRegistry = moduleRegistry;
    }

    public MinionProductionStats calculateStats(PlayerMinion minion) {
        if (minion == null) {
            return null;
        }

        MinionConfig config = minionRegistry.get(minion.minionId);

        if (config == null) {
            return null;
        }

        MinionTierConfig tier = config.getTier(minion.tier);

        if (tier == null) {
            return null;
        }

        String resourceId = config.resourceId;
        int amountPerCycle = tier.amountPerCycle;
        int maxStorage = tier.maxStorage;
        double intervalSeconds = tier.intervalSeconds;

        MinionEvolutionConfig evolution = config.getEvolution(minion.evolutionId);

        if (evolution != null) {
            resourceId = evolution.outputResourceId;
            intervalSeconds = intervalSeconds * evolution.intervalMultiplier;
            amountPerCycle = Math.max(
                    1,
                    (int)Math.ceil(amountPerCycle * evolution.amountPerCycleMultiplier)
            );
            maxStorage = Math.max(
                    1,
                    (int)Math.ceil(maxStorage * evolution.storageMultiplier)
            );
        }

        MinionModuleConfig module = moduleRegistry.get(minion.moduleId);

        if (module != null) {
            switch (module.type) {
                case Speed -> intervalSeconds = intervalSeconds / module.speedMultiplier;

                case Storage -> maxStorage = (int)Math.ceil(maxStorage * module.storageMultiplier);

                case Output -> {
                    if (module.isOutputModule()) {
                        resourceId = module.outputResourceId;
                    }

                    intervalSeconds = intervalSeconds * module.intervalMultiplier;

                    if (module.amountPerCycleOverride > 0) {
                        amountPerCycle = module.amountPerCycleOverride;
                    }
                }
            }
        }

        long intervalMs = (long)Math.ceil(intervalSeconds * 1000.0);

        return new MinionProductionStats(
                resourceId,
                amountPerCycle,
                maxStorage,
                intervalMs
        );
    }
}