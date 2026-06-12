package com.heavenage.minions.pages;

import com.heavenage.minions.api.*;
import com.heavenage.minions.inventory.MinionInventoryService;
import com.heavenage.minions.services.*;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.ItemWithAllMetadata;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.i18n.I18nModule;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;

public class MinionPage extends InteractiveCustomUIPage<MinionPage.MinionPageEventData> {
    private final PlayerMinion minion;
    private final MinionService minionService;
    private final MinionRuntimeEntityService runtimeEntityService;
    private final MinionRegistry registry;
    private final MinionInventoryService inventoryService;
    private final MinionUpgradeService upgradeService;
    private final MinionModuleRegistry moduleRegistry;
    private final MinionProductionCalculator productionCalculator;
    private final MinionModuleService moduleService;
    private final MinionResourceRegistry resourceRegistry;
    private final MinionEvolutionService evolutionService;
    private final MinionPickupService pickupService;

    public MinionPage(
            PlayerRef playerRef,
            PlayerMinion minion,
            MinionService minionService,
            MinionRuntimeEntityService runtimeEntityService,
            MinionRegistry registry,
            MinionInventoryService inventoryService,
            MinionUpgradeService upgradeService,
            MinionModuleRegistry moduleRegistry,
            MinionProductionCalculator productionCalculator,
            MinionModuleService moduleService,
            MinionResourceRegistry resourceRegistry,
            MinionEvolutionService evolutionService,
            MinionPickupService pickupService
    ) {
        super(playerRef, CustomPageLifetime.CanDismiss, MinionPageEventData.CODEC);

        this.minion = minion;
        this.minionService = minionService;
        this.runtimeEntityService = runtimeEntityService;
        this.registry = registry;
        this.inventoryService = inventoryService;
        this.upgradeService = upgradeService;
        this.moduleRegistry = moduleRegistry;
        this.productionCalculator = productionCalculator;
        this.moduleService = moduleService;
        this.resourceRegistry = resourceRegistry;
        this.evolutionService = evolutionService;
        this.pickupService = pickupService;
    }

    @Override
    public void build(
            Ref<EntityStore> ref,
            UICommandBuilder commands,
            UIEventBuilder events,
            Store<EntityStore> store
    ) {
        commands.append("Pages/MinionPage.ui");

        events.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#CollectButton",
                EventData.of("Action", "collect"),
                false
        );

