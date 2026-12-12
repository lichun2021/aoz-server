package com.camelgames.doomsdayserver.nppa.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaVoid;
import com.camelgames.doomsdayserver.service.LoggerService;

public class NppaVoidCallbackEvent extends NppaCallbackEvent {

    public static Class<RPCNppaVoid.Response> clazz = RPCNppaVoid.Response.class;

    private RPCNppaVoid.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCNppaVoid.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCNppaVoid-res:" + response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
