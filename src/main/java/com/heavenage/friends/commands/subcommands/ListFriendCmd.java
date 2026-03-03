package com.heavenage.friends.commands.subcommands;

import com.heavenage.friends.managers.LazyManager;
import com.heavenage.friends.services.FriendManager;
import com.heavenage.friends.services.FriendService;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class ListFriendCmd extends AbstractCommand {
    private final LazyManager<FriendService> manager;

    public ListFriendCmd(String name, String description, LazyManager<FriendService> manager) {
        super(name, description);
        this.manager = manager;
    }

    @Nullable
    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        if (!(context.sender() instanceof Player player))
            return CompletableFuture.completedFuture(null);

        var ref = player.getReference();
        var store = ref.getStore();
        var world = player.getWorld();

        world.execute(() -> {
            var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
            var pageManager = player.getPageManager();
        });

        return CompletableFuture.completedFuture(null);
    }
}
