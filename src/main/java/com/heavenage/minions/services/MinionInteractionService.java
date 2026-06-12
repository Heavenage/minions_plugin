package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionCollectResult;
import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.components.MinionEntityComponent;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class MinionInteractionService {
    private final MinionService minionService;
    private final ComponentType<EntityStore, MinionEntityComponent> minionEntityType;

    public MinionInteractionService(
            MinionService minionService,
            ComponentType<EntityStore, MinionEntityComponent> minionEntityType
    ) {
        this.minionService = minionService;
        this.minionEntityType = minionEntityType;
    }

    public boolean interact(
            PlayerRef playerRef,
            Ref<EntityStore> targetRef
    ) {
        if (playerRef == null || targetRef == null || !targetRef.isValid()) {
            return false;
        }

        Store<EntityStore> store = targetRef.getStore();

        MinionEntityComponent minionComp = store.getComponent(
                targetRef,
                minionEntityType
        );

        if (minionComp == null) {
            return false;
        }

        if (!playerRef.getUuid().equals(minionComp.getOwnerUuid())) {
            playerRef.sendMessage(Message.raw("This is not your minion."));
            return true;
        }

        MinionCollectResult result = minionService.collect(
                playerRef,
                minionComp.getSlot()
        );

        if (result == null) {
            playerRef.sendMessage(Message.raw("Minion data not found."));
            return true;
        }

        if (!result.hasCollected()) {
            playerRef.sendMessage(Message.raw("Minion storage is empty."));
            return true;
        }

        playerRef.sendMessage(Message.raw(
                "Collected "
                        + result.collectedAmount
                        + " "
                        + result.resourceId
                        + " from "
                        + minionComp.getMinionId()
                        + "."
        ));

        return true;
    }
}