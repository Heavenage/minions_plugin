package com.heavenage.minions;

import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.services.MinionInteractionService;
import com.heavenage.minions.services.MinionPageService;
import com.heavenage.minions.services.MinionPlacementService;
import com.heavenage.minions.services.MinionRuntimeEntityService;

public final class MinionApi {
    private static MinionService service;
    private static MinionInteractionService interactionService;
    private static MinionRuntimeEntityService runtimeEntityService;
    private static MinionPlacementService placementService;
    private static MinionPageService pageService;

    private MinionApi() {
    }

    public static void init(
            MinionService minionService,
            MinionInteractionService minionInteractionService,
            MinionRuntimeEntityService minionRuntimeEntityService,
            MinionPlacementService minionPlacementService,
            MinionPageService minionPageService
    ) {
        service = minionService;
        interactionService = minionInteractionService;
        runtimeEntityService = minionRuntimeEntityService;
        placementService = minionPlacementService;
        pageService = minionPageService;
    }

    public static MinionPageService getPageService() {
        if (pageService == null) {
            throw new IllegalStateException("MinionPageService is not initialized");
        }

        return pageService;
    }

    public static MinionService get() {
        if (service == null) {
            throw new IllegalStateException("MinionApi is not initialized");
        }

        return service;
    }

    public static MinionInteractionService getInteractionService() {
        if (interactionService == null) {
            throw new IllegalStateException("MinionInteractionService is not initialized");
        }

        return interactionService;
    }

    public static MinionRuntimeEntityService getRuntimeEntityService() {
        if (runtimeEntityService == null) {
            throw new IllegalStateException("MinionRuntimeEntityService is not initialized");
        }

        return runtimeEntityService;
    }

    public static MinionPlacementService getPlacementService() {
        if (placementService == null) {
            throw new IllegalStateException("MinionPlacementService is not initialized");
        }

        return placementService;
    }

    public static boolean isInitialized() {
        return service != null;
    }

    public static void shutdown() {
        service = null;
        interactionService = null;
        runtimeEntityService = null;
        pageService = null;
    }
}