package com.heavenage.minions.commands;

import com.heavenage.minions.MinionApi;
import com.heavenage.minions.api.MinionService;
import com.heavenage.minions.services.MinionRuntimeEntityService;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class MinionRemoveCmd extends AbstractCommand {
    private final MinionRuntimeEntityService runtimeEntityService;
    private final RequiredArg<Integer> slotArg;

    public MinionRemoveCmd(
            String name,
            String description
    ) {
        super(name, description);
        this.runtimeEntityService = MinionApi.getRuntimeEntityService();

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

            boolean removed = runtimeEntityService.removePlayerMinion(
                    playerRef,
                    slot
            );

            MinionCommandUtil.send(
                    player,
                    removed
                            ? "Minion removed from slot " + slot
                            : "Minion not found in slot " + slot
            );
        });

        return CompletableFuture.completedFuture(null);
    }
}