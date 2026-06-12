package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionConfig;
import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.api.PlayerMinion;
import com.heavenage.minions.components.MinionEntityComponent;
import com.heavenage.minions.entities.MinionEntitySpawnService;
import com.hypixel.hytale.component.*;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3i;

public class MinionPlacementService {
    private final MinionService minionService;
    private final MinionRegistry registry;
    private final MinionEntitySpawnService spawnService;
    private final MinionRuntimeEntityService runtimeEntityService;
    private final ComponentType<EntityStore, MinionEntityComponent> minionEntityType;

    public MinionPlacementService(
            MinionService minionService,
            MinionRegistry registry,
            MinionEntitySpawnService spawnService,
            MinionRuntimeEntityService runtimeEntityService,
            ComponentType<EntityStore, MinionEntityComponent> minionEntityType
    ) {
        this.minionService = minionService;
        this.registry = registry;
        this.spawnService = spawnService;
        this.runtimeEntityService = runtimeEntityService;
        this.minionEntityType = minionEntityType;
    }

    public boolean placeAtPlayerPosition(
            PlayerRef playerRef,
            Store<EntityStore> store,
            String minionId
    ) {
        if (playerRef == null || store == null || minionId == null || minionId.isBlank()) {
            return false;
        }

        MinionConfig config = registry.get(minionId);

        if (config == null) {
            return false;
        }

        if (config.roleId == null || config.roleId.isBlank()) {
            return false;
        }

        int usedSlots = minionService.getUsedSlots(playerRef.getUuid());
        int maxSlots = minionService.getMaxSlots(playerRef);

        if (usedSlots >= maxSlots) {
            return false;
        }

        var playerEntityRef = playerRef.getReference();

        TransformComponent transform = store.getComponent(
                playerEntityRef,
                TransformComponent.getComponentType()
        );

        if (transform == null) {
            return false;
        }

        HeadRotation headRotation = store.getComponent(
                playerEntityRef,
                HeadRotation.getComponentType()
        );

        Vector3d position = new Vector3d(transform.getPosition());

        Vector3f rotation = headRotation == null
                ? new Vector3f(0.0f, 0.0f, 0.0f)
                : new Vector3f(0.0f, headRotation.getRotation().y, 0.0f);

        var spawned = spawnService.spawn(
                store,
                config.roleId,
                position,
                rotation
        );

        if (spawned == null) {
            return false;
        }

        PlayerMinion minion = minionService.placePlacedEntityAndGet(
                playerRef,
                config.id,
                playerRef.getWorldUuid(),
                spawned.entityUuid,
                position.x,
                position.y,
                position.z,
                rotation.y
        );

        if (minion == null) {
            store.removeEntity(
                    spawned.ref,
                    com.hypixel.hytale.component.RemoveReason.REMOVE
            );

            return false;
        }

        MinionEntityComponent component = new MinionEntityComponent();
        component.setMinionUuid(minion.id);
        component.setOwnerUuid(playerRef.getUuid());
        component.setMinionId(minion.minionId);
        component.setSlot(minion.slot);

        store.addComponent(
                spawned.ref,
                minionEntityType,
                component
        );

        runtimeEntityService.registerRuntimeRef(
                minion,
                spawned.ref
        );

        return true;
    }

    public boolean placeAtBlockPosition(
            PlayerRef playerRef,
            Store<EntityStore> store,
            String minionId,
            Vector3i targetBlock
    ) {
        return placeAtBlockPosition(
                playerRef,
                store,
                minionId,
                1,
                "",
                targetBlock
        );
    }

