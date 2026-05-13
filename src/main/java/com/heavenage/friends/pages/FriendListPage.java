package com.heavenage.friends.pages;

import com.heavenage.friends.managers.LazyManager;
import com.heavenage.friends.models.FriendListItem;
import com.heavenage.friends.services.FriendService;
import com.heavenage.friends.utils.FriendNotificationUtil;
import com.heavenage.mail.managers.MailCallbackManager;
import com.heavenage.mail.services.MailManager;
import com.heavenage.mail.utils.MailNotificationUtil;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.common.util.StringCompareUtil;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.NameMatching;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAsset;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSkinComponent;
import com.hypixel.hytale.server.core.modules.i18n.I18nModule;
import com.hypixel.hytale.server.core.ui.PatchStyle;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import javax.annotation.Nonnull;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FriendListPage extends InteractiveCustomUIPage<FriendListPage.FriendListEventData> {
    private LazyManager<FriendService> manager;
    private List<FriendListItem> friendListItemList;
    private Path dataDirectory;

    @Nonnull
    private String searchQuery = "";

    public FriendListPage(PlayerRef playerRef, LazyManager<FriendService> manager, Path dataDirectory) {
        super(playerRef, CustomPageLifetime.CanDismiss, FriendListEventData.CODEC);
        this.manager = manager;
        this.friendListItemList = manager.get().getFriendList(playerRef.getUuid());
        this.dataDirectory = dataDirectory;
    }

    @Override
    public void build(Ref<EntityStore> ref, UICommandBuilder commands,
                      UIEventBuilder events, Store<EntityStore> store) {
        commands.append("Pages/FriendList.ui");

        events.addEventBinding(
                CustomUIEventBindingType.ValueChanged,
                "#SearchInput",
                EventData.of("@SearchQuery", "#SearchInput.Value"),
                false
        );

        events.addEventBinding(
                CustomUIEventBindingType.Activating,
                "#AddFriendButton",
                EventData.of("Action", "add")
                        .append("@FriendNickname", "#SearchInput.Value"),
                false
        );

        this.buildModelList(ref, store, commands, events);
//        commands.set("#MessageTheme.Text", message.Theme);



        // TODO: implement later
//        events.addEventBinding(
//                CustomUIEventBindingType.Activating,
//                "#AddFriendButton",
//                EventData.of("Action", "add"),
//                false
//        );
    }

    private void refreshFriendListUI(
            Ref<EntityStore> ref,
            Store<EntityStore> store
    ) {
        UICommandBuilder commandBuilder = new UICommandBuilder();
        UIEventBuilder eventBuilder = new UIEventBuilder();
        this.buildModelList(ref, store, commandBuilder, eventBuilder);
        this.sendUpdate(commandBuilder, eventBuilder, false);
    }

    private void buildModelList(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull UICommandBuilder commandBuilder, @Nonnull UIEventBuilder eventBuilder) {
        //commandBuilder.clear("#FriendItemContainer");
        commandBuilder.clear("#FriendItemContainer");
        List<FriendListItem> sortedList;

        if (!this.searchQuery.isEmpty()) {
            commandBuilder.set("#AddFriendButton.Visible", true);
            HashMap<FriendListItem, Integer> map = new HashMap<>(friendListItemList.size());

            for(var value : this.friendListItemList) {
                int fuzzyDistance = StringCompareUtil.getFuzzyDistance(
                        value.Username.toLowerCase(Locale.ROOT),
                        this.searchQuery.toLowerCase(Locale.ROOT),
                        Locale.ENGLISH
                );
                if (fuzzyDistance > 0) {
                    map.put(value, fuzzyDistance);
                }
            }

            Objects.requireNonNull(map);
            sortedList = map.entrySet().stream()
                    .sorted(Map.Entry.<FriendListItem, Integer>comparingByValue().reversed())
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        }else{
            commandBuilder.set("#AddFriendButton.Visible", false);
            sortedList = this.friendListItemList;
        }

        for(int i = 0; i < sortedList.size(); i++){
            var selector = "#FriendItemContainer[" + i + "]";

            eventBuilder.addEventBinding(
                    CustomUIEventBindingType.Activating,
                    selector + " #RemoveFriendButton",
                    EventData.of("Action", "remove")
                            .append("FriendUuid", sortedList.get(i).UUID.toString()),
                    false
            );

            commandBuilder.append("#FriendItemContainer", "Pages/Components/FriendListItem.ui");
            commandBuilder.set(selector + " #FriendName.Text", sortedList.get(i).Username.substring(1)); // TODO: надо проверять изменился ли ник или нет у друзей
            // TODO: отображать онлайн игрок или нет
            // TODO: добавить надпись при отсутствии друзей
            commandBuilder.set(selector + " #FriendListAvatar.Text", Character.toString(sortedList.get(i).Username.charAt(0))); // TODO: switch to user avatar when its available
        }
    }

    @Override
    public void handleDataEvent(Ref<EntityStore> ref, Store<EntityStore> store,
                                FriendListEventData data) {
        if (data.searchQuery != null) {
            this.searchQuery = data.searchQuery.trim().toLowerCase();
            UICommandBuilder commandBuilder = new UICommandBuilder();
            UIEventBuilder eventBuilder = new UIEventBuilder();
            commandBuilder.set("#AddFriendButton.Visible", true);
            this.buildModelList(ref, store, commandBuilder, eventBuilder);
            this.sendUpdate(commandBuilder, eventBuilder, false);
        }else{

            switch (data.action){
                case "remove":
                    UUID friendUuid = UUID.fromString(data.friendUuid);
                    boolean removed = manager.get().removeFriend(playerRef.getUuid(), friendUuid);

                    if (!removed) break;

                    this.friendListItemList.removeIf(friend -> friend.UUID.equals(friendUuid));
                    this.refreshFriendListUI(ref, store);

                    break;
                case "add":
                    var player = store.getComponent(ref, Player.getComponentType());
                    var playerWorld = player.getWorld();

                    var target = Universe.get().getPlayerByUsername(data.friendNickname, NameMatching.EXACT_IGNORE_CASE);
                    var targetRef = target.getReference();

                    if (targetRef != null){
                        var targetUuidComponent = store.getComponent(target.getReference(), UUIDComponent.getComponentType());
                        if (targetUuidComponent != null){
                            var targetUuid = targetUuidComponent.getUuid();
                            if (playerWorld != null){
                                CompletableFuture.runAsync(() -> {
                                    //            if (uuid.equals(targetUuid)){
//                                        playerRef.sendMessage(Message.translation("commands.friends.selfRequestRejected"));
//                                        return;
//                                    }
//
//                                    if (manager.get().isFriends(uuid, targetUuid)){
//                                        playerRef.sendMessage(Message.translation("commands.friends.alreadyFriendsRejected").param("username", targetPlayerRef.getUsername()));
//                                        return;
//                                    }

                                    manager.get().request(playerRef.getUuid(), targetUuid, player.getDisplayName(), data.friendNickname);

                                    player.sendMessage(Message.translation("commands.friends.addFriendSuccess"));

                                    var interactiveMsgText =
                                            I18nModule.get().getMessage(playerRef.getLanguage(), "commands.friends.addFriendRequestFrom")
                                                    + " "
                                                    + playerRef.getUsername();

                                    MailNotificationUtil.show(target, interactiveMsgText);


                                    MailManager.get().sendInteractiveMessage(
                                            targetUuid,
                                            "FriendListPage",
                                            interactiveMsgText,
                                            (accepted) -> {
                                                if (accepted){
                                                    manager.get().accept(playerRef.getUuid(), targetUuid);
                                                    FriendNotificationUtil.show(
                                                            playerRef,
                                                            Message
                                                                    .translation("ui.friends.requestSuccessfullyAccepted")
                                                                    .param("username", target.getUsername())
                                                    );
                                                }else{
                                                    manager.get().deny(playerRef.getUuid(), targetUuid);
                                                }
                                            }
                                    );
                                }, playerWorld);
                            }
                        }
                    }
                    break;
            }
        }
    }

    public static class FriendListEventData {
        public static final BuilderCodec<FriendListEventData> CODEC =
                BuilderCodec.builder(FriendListEventData.class, FriendListEventData::new)
                        .append(new KeyedCodec<>("Action", Codec.STRING),
                                (d, v) -> d.action = v, d -> d.action)
                        .add()
                        .append(new KeyedCodec<>("FriendUuid", Codec.STRING),
                                (d, v) -> d.friendUuid = v, d -> d.friendUuid)
                        .add()
                        .append(new KeyedCodec<>("@SearchQuery", Codec.STRING),
                                (d, v) -> d.searchQuery = v, d -> d.searchQuery)
                        .add()
                        .append(new KeyedCodec<>("@FriendNickname", Codec.STRING),
                                (d, v) -> d.friendNickname = v, d -> d.friendNickname)
                        .add()
                        .build();

        public String searchQuery;
        public String action;
        public String friendUuid;
        public String friendNickname;
    }
}
