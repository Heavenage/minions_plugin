package com.heavenage.minions.entities;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.UUID;

public class SpawnedMinionEntity {
    public final Ref<EntityStore> ref;
    public final UUID entityUuid;

    public SpawnedMinionEntity(
            Ref<EntityStore> ref,
            UUID entityUuid
    ) {
        this.ref = ref;
        this.entityUuid = entityUuid;
    }
}