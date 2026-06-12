package com.heavenage.minions.commands;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public final class MinionCommandUtil {
    private MinionCommandUtil() {
    }

    public static void send(Player player, String message) {
        var ref = player.getReference();
        var store = ref.getStore();

        var playerRef = store.getComponent(ref, PlayerRef.getComponentType());

        playerRef.sendMessage(Message.raw(message));
    }
}