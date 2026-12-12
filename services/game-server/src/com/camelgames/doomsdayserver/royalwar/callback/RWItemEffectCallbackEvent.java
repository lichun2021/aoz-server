package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWItemEffect;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWItemEffectCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWItemEffect.Response> clazz = RPCRWItemEffect.Response.class;

    private RPCRWItemEffect.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWItemEffect.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWItemEffect-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
