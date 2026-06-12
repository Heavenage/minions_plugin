package com.heavenage.minions.api;

import java.util.UUID;

public class PlayerMinion {
    public final UUID id;
    public final UUID playerUuid;

    public int slot;
    public String minionId;
    public int tier;

    public UUID worldUuid;
    public UUID entityUuid;

    public double x;
    public double y;
    public double z;
    public float yaw;

    public int storedAmount;
    public long lastCalculatedAtMs;

    public String moduleId;
    public String evolutionId;

    public PlayerMinion(
            UUID id,
            UUID playerUuid,
            int slot,
            String minionId,
            int tier,
            UUID worldUuid,
            UUID entityUuid,
            double x,
            double y,
            double z,
            float yaw,
            int storedAmount,
            long lastCalculatedAtMs
    ) {
        this(
                id,
                playerUuid,
                slot,
                minionId,
                tier,
                worldUuid,
                entityUuid,
                x,
                y,
                z,
                yaw,
                storedAmount,
                lastCalculatedAtMs,
                "",
                ""
        );
    }

    public PlayerMinion(
            UUID id,
            UUID playerUuid,
            int slot,
            String minionId,
            int tier,
            UUID worldUuid,
            UUID entityUuid,
            double x,
            double y,
            double z,
            float yaw,
            int storedAmount,
            long lastCalculatedAtMs,
            String moduleId,
            String evolutionId
    ) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.slot = slot;
        this.minionId = normalize(minionId);
        this.tier = tier;
        this.worldUuid = worldUuid;
        this.entityUuid = entityUuid;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.storedAmount = storedAmount;
        this.lastCalculatedAtMs = lastCalculatedAtMs;
        this.moduleId = normalize(moduleId);
        this.evolutionId = normalize(evolutionId);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}