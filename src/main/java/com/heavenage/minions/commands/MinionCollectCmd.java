package com.heavenage.minions.commands;

import com.heavenage.minions.MinionApi;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class MinionCollectCmd extends AbstractCommand {
    private final RequiredArg<Integer> slotArg;

    public MinionCollectCmd(
            String name,
            String description
    ) {
        super(name, description);

        this.slotArg = this.withRequiredArg(
                "slot",
                "Minion slot",
                ArgTypes.INTEGER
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

        int slot = slotArg.get(context);

        world.execute(() -> {
            var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
            var player = store.getComponent(ref, Player.getComponentType());

            if (playerRef == null) {
                MinionCommandUtil.send(player, "PlayerRef not found.");
                return;
            }

            var result = MinionApi.get().collect(playerRef, slot);

            if (result == null) {
                MinionCommandUtil.send(player, "Minion not found: slot " + slot);
                return;
            }

            if (!result.hasCollected()) {
                MinionCommandUtil.send(player, "Nothing to collect.");
                return;
            }

            MinionCommandUtil.send(
                    player,
                    "Collected "
                            + result.collectedAmount
                            + " "
                            + result.resourceId
                            + " from slot "
                            + slot
            );
        });

        return CompletableFuture.completedFuture(null);
    }
}