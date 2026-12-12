package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * TODO 跨服远征
 */
public class EWSyncAlliBattleCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWSyncAlliBattle.Response> clazz = RPCEWSyncAlliBattle.Response.class;

    private RPCEWSyncAlliBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWSyncAlliBattle.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWSyncAlliBattle-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
