package com.heavenage.minions.entities;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Rotation3fc;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.hypixel.hytale.server.npc.asset.builder.Builder;
import com.hypixel.hytale.server.npc.asset.builder.BuilderInfo;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.spawning.ISpawnableWithModel;
import com.hypixel.hytale.server.spawning.SpawningContext;
import it.unimi.dsi.fastutil.Pair;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;

import javax.annotation.Nullable;

public class MinionEntitySpawnService {
    public SpawnedMinionEntity spawn(
            Store<EntityStore> store,
            String roleId,
            Vector3d position,
            Vector3f rotation
    ) {
        NPCPlugin npcPlugin = NPCPlugin.get();

        BuilderInfo roleInfo = requireRoleInfo(roleId);
        int roleIndex = roleInfo.getIndex();

        npcPlugin.forceValidation(roleIndex);

        if (!npcPlugin.testAndValidateRole(roleInfo)) {
            HytaleLogger.getLogger().atSevere().log("NPC role validation failed: " + roleId);
            throw new IllegalArgumentException("NPC role validation failed: " + roleId);
        }

        Builder<Role> roleBuilder = npcPlugin.tryGetCachedValidRole(roleIndex);

        if (roleBuilder == null) {
            HytaleLogger.getLogger().atSevere().log("Can't find cached role builder: " + roleId);
            throw new IllegalArgumentException("Can't find cached role builder: " + roleId);
        }

        if (!(roleBuilder instanceof ISpawnableWithModel spawnable)) {
            HytaleLogger.getLogger().atSevere().log("Role builder must support ISpawnableWithModel: " + roleId);
            throw new IllegalArgumentException("Role builder must support ISpawnableWithModel: " + roleId);
        }

        if (!roleBuilder.isSpawnable()) {
            HytaleLogger.getLogger().atSevere().log("Abstract role templates cannot be spawned directly: " + roleId);
            throw new IllegalArgumentException("Abstract role templates cannot be spawned directly: " + roleId);
        }

        SpawningContext spawningContext = new SpawningContext();

        if (!spawningContext.setSpawnable(spawnable)) {
            HytaleLogger.getLogger().atSevere().log("Can't set spawnable role builder: " + roleId);
            throw new IllegalArgumentException("Can't set spawnable role builder: " + roleId);
        }

        var model = spawningContext.getModel();

        var rot = new Rotation3f(rotation.x, rotation.y, rotation.z);

        Pair<Ref<EntityStore>, NPCEntity> npcPair = npcPlugin.spawnEntity(
                store,
                roleIndex,
                position,
                rot,
                model,
                null
        );

        Ref<EntityStore> npcRef = npcPair.first();
        NPCEntity npc = npcPair.second();

        TransformComponent transform = store.getComponent(
                npcRef,
                TransformComponent.getComponentType()
        );

        if (transform != null) {
            npc.saveLeashInformation(
                    transform.getPosition(),
                    transform.getRotation()
            );
        }

        UUIDComponent uuidComponent = store.getComponent(
                npcRef,
                UUIDComponent.getComponentType()
        );

        return new SpawnedMinionEntity(
                npcRef,
                uuidComponent.getUuid()
        );
    }

    private BuilderInfo requireRoleInfo(String roleId) {
        BuilderInfo roleInfo = resolveRoleInfo(roleId);

        if (roleInfo == null) {
            HytaleLogger.getLogger().atSevere().log("NPC role not found: " + roleId);
            throw new IllegalArgumentException("NPC role not found: " + roleId);
        }

        return roleInfo;
    }

    @Nullable
    private BuilderInfo resolveRoleInfo(String roleId) {
        if (roleId == null || roleId.isBlank()) {
            return null;
        }

        NPCPlugin npcPlugin = NPCPlugin.get();

        int index = npcPlugin.getIndex(roleId);

        if (index == Integer.MIN_VALUE) {
            return null;
        }

        return npcPlugin.getRoleBuilderInfo(index);
    }
}