package com.heavenage.friends.services;

public class FriendManager {
    private static FriendService friendService;
    public static FriendService get(){
        return friendService;
    }

    public static void set(FriendService service) { friendService = service; }
}
