package com.heavenage.minions.commands;

import com.heavenage.minions.services.MinionModuleService;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class MinionModuleCommand extends AbstractCommandCollection {
    public MinionModuleCommand(
            String name,
            String description,
            MinionModuleService moduleService
    ) {
        super(name, description);

        addSubCommand(new MinionModuleSetCmd(
                "set",
                "Install minion module",
                moduleService
        ));

        addSubCommand(new MinionModuleRemoveCmd(
                "remove",
                "Remove minion module",
                moduleService
        ));
    }
}