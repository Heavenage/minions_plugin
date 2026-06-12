package com.heavenage.minions.storage;

import com.heavenage.database.databases.DatabaseManager;
import com.heavenage.minions.api.PlayerMinion;
import com.hypixel.hytale.logger.HytaleLogger;
import io.ebean.SqlRow;
import io.ebean.Transaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PostgresMinionRepository implements MinionRepository {
    private static final HytaleLogger logger = HytaleLogger.getLogger();

    @Override
    public Optional<PlayerMinion> findByPlayerAndSlot(UUID playerUuid, int slot) {
        if (playerUuid == null || slot < 0) {
            return Optional.empty();
        }

        var db = DatabaseManager.GetSharedDatabase();

        try {
            SqlRow row = db.sqlQuery("""
                            SELECT *
                            FROM player_minions
                            WHERE player_uuid = :playerUuid
                              AND slot_index = :slot
                            LIMIT 1
                            """)
                    .setParameter("playerUuid", playerUuid)
                    .setParameter("slot", slot)
                    .findOne();

            return Optional.ofNullable(fromRow(row));
        } catch (Exception ex) {
            logger.atSevere()
                    .withCause(ex)
                    .log("Failed to find minion for player %s slot %s", playerUuid, slot);

            return Optional.empty();
        }
    }

    @Override
    public List<PlayerMinion> findByPlayer(UUID playerUuid) {
        List<PlayerMinion> result = new ArrayList<>();

        if (playerUuid == null) {
            return result;
        }

        var db = DatabaseManager.GetSharedDatabase();

        try {
            List<SqlRow> rows = db.sqlQuery("""
                            SELECT *
                            FROM player_minions
                            WHERE player_uuid = :playerUuid
                            ORDER BY slot_index ASC
                            """)
                    .setParameter("playerUuid", playerUuid)
                    .findList();

            for (SqlRow row : rows) {
                PlayerMinion minion = fromRow(row);

                if (minion != null) {
                    result.add(minion);
                }
            }

            result.sort(Comparator.comparingInt(x -> x.slot));
        } catch (Exception ex) {
            logger.atSevere()
                    .withCause(ex)
                    .log("Failed to find minions for player %s", playerUuid);
        }

        return result;
    }

    @Override
    public void saveMinion(PlayerMinion minion) {
        if (minion == null || minion.id == null || minion.playerUuid == null) {
            return;
        }

        var db = DatabaseManager.GetSharedDatabase();

        try (Transaction t = db.beginTransaction()) {
            db.sqlUpdate("""
                            INSERT INTO player_minions (
                                id,
                                player_uuid,
                                slot_index,
                                minion_id,
                                tier,
                                evolution_id,
                                module_id,
                                world_uuid,
                                entity_uuid,
                                x,
                                y,
                                z,
                                yaw,
                                stored_amount,
                                last_calculated_at_ms,
                                created_at,
                                updated_at
                            )
                            VALUES (
                                :id,
                                :playerUuid,
                                :slot,
                                :minionId,
                                :tier,
                                :evolutionId,
                                :moduleId,
                                :worldUuid,
                                :entityUuid,
                                :x,
                                :y,
                                :z,
                                :yaw,
                                :storedAmount,
                                :lastCalculatedAtMs,
                                NOW(),
                                NOW()
                            )
                            ON CONFLICT (player_uuid, slot_index)
                            DO UPDATE SET
                                id = EXCLUDED.id,
                                minion_id = EXCLUDED.minion_id,
                                tier = EXCLUDED.tier,
                                evolution_id = EXCLUDED.evolution_id,
                                module_id = EXCLUDED.module_id,
                                world_uuid = EXCLUDED.world_uuid,
                                entity_uuid = EXCLUDED.entity_uuid,
                                x = EXCLUDED.x,
                                y = EXCLUDED.y,
                                z = EXCLUDED.z,
                                yaw = EXCLUDED.yaw,
                                stored_amount = EXCLUDED.stored_amount,
                                last_calculated_at_ms = EXCLUDED.last_calculated_at_ms,
                                updated_at = NOW()
                            """)
                    .setParameter("id", minion.id)
                    .setParameter("playerUuid", minion.playerUuid)
                    .setParameter("slot", minion.slot)
                    .setParameter("minionId", normalize(minion.minionId))
                    .setParameter("tier", minion.tier)
                    .setParameter("evolutionId", normalizeNullable(minion.evolutionId))
                    .setParameter("moduleId", normalizeNullable(minion.moduleId))
                    .setParameter("worldUuid", minion.worldUuid)
                    .setParameter("entityUuid", minion.entityUuid)
                    .setParameter("x", minion.x)
                    .setParameter("y", minion.y)
                    .setParameter("z", minion.z)
                    .setParameter("yaw", minion.yaw)
                    .setParameter("storedAmount", minion.storedAmount)
                    .setParameter("lastCalculatedAtMs", minion.lastCalculatedAtMs)
                    .execute();

            t.commit();
        } catch (Exception ex) {
            logger.atSevere()
                    .withCause(ex)
                    .log("Failed to save minion %s for player %s slot %s", minion.id, minion.playerUuid, minion.slot);
        }
    }

    @Override
    public boolean deleteMinion(UUID playerUuid, int slot) {
        if (playerUuid == null || slot < 0) {
            return false;
        }

        var db = DatabaseManager.GetSharedDatabase();

        try (Transaction t = db.beginTransaction()) {
            int deleted = db.sqlUpdate("""
                            DELETE FROM player_minions
                            WHERE player_uuid = :playerUuid
                              AND slot_index = :slot
                            """)
                    .setParameter("playerUuid", playerUuid)
                    .setParameter("slot", slot)
                    .execute();

            t.commit();

            return deleted > 0;
        } catch (Exception ex) {
            logger.atSevere()
                    .withCause(ex)
                    .log("Failed to delete minion for player %s slot %s", playerUuid, slot);

            return false;
        }
    }

    @Override
    public void load() {
        createTableIfNeeded();
    }

    @Override
    public void save() {
        // DB repository saves immediately.
    }

    private void createTableIfNeeded() {
        var db = DatabaseManager.GetSharedDatabase();

        try (Transaction t = db.beginTransaction()) {
            db.sqlUpdate("""
                            CREATE TABLE IF NOT EXISTS player_minions (
                                id UUID PRIMARY KEY,
                                player_uuid UUID NOT NULL,
                                slot_index INTEGER NOT NULL,
                                minion_id TEXT NOT NULL,
                                tier INTEGER NOT NULL,
                                evolution_id TEXT NULL,
                                module_id TEXT NULL,
                                world_uuid UUID NULL,
                                entity_uuid UUID NULL,
                                x DOUBLE PRECISION NOT NULL,
                                y DOUBLE PRECISION NOT NULL,
                                z DOUBLE PRECISION NOT NULL,
                                yaw REAL NOT NULL,
                                stored_amount INTEGER NOT NULL,
                                last_calculated_at_ms BIGINT NOT NULL,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                CONSTRAINT uq_player_minions_player_slot UNIQUE (player_uuid, slot_index)
                            )
                            """)
                    .execute();

            db.sqlUpdate("""
                            CREATE INDEX IF NOT EXISTS ix_player_minions_player_uuid
                            ON player_minions (player_uuid)
                            """)
                    .execute();

            t.commit();
        } catch (Exception ex) {
            logger.atSevere()
                    .withCause(ex)
                    .log("Failed to create player_minions table");
        }
    }

    private PlayerMinion fromRow(SqlRow row) {
        if (row == null) {
            return null;
        }

        UUID id = getUuid(row, "id");
        UUID playerUuid = getUuid(row, "player_uuid");

        if (id == null || playerUuid == null) {
            return null;
        }

        return new PlayerMinion(
                id,
                playerUuid,
                getInt(row, "slot_index", 0),
                getString(row, "minion_id", ""),
                getInt(row, "tier", 1),
                getUuid(row, "world_uuid"),
                getUuid(row, "entity_uuid"),
                getDouble(row, "x", 0.0),
                getDouble(row, "y", 0.0),
                getDouble(row, "z", 0.0),
                getFloat(row, "yaw", 0.0f),
                getInt(row, "stored_amount", 0),
                getLong(row, "last_calculated_at_ms", 0L),
                getString(row, "module_id", ""),
                getString(row, "evolution_id", "")
        );
    }

    private static UUID getUuid(SqlRow row, String key) {
        Object value = row.get(key);

        if (value == null) {
            return null;
        }

        if (value instanceof UUID uuid) {
            return uuid;
        }

        String text = value.toString();

        if (text.isBlank()) {
            return null;
        }

        return UUID.fromString(text);
    }

    private static String getString(SqlRow row, String key, String fallback) {
        Object value = row.get(key);

        if (value == null) {
            return fallback;
        }

        return value.toString();
    }

    private static int getInt(SqlRow row, String key, int fallback) {
        Object value = row.get(key);

        if (value == null) {
            return fallback;
        }

        if (value instanceof Number number) {
            return number.intValue();
        }

        return Integer.parseInt(value.toString());
    }

    private static long getLong(SqlRow row, String key, long fallback) {
        Object value = row.get(key);

        if (value == null) {
            return fallback;
        }

        if (value instanceof Number number) {
            return number.longValue();
        }

        return Long.parseLong(value.toString());
    }

    private static double getDouble(SqlRow row, String key, double fallback) {
        Object value = row.get(key);

        if (value == null) {
            return fallback;
        }

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        return Double.parseDouble(value.toString());
    }

    private static float getFloat(SqlRow row, String key, float fallback) {
        Object value = row.get(key);

        if (value == null) {
            return fallback;
        }

        if (value instanceof Number number) {
            return number.floatValue();
        }

        return Float.parseFloat(value.toString());
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }

    private static String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim().toLowerCase();
    }
}