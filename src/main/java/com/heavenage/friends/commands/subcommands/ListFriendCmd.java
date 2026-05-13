package com.heavenage.friends.commands.subcommands;

import com.heavenage.friends.managers.LazyManager;
import com.heavenage.friends.pages.FriendListPage;
import com.heavenage.friends.services.FriendManager;
import com.heavenage.friends.services.FriendService;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public class ListFriendCmd extends AbstractCommand {
    private final LazyManager<FriendService> manager;
    private Path dataDirectory;

    public ListFriendCmd(String name, String description, LazyManager<FriendService> manager, Path dataDirectory) {
        super(name, description);
        this.manager = manager;
        this.dataDirectory = dataDirectory;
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

            pageManager.openCustomPage(ref, store, new FriendListPage(playerRef, manager, this.dataDirectory));
        });

        return CompletableFuture.completedFuture(null);
    }
}
