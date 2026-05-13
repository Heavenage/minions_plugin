package com.heavenage.friends.commands;

import com.heavenage.friends.commands.subcommands.AddFriendCmd;
import com.heavenage.friends.commands.subcommands.ListFriendCmd;
import com.heavenage.friends.managers.LazyManager;
import com.heavenage.friends.services.FriendService;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

import java.nio.file.Path;

public class FriendCommand extends AbstractCommandCollection {
    public FriendCommand(LazyManager<FriendService> manager, Path dataDirectory) {
        super("friends", "");
        addSubCommand(new AddFriendCmd("add", Message.translation("commands.friends.addFriendCommand ").getAnsiMessage(), manager));
        addSubCommand(new ListFriendCmd("list", Message.translation("commands.friends.listFriendCommand").getAnsiMessage(), manager, dataDirectory));
    }
}
