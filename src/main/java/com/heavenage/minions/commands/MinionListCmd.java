package com.heavenage.minions.commands;

import com.heavenage.minions.MinionApi;
import com.heavenage.minions.api.MinionService;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class MinionListCmd extends AbstractCommand {

    public MinionListCmd(
            String name,
            String description
    ) {
        super(name, description);
    }

    @Nullable
    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        if (!context.isPlayer())
            return CompletableFuture.completedFuture(null);

        var ref = context.senderAsPlayerRef();
        var store = ref.getStore();
        var world = store.getExternalData().getWorld();

        world.execute(() -> {
            var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
            var player = store.getComponent(ref, Player.getComponentType());

            if (playerRef == null) {
                MinionCommandUtil.send(player, "PlayerRef not found.");
                return;
            }

            var minions = MinionApi.get().list(playerRef.getUuid());

            if (minions.isEmpty()) {
                MinionCommandUtil.send(player, "No minions.");
                return;
            }

            MinionCommandUtil.send(player, "Minions:");

            for (var minion : minions) {
                MinionCommandUtil.send(
                        player,
                        "- slot " + minion.slot
                                + " | " + minion.minionId
                                + " tier " + minion.tier
                                + " | stored=" + minion.storedAmount
                );
            }
        });

        return CompletableFuture.completedFuture(null);
    }
}