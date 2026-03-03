package com.heavenage.friends.utils;

import com.hypixel.hytale.protocol.ItemWithAllMetadata;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.util.NotificationUtil;

public class FriendNotificationUtil {
    private static final ItemWithAllMetadata icon = new ItemStack("Furniture_Temple_Light_Statue", 1).toPacket();

    public static void show(PlayerRef playerRef, String text){
        var packetHandler = playerRef.getPacketHandler();
        var primaryMessage = Message.translation("ui.friends.friendNotificationLabel").color("#C2C4CE");
        var secondaryMessage = Message.raw(text).color("#CBCED9");
        NotificationUtil.sendNotification(
                packetHandler,
                primaryMessage,
                secondaryMessage,
                (ItemWithAllMetadata) icon);
    }

    public static void show(PlayerRef playerRef, Message message){
        var packetHandler = playerRef.getPacketHandler();
        var primaryMessage = Message.translation("ui.friends.friendNotificationLabel").color("#C2C4CE");
        var secondaryMessage = message.color("#CBCED9");
        NotificationUtil.sendNotification(
                packetHandler,
                primaryMessage,
                secondaryMessage,
                (ItemWithAllMetadata) icon);
    }
}
