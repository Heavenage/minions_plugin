package com.heavenage.minions.services;

import com.hypixel.hytale.server.core.universe.PlayerRef;

public class DefaultMinionSlotService implements MinionSlotService {
    private static final int BASE_SLOTS = 3;

    @Override
    public int getMaxSlots(PlayerRef playerRef) {
        return BASE_SLOTS;
    }
}