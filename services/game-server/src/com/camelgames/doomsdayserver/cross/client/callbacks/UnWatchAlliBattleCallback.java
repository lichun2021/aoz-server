package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUnWatchAlliBattle;

public class UnWatchAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCUnWatchAlliBattle.Response> clazz = RPCUnWatchAlliBattle.Response.class;

    private RPCUnWatchAlliBattle.Response response;

    @Override
    public void exec() {
        commitToSend(this.response);
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCUnWatchAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
