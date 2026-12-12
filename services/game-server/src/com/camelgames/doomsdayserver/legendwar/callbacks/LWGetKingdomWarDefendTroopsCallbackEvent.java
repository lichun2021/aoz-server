package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWGetKingdomWarDefendTroopsCallbackEvent extends LWCallbackEvent {

    public static Class<RPCGetKingdomWarDefendTroops.Response> clazz = RPCGetKingdomWarDefendTroops.Response.class;

    private RPCGetKingdomWarDefendTroops.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetKingdomWarDefendTroops.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCGetKingdomWarDefendTroops-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
