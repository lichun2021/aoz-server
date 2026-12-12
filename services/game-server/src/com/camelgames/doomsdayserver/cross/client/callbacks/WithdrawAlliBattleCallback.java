package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;

public class WithdrawAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCWithdrawAlliBattle.Response> clazz = RPCWithdrawAlliBattle.Response.class;

    private RPCWithdrawAlliBattle.Response response;

    @Override
    public void exec() {
        commitToSend(this.response);
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCWithdrawAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
