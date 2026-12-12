package com.camelgames.doomsdayserver.battlechat.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCSyncBattleChat;

public class BCSyncBattleChatCallbackEvent extends BCCallbackEvent {

    public static Class<RPCSyncBattleChat.Response> clazz = RPCSyncBattleChat.Response.class;

    private RPCSyncBattleChat.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSyncBattleChat.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.success) {

        }
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
