package com.heavenage.minions.components;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class MinionEntityComponent implements Component<EntityStore> {
    private UUID minionUuid;
    private UUID ownerUuid;

    private String minionId;
    private int slot;

    public UUID getMinionUuid() {
        return minionUuid;
    }

    public void setMinionUuid(UUID minionUuid) {
        this.minionUuid = minionUuid;
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    public String getMinionId() {
        return minionId;
    }

    public void setMinionId(String minionId) {
        this.minionId = minionId;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    @Override
    public @Nullable Component<EntityStore> clone() {
        var cloneComponent = new MinionEntityComponent();
        cloneComponent.setMinionId(this.minionId);
        cloneComponent.setSlot(this.slot);
        cloneComponent.setMinionUuid(this.minionUuid);
        cloneComponent.setOwnerUuid(this.ownerUuid);
        return cloneComponent;
    }
}