package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryNode;
import com.camelgames.doomsdayserver.service.LoggerService;

public class EWQueryNodeCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWQueryNode.Response> clazz = RPCEWQueryNode.Response.class;

    private RPCEWQueryNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWQueryNode.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWQueryNode-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