    public boolean queuePlaceAtBlockPosition(
            PlayerRef playerRef,
            CommandBuffer<EntityStore> commandBuffer,
            String minionId,
            int tier,
            String evolutionId,
            Vector3i targetBlock
    ) {
        if (playerRef == null || commandBuffer == null || minionId == null || minionId.isBlank() || targetBlock == null) {
            return false;
        }

        MinionConfig config = registry.get(minionId);

        if (config == null) {
            return false;
        }

        if (config.roleId == null || config.roleId.isBlank()) {
            return false;
        }

        int normalizedTier = Math.max(1, tier);

        if (config.getTier(normalizedTier) == null) {
            return false;
        }

        String normalizedEvolutionId = normalize(evolutionId);

        if (!normalizedEvolutionId.isBlank()
                && config.getEvolution(normalizedEvolutionId) == null) {
            return false;
        }

        int usedSlots = minionService.getUsedSlots(playerRef.getUuid());
        int maxSlots = minionService.getMaxSlots(playerRef);

        if (usedSlots >= maxSlots) {
            return false;
        }

        Ref<EntityStore> playerEntityRef = playerRef.getReference();

        if (playerEntityRef == null || !playerEntityRef.isValid()) {
            return false;
        }

        HeadRotation headRotation = commandBuffer.getComponent(
                playerEntityRef,
                HeadRotation.getComponentType()
        );

        Vector3d position = new Vector3d(
                targetBlock.x + 0.5,
                targetBlock.y + 1.0,
                targetBlock.z + 0.5
        );

        Vector3f rotation = headRotation == null
                ? new Vector3f(0.0f, 0.0f, 0.0f)
                : new Vector3f(0.0f, headRotation.getRotation().y, 0.0f);

        commandBuffer.run(store -> {
            var spawned = spawnService.spawn(
                    store,
                    config.roleId,
                    position,
                    rotation
            );

            if (spawned == null) {
                return;
            }

            PlayerMinion minion = minionService.placePlacedEntityAndGet(
                    playerRef,
                    config.id,
                    normalizedTier,
                    normalizedEvolutionId,
                    playerRef.getWorldUuid(),
                    spawned.entityUuid,
                    position.x,
                    position.y,
                    position.z,
                    rotation.y
            );

            if (minion == null) {
                store.removeEntity(
                        spawned.ref,
                        RemoveReason.REMOVE
                );

                return;
            }

            MinionEntityComponent component = new MinionEntityComponent();
            component.setMinionUuid(minion.id);
            component.setOwnerUuid(playerRef.getUuid());
            component.setMinionId(minion.minionId);
            component.setSlot(minion.slot);

            store.addComponent(
                    spawned.ref,
                    minionEntityType,
                    component
            );

            runtimeEntityService.registerRuntimeRef(
                    minion,
                    spawned.ref
            );
        });

        return true;
    }

    public boolean placeAtBlockPosition(
            PlayerRef playerRef,
            Store<EntityStore> store,
            String minionId,
            int tier,
            String evolutionId,
            Vector3i targetBlock
    ) {
        if (playerRef == null || store == null || minionId == null || minionId.isBlank() || targetBlock == null) {
            return false;
        }

        MinionConfig config = registry.get(minionId);

        if (config == null) {
            return false;
        }

        if (config.roleId == null || config.roleId.isBlank()) {
            return false;
        }

        int normalizedTier = Math.max(1, tier);

        if (config.getTier(normalizedTier) == null) {
            return false;
        }

        String normalizedEvolutionId = normalize(evolutionId);

        if (!normalizedEvolutionId.isBlank()
                && config.getEvolution(normalizedEvolutionId) == null) {
            return false;
        }

        int usedSlots = minionService.getUsedSlots(playerRef.getUuid());
        int maxSlots = minionService.getMaxSlots(playerRef);

        if (usedSlots >= maxSlots) {
            return false;
        }

        var playerEntityRef = playerRef.getReference();

        HeadRotation headRotation = store.getComponent(
                playerEntityRef,
                HeadRotation.getComponentType()
        );

        Vector3d position = new Vector3d(
                targetBlock.x + 0.5,
                targetBlock.y + 1.0,
                targetBlock.z + 0.5
        );

        Vector3f rotation = headRotation == null
                ? new Vector3f(0.0f, 0.0f, 0.0f)
                : new Vector3f(0.0f, headRotation.getRotation().y, 0.0f);

        var spawned = spawnService.spawn(
                store,
                config.roleId,
                position,
                rotation
        );

        if (spawned == null) {
            return false;
        }

        PlayerMinion minion = minionService.placePlacedEntityAndGet(
                playerRef,
                config.id,
                normalizedTier,
                normalizedEvolutionId,
                playerRef.getWorldUuid(),
                spawned.entityUuid,
                position.x,
                position.y,
                position.z,
                rotation.y
        );

        if (minion == null) {
            store.removeEntity(
                    spawned.ref,
                    com.hypixel.hytale.component.RemoveReason.REMOVE
            );

            return false;
        }

        MinionEntityComponent component = new MinionEntityComponent();
        component.setMinionUuid(minion.id);
        component.setOwnerUuid(playerRef.getUuid());
        component.setMinionId(minion.minionId);
        component.setSlot(minion.slot);

        store.addComponent(
                spawned.ref,
                minionEntityType,
                component
        );

        runtimeEntityService.registerRuntimeRef(
                minion,
                spawned.ref
        );

        return true;
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}