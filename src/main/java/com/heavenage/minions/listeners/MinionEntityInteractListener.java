package com.heavenage.minions.listeners;

import com.heavenage.minions.services.MinionInteractionService;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class MinionEntityInteractListener {
    private final MinionInteractionService interactionService;

    public MinionEntityInteractListener(
            MinionInteractionService interactionService
    ) {
        this.interactionService = interactionService;
    }

    public boolean onInteract(
            PlayerRef playerRef,
            Ref<EntityStore> targetRef
    ) {
        return interactionService.interact(
                playerRef,
                targetRef
        );
    }
}