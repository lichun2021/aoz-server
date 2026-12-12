package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattleQuickFightResult;

public class SendAlliBattleQuickFightResultCallback extends CrossCallbackEvent {

    public static Class<RPCSendAlliBattleQuickFightResult.Response> clazz = RPCSendAlliBattleQuickFightResult.Response.class;

    private RPCSendAlliBattleQuickFightResult.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSendAlliBattleQuickFightResult.Response) message;
    }

    @Override
    public void exec() {
        commitToSend(this.response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
