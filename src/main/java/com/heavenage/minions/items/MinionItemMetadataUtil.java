package com.heavenage.minions.items;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.item.config.metadata.ItemDisplayMetadata;
import com.hypixel.hytale.server.core.inventory.ItemStack;

public final class MinionItemMetadataUtil {
    public static final String KEY = "heavenage:minion_data";

    public static final BuilderCodec<MinionItemMetadata> CODEC =
            BuilderCodec
                    .builder(MinionItemMetadata.class, MinionItemMetadata::new)
                    .append(
                            new KeyedCodec<>("MinionId", Codec.STRING, true),
                            (d, v) -> d.minionId = normalize(v),
                            d -> d.minionId
                    )
                    .add()
                    .append(
                            new KeyedCodec<>("Tier", Codec.INTEGER, true),
                            (d, v) -> d.tier = Math.max(1, v),
                            d -> d.tier
                    )
                    .add()
                    .append(
                            new KeyedCodec<>("EvolutionId", Codec.STRING, true),
                            (d, v) -> d.evolutionId = normalize(v),
                            d -> d.evolutionId
                    )
                    .add()
                    .build();

    private MinionItemMetadataUtil() {
    }

    public static ItemStack createMinionStack(
            String itemId,
            String minionId,
            int tier,
            String evolutionId,
            String minionNameKey,
            String evolutionNameKey
    ) {
        MinionItemMetadata minionMetadata = new MinionItemMetadata(
                minionId,
                tier,
                evolutionId
        );

        int safeTier = Math.max(1, tier);
        boolean hasEvolution = evolutionId != null && !evolutionId.isBlank();

        Message minionName = toMessage(
                minionNameKey,
                prettifyId(minionId)
        );

        Message evolutionName = hasEvolution
                ? toMessage(evolutionNameKey, prettifyId(evolutionId))
                : Message.translation("ui.minions.noEvolution");

        Message displayName = Message
                .translation("items.minions.stored.name")
                .param("minion", minionName)
                .param("tier", String.valueOf(safeTier));

        Message description = Message
                .translation(hasEvolution
                        ? "items.minions.stored.description.withEvolution"
                        : "items.minions.stored.description.noEvolution")
                .param("tier", String.valueOf(safeTier))
                .param("evolution", evolutionName);

        ItemDisplayMetadata displayMetadata = new ItemDisplayMetadata(
                displayName,
                description
        );

        return new ItemStack(itemId, 1)
                .withMetadata(
                        KEY,
                        CODEC,
                        minionMetadata
                )
                .withMetadata(
                        ItemDisplayMetadata.KEYED_CODEC,
                        displayMetadata
                );
    }

    private static Message toMessage(
            String translationKey,
            String fallback
    ) {
        if (translationKey == null || translationKey.isBlank()) {
            return Message.raw(fallback == null || fallback.isBlank()
                    ? "Unknown"
                    : fallback);
        }

        // Если в конфиге лежит ключ типа "minions.wood.name" — используем локализацию.
        // Если вдруг лежит обычный текст — не пытаемся переводить его как ключ.
        if (translationKey.contains(".")) {
            return Message.translation(translationKey);
        }

        return Message.raw(translationKey);
    }

    private static String prettifyId(String value) {
        if (value == null || value.isBlank()) {
            return "Unknown";
        }

        String cleaned = value
                .trim()
                .replace("_minion", " minion")
                .replace("_", " ")
                .toLowerCase();

        String[] parts = cleaned.split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }

            if (!sb.isEmpty()) {
                sb.append(" ");
            }

            sb.append(Character.toUpperCase(part.charAt(0)));

            if (part.length() > 1) {
                sb.append(part.substring(1));
            }
        }

        return sb.isEmpty()
                ? "Unknown"
                : sb.toString();
    }

    public static MinionItemMetadata read(ItemStack stack) {
        if (ItemStack.isEmpty(stack)) {
            return null;
        }

        MinionItemMetadata metadata = stack.getFromMetadataOrNull(
                KEY,
                CODEC
        );

        if (metadata == null || !metadata.isValid()) {
            return null;
        }

        metadata.minionId = normalize(metadata.minionId);
        metadata.evolutionId = normalize(metadata.evolutionId);
        metadata.tier = Math.max(1, metadata.tier);

        return metadata;
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase();
    }
}