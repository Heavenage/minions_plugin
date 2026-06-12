package com.heavenage.minions.configs.dto;

import java.util.List;

public class MinionModuleConfigDto {
    public String id;
    public String displayName;
    public String description;
    public String type;

    public String itemId;
    public List<String> allowedMinionIds;
    public List<String> allowedEvolutionIds;

    public double speedMultiplier = 1.0;
    public double storageMultiplier = 1.0;

    public String outputResourceId;
    public double intervalMultiplier = 1.0;
    public int amountPerCycleOverride = -1;
}