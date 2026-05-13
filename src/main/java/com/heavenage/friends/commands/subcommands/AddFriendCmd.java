package com.heavenage.friends.commands.subcommands;

import com.heavenage.friends.managers.LazyManager;
import com.heavenage.friends.services.FriendService;
import com.heavenage.friends.utils.FriendNotificationUtil;
import com.heavenage.mail.services.MailManager;
import com.heavenage.mail.utils.MailNotificationUtil;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.NameMatching;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.i18n.I18nModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class AddFriendCmd extends AbstractCommand {
    private final LazyManager<FriendService> manager;

    private final RequiredArg<String> playerArg;

    public AddFriendCmd(String name, String description, LazyManager<FriendService> manager) {
        super(name, description);
        playerArg = withRequiredArg("player", Message.translation("commands.friends.addFriendPlayerArg").getAnsiMessage(), ArgTypes.STRING);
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


        String targetPlayer = playerArg.get(context);
        String targetPlayerUsername;

        PlayerRef targetPlayerRef;

        try{
            targetPlayerRef = Universe.get().getPlayerByUsername(targetPlayer, NameMatching.EXACT_IGNORE_CASE);
            targetPlayerUsername = targetPlayerRef.getUsername();
        }catch (Exception ex){
            player.sendMessage(Message.translation("commands.friends.addFriendFailedOnFind"));
            return CompletableFuture.completedFuture(null);
        }

        world.execute(() -> {
            var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
            var uuid = playerRef.getUuid();
            String senderUsername = playerRef.getUsername();
            var targetUuid = targetPlayerRef.getUuid();

            // TODO: вернуть после тестов
//            if (uuid.equals(targetUuid)){
//                playerRef.sendMessage(Message.translation("commands.friends.selfRequestRejected"));
//                return;
//            }
//
//            if (manager.get().isFriends(uuid, targetUuid)){
//                playerRef.sendMessage(Message.translation("commands.friends.alreadyFriendsRejected").param("username", targetPlayerRef.getUsername()));
//                return;
//            }

            manager.get().request(uuid, targetUuid, senderUsername, targetPlayerUsername);

            player.sendMessage(Message.translation("commands.friends.addFriendSuccess"));

            // TODO: вообще костыль, но похер, т.к. интерактивные сообщения не хранятся между сессиями
            var interactiveMsgText =
                    I18nModule.get().getMessage(playerRef.getLanguage(), "commands.friends.addFriendRequestFrom")
                            + " "
                            + playerRef.getUsername();

            MailNotificationUtil.show(targetPlayerRef, interactiveMsgText);


            MailManager.get().sendInteractiveMessage(
                    targetUuid,
                    this.getName(),
                    interactiveMsgText,
                    (accepted) -> {
                        if (accepted){
                            manager.get().accept(uuid, targetUuid);
                            FriendNotificationUtil.show(
                                    playerRef,
                                    Message
                                            .translation("ui.friends.requestSuccessfullyAccepted")
                                            .param("username", targetPlayerRef.getUsername())
                            );
                        }else{
                            manager.get().deny(uuid, targetUuid);
                        }
                    }
            );
        });

        return CompletableFuture.completedFuture(null);
    }
}
