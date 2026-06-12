package com.heavenage.minions;

import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.commands.MinionCommand;
import com.heavenage.minions.components.MinionEntityComponent;
import com.heavenage.minions.configs.MinionConfigAssetLoader;
import com.heavenage.minions.configs.MinionModuleConfigAssetLoader;
import com.heavenage.minions.configs.MinionResourceConfigAssetLoader;
import com.heavenage.minions.entities.MinionEntitySpawnService;
import com.heavenage.minions.interactions.PlaceMinionInteraction;
import com.heavenage.minions.inventory.*;
import com.heavenage.minions.npc.builders.BuilderActionOpenMinionPage;
import com.heavenage.minions.services.*;
import com.heavenage.minions.storage.InMemoryMinionRepository;
import com.heavenage.minions.storage.MinionRepository;
import com.heavenage.minions.storage.PostgresMinionRepository;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.NPCPlugin;

import javax.annotation.Nonnull;

public class Main extends JavaPlugin {
    private ComponentType<EntityStore, MinionEntityComponent> minionEntityType;

    private MinionRegistry registry;
    private MinionRepository repository;
    private MinionService service;
    private MinionInteractionService interactionService;
    private MinionRuntimeEntityService runtimeEntityService;
    private MinionEntitySpawnService spawnService;
    private MinionPlacementService placementService;
    private MinionPageService pageService;
    private MinionInventoryService inventoryService;
    private MinionUpgradeService upgradeService;
    private MinionModuleRegistry moduleRegistry;
    private MinionProductionCalculator productionCalculator;
    private MinionModuleService moduleService;
    private MinionResourceRegistry resourceRegistry;
    private MinionEvolutionService evolutionService;
    private MinionPickupService pickupService;

    public Main(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
//        NPCPlugin.get().registerCoreComponentType(
//                "CollectMinion",
//                BuilderActionCollectMinion::new
//        );

        NPCPlugin.get().registerCoreComponentType(
                "OpenMinionPage",
                BuilderActionOpenMinionPage::new
        );

        Interaction.CODEC.register(
                "PlaceMinion",
                PlaceMinionInteraction.class,
                PlaceMinionInteraction.CODEC
        );

        this.minionEntityType =
                getEntityStoreRegistry().registerComponent(
                        MinionEntityComponent.class,
                        MinionEntityComponent::new
                );
    }

    @Override
    protected void start(){
        this.registry = new MinionRegistry();

        this.resourceRegistry = new MinionResourceRegistry();

        new MinionResourceConfigAssetLoader().loadFromAssetPack(
                "com.heavenage:Minions",
                "Server/Minions/resources.json",
                resourceRegistry
        );

        this.inventoryService = new DefaultMinionInventoryService(
                resourceRegistry
        );

        new MinionConfigAssetLoader().loadFromAssetPack(
                "com.heavenage:Minions",
                "Server/Minions/minions.json",
                registry
        );

        this.repository = new PostgresMinionRepository();
        this.repository.load();

        this.moduleRegistry = new MinionModuleRegistry();

        new MinionModuleConfigAssetLoader().loadFromAssetPack(
                "com.heavenage:Minions",
                "Server/Minions/modules.json",
                moduleRegistry
        );

        this.productionCalculator = new MinionProductionCalculator(
                registry,
                moduleRegistry
        );

        this.moduleService = new MinionModuleService(
                repository,
                moduleRegistry,
                productionCalculator,
                inventoryService
        );

        this.evolutionService = new MinionEvolutionService(
                repository,
                registry,
                productionCalculator,
                inventoryService
        );

        this.service = new DefaultMinionService(
                registry,
                repository,
                new DefaultMinionSlotService(),
                productionCalculator
        );

        this.upgradeService = new MinionUpgradeService(
                service,
                registry,
                inventoryService
        );

        this.interactionService = new MinionInteractionService(
                service,
                minionEntityType
        );

        this.spawnService = new MinionEntitySpawnService();

        this.runtimeEntityService = new MinionRuntimeEntityService(
                registry,
                repository,
                spawnService,
                minionEntityType
        );

        this.pickupService = new MinionPickupService(
                service,
                registry,
                moduleRegistry,
                productionCalculator,
                inventoryService,
                runtimeEntityService
        );

        this.placementService = new MinionPlacementService(
                service,
                registry,
                spawnService,
                runtimeEntityService,
                minionEntityType
        );

        this.pageService = new MinionPageService(
                repository,
                service,
                runtimeEntityService,
                minionEntityType,
                registry,
                inventoryService,
                upgradeService,
                moduleRegistry,
                productionCalculator,
                moduleService,
                resourceRegistry,
                evolutionService,
                pickupService
        );

        MinionApi.init(
                service,
                interactionService,
                runtimeEntityService,
                placementService,
                pageService
        );

        this.getCommandRegistry().registerCommand(
                new MinionCommand(placementService, moduleService)
        );

        HytaleLogger.getLogger()
                .atInfo()
                .log("MinionPlugin started. Minions: " + registry.getAll().size());
    }

    @Override
    protected void shutdown() {
        if (repository != null) {
            repository.save();
        }

        MinionApi.shutdown();

        HytaleLogger.getLogger()
                .atInfo()
                .log("MinionPlugin stopped");
    }
}