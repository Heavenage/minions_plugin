package com.heavenage.minions.commands;

import com.heavenage.minions.services.MinionModuleService;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class MinionModuleSetCmd extends AbstractCommand {
    private final MinionModuleService moduleService;

    private final RequiredArg<Integer> slotArg;
    private final RequiredArg<String> moduleArg;

    public MinionModuleSetCmd(
            String name,
            String description,
            MinionModuleService moduleService
    ) {
        super(name, description);

        this.moduleService = moduleService;

        this.slotArg = this.withRequiredArg(
                "slot",
                "Minion slot",
                ArgTypes.INTEGER
        );

        this.moduleArg = this.withRequiredArg(
                "moduleId",
                "Module id",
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

        int slot = slotArg.get(context);
        String moduleId = moduleArg.get(context);

        world.execute(() -> {
            var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
            var player = store.getComponent(ref, Player.getComponentType());

            if (playerRef == null) {
                MinionCommandUtil.send(player, "PlayerRef not found.");
                return;
            }

            boolean result = moduleService.setModule(
                    playerRef,
                    slot,
                    moduleId
            );

            MinionCommandUtil.send(
                    player,
                    result
                            ? "Module installed: " + moduleId + " into slot " + slot
                            : "Failed to install module: " + moduleId
            );
        });

        return CompletableFuture.completedFuture(null);
    }
}