        events.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#UpgradeButton",
                EventData.of("Action", "upgrade"),
                false
        );

        events.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#PickupButton",
                EventData.of("Action", "pickup"),
                false
        );

        events.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#CloseButton",
                EventData.of("Action", "close"),
                false
        );

        events.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#RemoveModuleButton",
                EventData.of("Action", "removeModule"),
                false
        );

        updateInfo(commands);
        rebuildRightPanel(commands, events, minion);
    }

    @Override
    public void handleDataEvent(
            Ref<EntityStore> ref,
            Store<EntityStore> store,
            MinionPageEventData data
    ) {
        if (data == null || data.action == null) {
            return;
        }

        switch (data.action) {
            case "collect" -> handleCollect();
            case "upgrade" -> handleUpgrade();
            case "pickup" -> handlePickup();
            case "close" -> this.close();
            case "installModule" -> handleInstallModule(data.moduleId);
            case "removeModule" -> handleRemoveModule();
            case "chooseEvolution" -> handleChooseEvolution(data.evolutionId);
        }
    }

    private void handleChooseEvolution(String evolutionId) {
        Player player = getPlayer();

        if (player == null) {
            playerRef.sendMessage(Message.raw("Player not found."));
            refresh();
            return;
        }

        MinionEvolutionChooseResult result = evolutionService.chooseEvolution(
                player,
                playerRef,
                minion.slot,
                evolutionId
        );

        playerRef.sendMessage(Message.raw(result.message));
        refresh();
    }

    private void handleCollect() {
        Player player = getPlayer();

        if (player == null) {
            playerRef.sendMessage(Message.raw("Player not found."));
            refresh();
            return;
        }

        PlayerMinion current = minionService.get(
                playerRef.getUuid(),
                minion.slot
        );

        if (current == null) {
            playerRef.sendMessage(Message.raw("Minion data not found."));
            this.close();
            return;
        }

        minionService.calculate(current);

        MinionProductionStats stats = productionCalculator.calculateStats(current);

        if (stats == null || stats.resourceId == null || stats.resourceId.isBlank()) {
            playerRef.sendMessage(Message.raw("Minion production config not found."));
            refresh();
            return;
        }

        int amount = current.storedAmount;

        if (amount <= 0) {
            playerRef.sendMessage(Message.raw("Minion storage is empty."));
            refresh();
            return;
        }

        if (!inventoryService.canGive(player, stats.resourceId, amount)) {
            playerRef.sendMessage(Message.raw("Not enough inventory space."));
            refresh();
            return;
        }

        MinionCollectResult result = minionService.collect(
                playerRef,
                minion.slot
        );

        if (result == null || !result.hasCollected()) {
            playerRef.sendMessage(Message.raw("Nothing to collect."));
            refresh();
            return;
        }

        boolean given = inventoryService.give(
                player,
                stats.resourceId,
                result.collectedAmount
        );

        if (!given) {
            playerRef.sendMessage(Message.raw("Failed to add items to inventory."));
            refresh();
            return;
        }

        playerRef.sendMessage(Message.raw(
                "Collected "
                        + result.collectedAmount
                        + " "
                        + stats.resourceId
                        + "."
        ));

        refresh();
    }

    private void handleUpgrade() {
        Player player = getPlayer();

        if (player == null) {
            playerRef.sendMessage(Message.raw("Player not found."));
            refresh();
            return;
        }

        MinionUpgradeResult result = upgradeService.upgrade(
                player,
                playerRef,
                minion.slot
        );

        playerRef.sendMessage(Message.raw(result.message));
        refresh();
    }

    private void handlePickup() {
        Player player = getPlayer();

        if (player == null) {
            playerRef.sendMessage(Message.raw("Player not found."));
            refresh();
            return;
        }

        MinionPickupResult result = pickupService.pickup(
                player,
                playerRef,
                minion.slot
        );

        playerRef.sendMessage(Message.raw(result.message));

        if (result.success) {
            this.close();
        } else {
            refresh();
        }
    }

    private void handleInstallModule(String moduleId) {
        Player player = getPlayer();

        if (player == null) {
            playerRef.sendMessage(Message.raw("Player not found."));
            refresh();
            return;
        }

        MinionModuleInstallResult result = moduleService.installModuleFromInventory(
                player,
                playerRef,
                minion.slot,
                moduleId
        );

        playerRef.sendMessage(Message.raw(result.message));
        refresh();
    }

    private void handleRemoveModule() {
        Player player = getPlayer();

        if (player == null) {
            playerRef.sendMessage(Message.raw("Player not found."));
            refresh();
            return;
        }

        MinionModuleInstallResult result = moduleService.removeModuleToInventory(
                player,
                playerRef,
                minion.slot
        );

        playerRef.sendMessage(Message.raw(result.message));
        refresh();
    }

    private void refresh() {
        PlayerMinion current = minionService.get(
                playerRef.getUuid(),
                minion.slot
        );

        if (current == null) {
            this.close();
            return;
        }

        minionService.calculate(current);

        UICommandBuilder commands = new UICommandBuilder();
        UIEventBuilder events = new UIEventBuilder();

        commands.clear("#AvailableModulesContainer");
//        commands.remove("#RightPanel #AvailableModulesContainer");

        updateInfo(commands, current);
        rebuildRightPanel(commands, events, current);

        sendUpdate(commands, events, false);
    }

    private void rebuildRightPanel(
            UICommandBuilder commands,
            UIEventBuilder events,
            PlayerMinion current
    ) {
        commands.clear("#AvailableModulesContainer");

        MinionConfig config = current == null
                ? null
                : registry.get(current.minionId);

        if (current != null
                && config != null
                && upgradeService.requiresEvolutionChoice(current, config)) {
            commands.set("#AvailableModulesTitle.Text", Message.translation("ui.minions.evolutionAvailable"));
            commands.set("#AvailableModulesHint.Text", Message.translation("ui.minions.evolutionAvailableHint"));

            rebuildEvolutionChoices(
                    commands,
                    events,
                    current,
                    config
            );

            return;
        }

        commands.set("#AvailableModulesTitle.Text", Message.translation("ui.minions.availableModules"));
        commands.set("#AvailableModulesHint.Text", Message.translation("ui.minions.availableModulesHint"));

        rebuildAvailableModules(
                commands,
                events,
                current
        );
    }

    private void rebuildEvolutionChoices(
            UICommandBuilder commands,
            UIEventBuilder events,
            PlayerMinion current,
            MinionConfig config
    ) {
        if (current == null || config == null || config.evolutions == null || config.evolutions.isEmpty()) {
            return;
        }

        int count = Math.min(3, config.evolutions.size());

        for (int i = 0; i < count; i++) {
            MinionEvolutionConfig evolution = config.evolutions.get(i);

            commands.append(
                    "#AvailableModulesContainer",
                    "Pages/Components/MinionEvolutionCard.ui"
            );

            String selector = "#AvailableModulesContainer[" + i + "]";

            commands.set(selector + " #EvolutionId.Value", evolution.id);
            commands.set(selector + " #EvolutionName.Text", Message.translation(evolution.displayName));
            commands.set(selector + " #EvolutionDescription.Text", Message.translation(evolution.description));

            String outputResourceText = resourceText(evolution.outputResourceId);
            String outputItemId = inventoryService.getItemIdForResource(evolution.outputResourceId);

            if (outputItemId != null && !outputItemId.isBlank()) {
                commands.set(selector + " #EvolutionOutputIcon.ItemId", outputItemId);
            }

            commands.set(
                    selector + " #EvolutionOutputValue.Text",
                    outputResourceText
            );

            commands.set(
                    selector + " #EvolutionProductionValue.Text",
                    buildEvolutionProductionPreview(current, config, evolution)
            );

            events.addEventBinding(
                    CustomUIEventBindingType.Activating,
                    selector + " #ChooseEvolutionButton",
                    EventData.of("Action", "chooseEvolution")
                            .append("@EvolutionId", selector + " #EvolutionId.Value"),
                    false
            );
        }
    }

    private String buildEvolutionProductionPreview(
            PlayerMinion current,
            MinionConfig config,
            MinionEvolutionConfig evolution
    ) {
        if (current == null || config == null || evolution == null) {
            return "";
        }

        MinionTierConfig tier = config.getTier(current.tier);

        if (tier == null) {
            return "";
        }

        int amountPerCycle = Math.max(
                1,
                (int)Math.ceil(tier.amountPerCycle * evolution.amountPerCycleMultiplier)
        );

        double intervalSeconds = tier.intervalSeconds * evolution.intervalMultiplier;

        long intervalMs = (long)Math.ceil(intervalSeconds * 1000.0);

        return amountPerCycle
                + " "
                + resourceText(evolution.outputResourceId)
                + " / "
                + formatInterval(intervalMs);
    }

    private void updateInfo(UICommandBuilder commands) {
        minionService.calculate(minion);
        updateInfo(commands, minion);
    }

    private void updateInfo(
            UICommandBuilder commands,
            PlayerMinion current
    ) {
        MinionConfig config = registry.get(current.minionId);

        String displayName = config == null
                ? current.minionId
                : config.displayName;

        MinionTierConfig tierConfig = config == null
                ? null
                : config.getTier(current.tier);

        MinionTierConfig nextTierConfig = config == null
                ? null
                : config.getTier(current.tier + 1);

        MinionProductionStats stats = productionCalculator.calculateStats(current);

        boolean hasStats = stats != null;
        boolean hasTierConfig = tierConfig != null;
        boolean hasNextTier = nextTierConfig != null;

        int maxStorage = hasStats
                ? stats.maxStorage
                : hasTierConfig
                ? tierConfig.maxStorage
                : 1;

        String outputResourceId = hasStats
                ? stats.resourceId
                : config == null
                ? ""
                : config.resourceId;

        int amountPerCycle = hasStats
                ? stats.amountPerCycle
                : hasTierConfig
                ? tierConfig.amountPerCycle
                : 1;

        long intervalMs = hasStats
                ? stats.intervalMs
                : hasTierConfig
                ? tierConfig.intervalSeconds * 1000L
                : 1000L;

        boolean isEmpty = current.storedAmount <= 0;

        String itemId = outputResourceId.isBlank()
                ? null
                : inventoryService.getItemIdForResource(outputResourceId);

        MinionModuleConfig module = moduleRegistry.get(current.moduleId);

        MinionEvolutionConfig evolution = config == null
                ? null
                : config.getEvolution(current.evolutionId);

        Message evolutionName = evolution == null
                ? Message.translation("ui.minions.noEvolution")
                : Message.translation(evolution.displayName);

        Message evolutionDescription = evolution == null
                ? Message.translation("ui.minions.noEvolutionDescription")
                : Message.translation(evolution.description);

        commands.set("#CurrentEvolutionName.Text", evolutionName);
        commands.set("#CurrentEvolutionDescription.Text", evolutionDescription);

        Message moduleName = module == null
                ? Message.translation("ui.minions.noModule")
                : Message.translation(module.displayName);

        Message moduleDescription = module == null
                ? Message.translation("ui.minions.noModuleDescription")
                : Message.translation(module.description);

        String outputResourceName = resourceText(outputResourceId);

        commands.set("#MinionName.Text", displayName);
        commands.set("#TierValue.Text", "T" + current.tier);

        commands.set("#CollectPreviewValue.Text", "+" + current.storedAmount + " " + outputResourceName);

        commands.set("#StorageValue.Text", current.storedAmount + " / " + maxStorage);
        commands.set("#StorageProgress.Value", getStorageProgress(current.storedAmount, maxStorage));

        commands.set(
                "#ProductionValue.Text",
                amountPerCycle + " " + outputResourceName + " / " + formatInterval(intervalMs)
        );

        commands.set("#CurrentModuleName.Text", moduleName);
        commands.set("#CurrentModuleDescription.Text", moduleDescription);

        commands.set("#CurrentModuleIconContainer.Visible", true);

        if (module != null && module.itemId != null && !module.itemId.isBlank()) {
            commands.set("#CurrentModuleIcon.Visible", true);
            commands.set("#CurrentModuleIcon.ItemId", module.itemId);
        } else {
            commands.set("#CurrentModuleIcon.Visible", false);
        }

        commands.set("#UpgradeCostValue.Text", buildUpgradeCostValue(current, config, nextTierConfig));

        if (itemId != null && !itemId.isBlank()) {
            commands.set("#CollectIcon.ItemId", itemId);
        }

        commands.set("#CollectButton.Disabled", isEmpty);
        boolean requiresEvolutionChoice = upgradeService.requiresEvolutionChoice(
                current,
                config
        );

        commands.set("#ModuleBlock.Visible", !requiresEvolutionChoice);
        commands.set("#UpgradeButton.Disabled", !hasNextTier || requiresEvolutionChoice);
        commands.set("#RemoveModuleButton.Disabled", current.moduleId == null || current.moduleId.isBlank());
    }

    private float getStorageProgress(
            int storedAmount,
            int maxStorage
    ) {
        if (maxStorage <= 0) {
            return 0.0f;
        }

        float value = (float) storedAmount / (float) maxStorage;

        if (value < 0.0f) {
            return 0.0f;
        }

        if (value > 1.0f) {
            return 1.0f;
        }

        return value;
    }

    private String buildUpgradeCostValue(
            PlayerMinion current,
            MinionConfig config,
            MinionTierConfig nextTierConfig
    ) {
        if (config == null || nextTierConfig == null) {
            return translate("ui.minions.maxTier");
        }

        if (upgradeService.requiresEvolutionChoice(current, config)) {
            return translate("ui.minions.chooseEvolutionFirst");
        }

        if (nextTierConfig.upgradeCostAmount <= 0) {
            return translate("ui.minions.free");
        }

        String resourceId = upgradeService.getUpgradeCostResourceId(
                current,
                config
        );

        return nextTierConfig.upgradeCostAmount + " " + resourceText(resourceId);
    }

    private void rebuildAvailableModules(
            UICommandBuilder commands,
            UIEventBuilder events
    ) {
        rebuildAvailableModules(
                commands,
                events,
                minion
        );
    }

    private void rebuildAvailableModules(
            UICommandBuilder commands,
            UIEventBuilder events,
            PlayerMinion current
    ) {
        Player player = getPlayer();

        if (player == null || current == null) {
            return;
        }

        List<AvailableMinionModule> modules = moduleService.getAvailableModules(
                player,
                playerRef,
                current.slot
        );

        if (modules.isEmpty()) {
            commands.append(
                    "#AvailableModulesContainer",
                    "Pages/Components/MinionModuleItem.ui"
            );

            String selector = "#AvailableModulesContainer[0]";

            commands.set(selector + " #ModuleId.Value", "");
            commands.set(selector + " #ModuleName.Text", Message.translation("ui.minions.noCompatibleModules"));
            commands.set(selector + " #ModuleDescription.Text", Message.translation("ui.minions.noCompatibleModulesHint"));
            commands.set(selector + " #ModuleOwnedTitle.Text", "");
            commands.set(selector + " #ModuleOwnedValue.Text", "");
            commands.set(selector + " #InstallModuleButton.Disabled", true);

            return;
        }

        for (int i = 0; i < modules.size(); i++) {
            AvailableMinionModule available = modules.get(i);
            MinionModuleConfig config = available.config;

            commands.append(
                    "#AvailableModulesContainer",
                    "Pages/Components/MinionModuleItem.ui"
            );

            String selector = "#AvailableModulesContainer[" + i + "]";

            commands.set(selector + " #ModuleId.Value", config.id);
            commands.set(selector + " #ModuleName.Text", Message.translation(config.displayName));
            commands.set(selector + " #ModuleDescription.Text", Message.translation(config.description));
            commands.set(selector + " #ModuleOwnedValue.Text", String.valueOf(available.amountInInventory));

            if (config.itemId != null && !config.itemId.isBlank()) {
                commands.set(selector + " #ModuleIcon.ItemId", config.itemId);
            }

            events.addEventBinding(
                    CustomUIEventBindingType.Activating,
                    selector + " #InstallModuleButton",
                    EventData.of("Action", "installModule")
                            .append("@ModuleId", selector + " #ModuleId.Value"),
                    false
            );
        }
    }

    private String formatInterval(long intervalMs) {
        if (intervalMs <= 0) {
            return "unknown";
        }

        if (intervalMs < 1000L) {
            return intervalMs + "ms";
        }

        long seconds = (intervalMs + 999L) / 1000L;

        return seconds + "s";
    }

    private String translate(String key) {
        if (key == null || key.isBlank()) {
            return "";
        }

        String translated = I18nModule.get().getMessage(
                playerRef.getLanguage(),
                key
        );

        if (translated == null || translated.isBlank()) {
            return key;
        }

        return translated;
    }

    private String resourceText(String resourceId) {
        if (resourceId == null || resourceId.isBlank()) {
            return "";
        }

        String displayNameKey = resourceRegistry.getDisplayNameKey(resourceId);

        if (displayNameKey == null || displayNameKey.isBlank()) {
            return resourceId;
        }

        String translated = translate(displayNameKey);

        if (translated == null || translated.isBlank() || translated.equals(displayNameKey)) {
            return resourceId;
        }

        return translated;
    }

    private Player getPlayer() {
        Ref<EntityStore> playerEntityRef = playerRef.getReference();

        if (playerEntityRef == null || !playerEntityRef.isValid()) {
            return null;
        }

        Store<EntityStore> store = playerEntityRef.getStore();

        if (store == null) {
            return null;
        }

        return store.getComponent(
                playerEntityRef,
                Player.getComponentType()
        );
    }

    public static class MinionPageEventData {
        public static final BuilderCodec<MinionPageEventData> CODEC =
                BuilderCodec
                        .builder(MinionPageEventData.class, MinionPageEventData::new)
                        .append(
                                new KeyedCodec<>("Action", Codec.STRING),
                                (d, v) -> d.action = v,
                                d -> d.action
                        )
                        .add()
                        .append(
                                new KeyedCodec<>("@ModuleId", Codec.STRING, true),
                                (d, v) -> d.moduleId = v,
                                d -> d.moduleId
                        )
                        .add()
                        .append(
                                new KeyedCodec<>("@EvolutionId", Codec.STRING, true),
                                (d, v) -> d.evolutionId = v,
                                d -> d.evolutionId
                        )
                        .add()
                        .build();

        public String action;
        public String moduleId;
        public String evolutionId;
    }
}