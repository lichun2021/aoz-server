package com.camelgames.doomsdayserver.nppa.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaLog;
import com.camelgames.doomsdayserver.service.LoggerService;

public class NppaLogCallbackEvent extends NppaCallbackEvent {

    public static Class<RPCNppaLog.Response> clazz = RPCNppaLog.Response.class;

    private RPCNppaLog.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCNppaLog.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCNppaLog-res:" + response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
