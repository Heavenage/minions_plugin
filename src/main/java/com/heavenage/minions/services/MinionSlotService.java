package com.heavenage.minions.services;

import com.hypixel.hytale.server.core.universe.PlayerRef;

public interface MinionSlotService {
    int getMaxSlots(PlayerRef playerRef);
}