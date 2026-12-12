package com.camelgames.doomsdayserver.nppa.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaError;

public class NppaErrorCallbackEvent extends NppaCallbackEvent {

    public static Class<RPCNppaError.Response> clazz = RPCNppaError.Response.class;

    private RPCNppaError.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCNppaError.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCNppaError-res:" + response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
