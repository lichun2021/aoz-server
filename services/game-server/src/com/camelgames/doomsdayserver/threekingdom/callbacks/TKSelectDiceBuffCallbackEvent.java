package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSelectDiceBuff;
import com.camelgames.doomsdayserver.service.LoggerService;

public class TKSelectDiceBuffCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKSelectDiceBuff.Response> clazz = RPCTKSelectDiceBuff.Response.class;

    private RPCTKSelectDiceBuff.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKSelectDiceBuff.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKSelectDiceBuff-res:" + response);
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
