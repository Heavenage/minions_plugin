package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionConfig;
import com.heavenage.minions.api.PlayerMinion;
import com.heavenage.minions.components.MinionEntityComponent;
import com.heavenage.minions.entities.MinionEntitySpawnService;
import com.heavenage.minions.storage.MinionRepository;
import com.hypixel.hytale.component.*;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.NPCPlugin;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MinionRuntimeEntityService {
    private final MinionRegistry registry;
    private final MinionRepository repository;
    private final MinionEntitySpawnService spawnService;
    private final ComponentType<EntityStore, MinionEntityComponent> minionEntityType;

    private final Map<UUID, Ref<EntityStore>> runtimeRefsByMinionId = new ConcurrentHashMap<>();

    public MinionRuntimeEntityService(
            MinionRegistry registry,
            MinionRepository repository,
            MinionEntitySpawnService spawnService,
            ComponentType<EntityStore, MinionEntityComponent> minionEntityType
    ) {
        this.registry = registry;
        this.repository = repository;
        this.spawnService = spawnService;
        this.minionEntityType = minionEntityType;
    }

    public void spawnPlayerMinions(
            PlayerRef playerRef,
            World world,
            Store<EntityStore> store
    ) {
        if (playerRef == null || world == null || store == null) {
            return;
        }

        for (PlayerMinion minion : repository.findByPlayer(playerRef.getUuid())) {
            spawnMinion(playerRef, world, store, minion);
        }
    }

    public void despawnPlayerMinions(UUID playerUuid) {
        if (playerUuid == null) {
            return;
        }

        for (PlayerMinion minion : repository.findByPlayer(playerUuid)) {
            despawnMinion(minion);
        }
    }

    public void registerRuntimeRef(
            PlayerMinion minion,
            Ref<EntityStore> entityRef
    ) {
        if (minion == null || entityRef == null) {
            return;
        }

        runtimeRefsByMinionId.put(minion.id, entityRef);
    }

    private void spawnMinion(
            PlayerRef playerRef,
            World world,
            Store<EntityStore> store,
            PlayerMinion minion
    ) {
        if (minion == null) {
            return;
        }

        if (runtimeRefsByMinionId.containsKey(minion.id)) {
            return;
        }

        MinionConfig config = registry.get(minion.minionId);

        if (config == null || config.roleId == null || config.roleId.isBlank()) {
            return;
        }

        Vector3d position = new Vector3d(
                minion.x,
                minion.y,
                minion.z
        );

        Vector3f rotation = new Vector3f(
                0.0f,
                minion.yaw,
                0.0f
        );

        var spawned = spawnService.spawn(
                store,
                config.roleId,
                position,
                rotation
        );

        if (spawned == null) {
            return;
        }

        minion.worldUuid = playerRef.getWorldUuid();
        minion.entityUuid = spawned.entityUuid;

        repository.saveMinion(minion);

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

        runtimeRefsByMinionId.put(minion.id, spawned.ref);
    }

    private void despawnMinion(PlayerMinion minion) {
        if (minion == null) {
            return;
        }

        Ref<EntityStore> ref = runtimeRefsByMinionId.remove(minion.id);

        if (ref == null || !ref.isValid()) {
            minion.entityUuid = null;
            repository.saveMinion(minion);
            return;
        }

        Store<EntityStore> store = ref.getStore();
        store.removeEntity(
                ref,
                RemoveReason.REMOVE
        );

        minion.entityUuid = null;
        repository.saveMinion(minion);
    }

    public boolean removePlayerMinion(
            PlayerRef playerRef,
            int slot
    ) {
        if (playerRef == null || slot < 0) {
            return false;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), slot)
                .orElse(null);

        if (minion == null) {
            return false;
        }

        despawnMinion(minion);

        return repository.deleteMinion(
                playerRef.getUuid(),
                slot
        );
    }
}