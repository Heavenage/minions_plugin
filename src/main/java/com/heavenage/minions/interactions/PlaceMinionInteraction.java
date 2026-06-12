package com.heavenage.minions.interactions;

import com.heavenage.minions.MinionApi;
import com.heavenage.minions.items.MinionItemMetadata;
import com.heavenage.minions.items.MinionItemMetadataUtil;
import com.hypixel.hytale.assetstore.AssetKeyValidator;
import com.hypixel.hytale.assetstore.codec.AssetCodecMapCodec;
import com.hypixel.hytale.assetstore.codec.ContainedAssetCodec;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.codecs.map.EnumMapCodec;
import com.hypixel.hytale.codec.schema.metadata.ui.UIEditor;
import com.hypixel.hytale.codec.validation.ValidatorCache;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.*;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.meta.MetaKey;
import com.hypixel.hytale.server.core.meta.MetaRegistry;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.InteractionCameraSettings;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.InteractionEffects;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.InteractionRules;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3i;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PlaceMinionInteraction extends SimpleBlockInteraction {
    @Nonnull
    public static final BuilderCodec CODEC;
    public static final String WORLD_ID = "Island_World";

    protected String minionId;

    @Nonnull
    public WaitForDataFrom getWaitForDataFrom() {
        return WaitForDataFrom.Client;
    }

    @Override
    protected void interactWithBlock(
            @Nonnull World world,
            @Nonnull CommandBuffer<EntityStore> commandBuffer,
            @Nonnull InteractionType type,
            @Nonnull InteractionContext context,
            @Nullable ItemStack itemInHand,
            @Nonnull Vector3i targetBlock,
            @Nonnull CooldownHandler cooldownHandler
    ) {
        Ref<EntityStore> playerEntity = context.getEntity();

        if (playerEntity == null || !playerEntity.isValid()) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        Store<EntityStore> store = playerEntity.getStore();

        PlayerRef playerRef = store.getComponent(
                playerEntity,
                PlayerRef.getComponentType()
        );

        if (playerRef == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        var islandWorld = Universe.get().getWorld(WORLD_ID);

        if (islandWorld == null || !playerRef.getWorldUuid().equals(islandWorld.getWorldConfig().getUuid())) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        ItemStack heldItem = context.getHeldItem();

        if (ItemStack.isEmpty(heldItem)) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        MinionItemMetadata metadata = MinionItemMetadataUtil.read(heldItem);

        String placeMinionId = metadata == null || metadata.minionId == null || metadata.minionId.isBlank()
                ? minionId
                : metadata.minionId;

        int placeTier = metadata == null
                ? 1
                : metadata.tier;

        String placeEvolutionId = metadata == null
                ? ""
                : metadata.evolutionId;

        boolean queued = MinionApi.getPlacementService().queuePlaceAtBlockPosition(
                playerRef,
                commandBuffer,
                placeMinionId,
                placeTier,
                placeEvolutionId,
                targetBlock
        );

        if (!queued) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        boolean consumed = consumeOneHeldItem(
                commandBuffer,
                playerEntity,
                heldItem
        );

        if (!consumed) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        context.getState().state = InteractionState.Finished;
    }

    private boolean consumeOneHeldItem(
            CommandBuffer<EntityStore> commandBuffer,
            Ref<EntityStore> playerEntity,
            ItemStack originalHeldItem
    ) {
        if (commandBuffer == null || playerEntity == null || !playerEntity.isValid()) {
            return false;
        }

        if (ItemStack.isEmpty(originalHeldItem)) {
            return false;
        }

        InventoryComponent.Hotbar hotbarComponent = commandBuffer.getComponent(
                playerEntity,
                InventoryComponent.Hotbar.getComponentType()
        );

        if (hotbarComponent == null) {
            return false;
        }

        byte activeSlot = hotbarComponent.getActiveSlot();

        ItemStack replacement = originalHeldItem.withQuantity(
                originalHeldItem.getQuantity() - 1
        );

        hotbarComponent.getInventory().replaceItemStackInSlot(
                (short) activeSlot,
                originalHeldItem,
                replacement
        );

        return true;
    }

    protected void simulateInteractWithBlock(
            @Nonnull InteractionType type,
            @Nonnull InteractionContext context,
            @Nullable ItemStack itemInHand,
            @Nonnull World world,
            @Nonnull Vector3i targetBlock
    ) {
    }

    @Nonnull
    public String toString() {
        return "PlaceMinionInteraction{minionId='" + minionId + "'} " + super.toString();
    }

    static {
        CODEC = BuilderCodec
                .builder(
                        PlaceMinionInteraction.class,
                        PlaceMinionInteraction::new,
                        SimpleBlockInteraction.CODEC
                )
                .documentation("Places a minion NPC at the target block.")
                .appendInherited(
                        new KeyedCodec("MinionId", Codec.STRING),
                        (interaction, value) -> interaction.minionId = value,
                        interaction -> interaction.minionId,
                        (interaction, parent) -> interaction.minionId = parent.minionId
                )
                .documentation("The minion config id to place.")
                .add()
                .build();
    }
}