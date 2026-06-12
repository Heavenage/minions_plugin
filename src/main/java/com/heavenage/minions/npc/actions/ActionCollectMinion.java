package com.heavenage.minions.npc.actions;

import com.heavenage.minions.MinionApi;
import com.heavenage.minions.npc.builders.BuilderActionCollectMinion;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.corecomponents.ActionBase;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.sensorinfo.InfoProvider;

import javax.annotation.Nonnull;

public class ActionCollectMinion extends ActionBase {
    public ActionCollectMinion(@Nonnull BuilderActionCollectMinion builder) {
        super(builder);
    }

    @Override
    public boolean canExecute(
            @Nonnull Ref<EntityStore> ref,
            @Nonnull Role role,
            InfoProvider sensorInfo,
            double dt,
            @Nonnull Store<EntityStore> store
    ) {
        return super.canExecute(ref, role, sensorInfo, dt, store)
                && role.getStateSupport().getInteractionIterationTarget() != null;
    }

    @Override
    public boolean execute(
            @Nonnull Ref<EntityStore> ref,
            @Nonnull Role role,
            InfoProvider sensorInfo,
            double dt,
            @Nonnull Store<EntityStore> store
    ) {
        super.execute(ref, role, sensorInfo, dt, store);

        Ref<EntityStore> playerReference = role
                .getStateSupport()
                .getInteractionIterationTarget();

        if (playerReference == null) {
            return false;
        }

        PlayerRef playerRef = store.getComponent(
                playerReference,
                PlayerRef.getComponentType()
        );

        if (playerRef == null) {
            return false;
        }

        return MinionApi
                .getInteractionService()
                .interact(playerRef, ref);
    }
}