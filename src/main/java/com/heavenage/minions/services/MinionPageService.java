package com.heavenage.minions.services;

import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.api.PlayerMinion;
import com.heavenage.minions.components.MinionEntityComponent;
import com.heavenage.minions.inventory.MinionInventoryService;
import com.heavenage.minions.pages.MinionPage;
import com.heavenage.minions.storage.MinionRepository;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class MinionPageService {
    private final MinionRepository repository;
    private final MinionService minionService;
    private final MinionRuntimeEntityService runtimeEntityService;
    private final ComponentType<EntityStore, MinionEntityComponent> minionEntityType;
    private final MinionRegistry registry;
    private final MinionInventoryService inventoryService;
    private final MinionUpgradeService upgradeService;
    private final MinionModuleRegistry moduleRegistry;
    private final MinionProductionCalculator productionCalculator;
    private final MinionModuleService moduleService;
    private final MinionResourceRegistry resourceRegistry;
    private final MinionEvolutionService evolutionService;
    private final MinionPickupService pickupService;

    public MinionPageService(
            MinionRepository repository,
            MinionService minionService,
            MinionRuntimeEntityService runtimeEntityService,
            ComponentType<EntityStore, MinionEntityComponent> minionEntityType,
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
        this.repository = repository;
        this.minionService = minionService;
        this.runtimeEntityService = runtimeEntityService;
        this.minionEntityType = minionEntityType;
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

    public boolean open(
            Player player,
            PlayerRef playerRef,
            Ref<EntityStore> minionRef,
            Store<EntityStore> store
    ) {
        if (player == null || playerRef == null || minionRef == null || store == null) {
            return false;
        }

        MinionEntityComponent comp = store.getComponent(
                minionRef,
                minionEntityType
        );

        if (comp == null) {
            return false;
        }

        if (!playerRef.getUuid().equals(comp.getOwnerUuid())) {
            playerRef.sendMessage(Message.raw("This is not your minion."));
            return true;
        }

        PlayerMinion minion = repository
                .findByPlayerAndSlot(playerRef.getUuid(), comp.getSlot())
                .orElse(null);

        if (minion == null) {
            playerRef.sendMessage(Message.raw("Minion data not found."));
            return true;
        }

        minionService.calculate(minion);
        repository.saveMinion(minion);

        player.getPageManager().openCustomPage(
                minionRef,
                store,
                new MinionPage(
                        playerRef,
                        minion,
                        minionService,
                        runtimeEntityService,
                        registry,
                        inventoryService,
                        upgradeService,
                        moduleRegistry,
                        productionCalculator,
                        moduleService,
                        resourceRegistry,
                        evolutionService,
                        pickupService
                )
        );

        return true;
    }
}