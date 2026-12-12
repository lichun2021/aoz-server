package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCMoveAlliBattle;

public class MoveAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCMoveAlliBattle.Response> clazz = RPCMoveAlliBattle.Response.class;

    private RPCMoveAlliBattle.Response response;

    @Override
    public void exec() {
        commitToSend(this.response);
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCMoveAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
