package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class WorldMessage {
    ResponseMessage data;
    long userId;

    public WorldMessage(long userId, ResponseMessage data) {
        this.data = data;
        this.userId = userId;
    }

    public ResponseMessage getData() {
        return data;
    }

    public long getUserId() {
        return userId;
    }
}
