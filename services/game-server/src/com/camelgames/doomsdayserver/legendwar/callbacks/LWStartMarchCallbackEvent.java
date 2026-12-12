package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWStartMarch;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LWStartMarchCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWStartMarch.Response> clazz = RPCLWStartMarch.Response.class;

    private RPCLWStartMarch.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWStartMarch.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWStartMarch-res:" + response);
        this.commitToSend(this.response.userId, this.response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
