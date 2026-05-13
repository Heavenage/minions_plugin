package com.heavenage.friends.services;

import com.heavenage.database.databases.DatabaseManager;
import com.heavenage.database.databases.models.friends.ModelFriendship;
import com.heavenage.database.databases.models.friends.QueryModelFriendship;
import com.heavenage.friends.models.FriendListItem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.universe.Universe;
import io.ebean.Transaction;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FriendService {
    private static final HytaleLogger logger = HytaleLogger.getLogger();

    public FriendService(){}

    public void request(UUID from, UUID to, String senderUsername, String targetUsername){
        var db = DatabaseManager.GetSharedDatabase();

        try (Transaction t = db.beginTransaction()){
            ModelFriendship friendship = new ModelFriendship();
            friendship.Requester = from;
            friendship.Recipient = to;
            friendship.Status = ModelFriendship.FriendshipStatus.PENDING;
            friendship.RequesterUsername = senderUsername;
            friendship.RecipientUsername = targetUsername;

            db.save(friendship);
            t.commit();
        }catch(Exception ex){
            logger.atSevere().withCause(ex).log("Failed to request from %s to %s", from, to);
        }
    }

    public boolean accept(UUID from, UUID to) {
        var db = DatabaseManager.GetSharedDatabase();

        try (Transaction t = db.beginTransaction()){
            var updated = db.update(ModelFriendship.class)
                    .set("status", ModelFriendship.FriendshipStatus.ACCEPTED)
                    .where()
                    .eq(QueryModelFriendship.REQUESTER, from)
                    .eq(QueryModelFriendship.RECIPIENT, to)
                    .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.PENDING)
                    .update();

            t.commit();

            return updated != 0; // Запрос не найден
        }catch(Exception ex){
            logger.atSevere().withCause(ex).log("Failed to accept message from %s to %s", from, to);
            return false;
        }
    }

    public boolean deny(UUID from, UUID to) {
        var db = DatabaseManager.GetSharedDatabase();

        try (Transaction t = db.beginTransaction()){
            ModelFriendship request = new QueryModelFriendship(db)
                    .where()
                    .eq(QueryModelFriendship.REQUESTER, from)
                    .eq(QueryModelFriendship.RECIPIENT, to)
                    .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.PENDING)
                    .findOne();

            if (request == null) {
                return false;
            }

            db.delete(request);
            t.commit();
            return true;
        }catch (Exception ex){
            logger.atSevere().withCause(ex).log("Failed to deny friend request from %s to %s", from, to);
            return false;
        }
    }

    public List<FriendListItem> getFriendList(UUID playerUuid){
        var db = DatabaseManager.GetSharedDatabase();

        List<ModelFriendship> asRequester = new QueryModelFriendship(db)
                .where()
                .eq(QueryModelFriendship.REQUESTER, playerUuid)
                .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.ACCEPTED)
                .findList();

        List<ModelFriendship> asRecipient = new QueryModelFriendship(db)
                .where()
                .eq(QueryModelFriendship.RECIPIENT, playerUuid)
                .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.ACCEPTED)
                .findList();

        List<ModelFriendship> all = new ArrayList<>(asRequester);
        all.addAll(asRecipient);

        List<FriendListItem> friends = new ArrayList<>();
        for (ModelFriendship f : all) {
            var item = new FriendListItem();
            if (f.Requester.equals(playerUuid)) {
                item.UUID = f.Recipient;
                item.Username = f.RecipientUsername;
            } else {
                item.UUID = f.Requester;
                item.Username = f.RequesterUsername;
            }
            friends.add(item);
        }

        return friends;
    }

    public boolean isFriends(UUID from, UUID to){
        var db = DatabaseManager.GetSharedDatabase();

        return new QueryModelFriendship(db)
                .where()
                .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.ACCEPTED)
                .eq(QueryModelFriendship.REQUESTER, from).eq(QueryModelFriendship.RECIPIENT, to)
                .exists()
                ||
                new QueryModelFriendship(db)
                        .where()
                        .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.ACCEPTED)
                        .eq(QueryModelFriendship.REQUESTER, to).eq(QueryModelFriendship.RECIPIENT, from)
                        .exists();
    }

    public boolean removeFriend(UUID playerUuid, UUID friendUuid) {
        var db = DatabaseManager.GetSharedDatabase();

        List<ModelFriendship> playerAsRequester = new QueryModelFriendship(db)
                .where()
                .eq(QueryModelFriendship.REQUESTER, playerUuid)
                .eq(QueryModelFriendship.RECIPIENT, friendUuid)
                .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.ACCEPTED)
                .findList();

        List<ModelFriendship> playerAsRecipient = new QueryModelFriendship(db)
                .where()
                .eq(QueryModelFriendship.REQUESTER, friendUuid)
                .eq(QueryModelFriendship.RECIPIENT, playerUuid)
                .eq(QueryModelFriendship.STATUS, ModelFriendship.FriendshipStatus.ACCEPTED)
                .findList();

        boolean removed = false;

        try (Transaction t = db.beginTransaction()){
            for (ModelFriendship friendship : playerAsRequester) {
                db.delete(friendship);
                removed = true;
            }

            for (ModelFriendship friendship : playerAsRecipient) {
                db.delete(friendship);
                removed = true;
            }
            t.commit();
        }

        return removed;
    }
}
