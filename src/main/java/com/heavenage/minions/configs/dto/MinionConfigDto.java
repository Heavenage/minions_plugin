package com.heavenage.minions.configs.dto;

import java.util.ArrayList;
import java.util.List;

public class MinionConfigDto {
    public String id;
    public String displayName;
    public String resourceId;
    public String roleId;
    public String itemId;

    public int evolutionUnlockTier;
    public List<MinionEvolutionConfigDto> evolutions = new ArrayList<>();

    public List<MinionTierConfigDto> tiers = new ArrayList<>();
}