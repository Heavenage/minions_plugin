package com.heavenage.friends;

import com.heavenage.friends.commands.FriendCommand;
import com.heavenage.friends.managers.LazyManager;
import com.heavenage.friends.services.FriendManager;
import com.heavenage.friends.services.FriendService;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

import javax.annotation.Nonnull;
import java.nio.file.Path;

public class Main extends JavaPlugin {
    private LazyManager<FriendService> manager = new LazyManager<>();

    public Main(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {

        this.getCommandRegistry().registerCommand(new FriendCommand(manager, this.getDataDirectory()));
    }

    @Override
    protected void start(){
        var service = new FriendService();
        FriendManager.set(service);
        manager.init(service);
    }
}