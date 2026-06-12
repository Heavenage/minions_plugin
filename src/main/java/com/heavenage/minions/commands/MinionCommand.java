package com.heavenage.minions.commands;

import com.heavenage.minions.services.MinionModuleService;
import com.heavenage.minions.services.MinionPlacementService;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class MinionCommand extends AbstractCommandCollection {
    public MinionCommand(
            MinionPlacementService placementService,
            MinionModuleService moduleService
    ) {
        super("minion", "");

        addSubCommand(new MinionPlaceCmd("place", "Place minion", placementService));
        addSubCommand(new MinionListCmd("list", "List minions"));
        addSubCommand(new MinionCollectCmd("collect", "Collect minion"));
        addSubCommand(new MinionRemoveCmd(
                "remove",
                "Remove minion"
        ));

        addSubCommand(new MinionModuleCommand(
                "module",
                "Minion module commands",
                moduleService
        ));
    }
}