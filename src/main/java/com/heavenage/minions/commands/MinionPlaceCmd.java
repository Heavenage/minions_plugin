package com.heavenage.minions.commands;

import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.services.MinionPlacementService;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class MinionPlaceCmd extends AbstractCommand {
    private final MinionPlacementService placementService;

    private final RequiredArg<String> minionArg;

    public MinionPlaceCmd(
            String name,
            String description,
            MinionPlacementService placementService
    ) {
        super(name, description);

        this.placementService = placementService;

        this.minionArg = this.withRequiredArg(
                "minionId",
                "Minion id",
                ArgTypes.STRING
        );
    }

    @Nullable
    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        if (!context.isPlayer())
            return CompletableFuture.completedFuture(null);

        var ref = context.senderAsPlayerRef();
        var store = ref.getStore();
        var world = store.getExternalData().getWorld();

        String minionId = minionArg.get(context);

        world.execute(() -> {
            var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
            var player = store.getComponent(ref, Player.getComponentType());

            if (playerRef == null) {
                MinionCommandUtil.send(player, "PlayerRef not found.");
                return;
            }

            boolean placed = placementService.placeAtPlayerPosition(
                    playerRef,
                    player.getReference().getStore(),
                    minionId
            );

            MinionCommandUtil.send(
                    player,
                    placed
                            ? "Minion placed: " + minionId
                            : "Failed to place minion: " + minionId
            );
        });

        return CompletableFuture.completedFuture(null);
    }
}