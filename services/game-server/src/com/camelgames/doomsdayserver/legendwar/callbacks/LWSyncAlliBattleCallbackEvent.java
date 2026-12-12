package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LWSyncAlliBattleCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWSyncAlliBattle.Response> clazz = RPCLWSyncAlliBattle.Response.class;

    private RPCLWSyncAlliBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWSyncAlliBattle.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCLWSyncAlliBattle-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
