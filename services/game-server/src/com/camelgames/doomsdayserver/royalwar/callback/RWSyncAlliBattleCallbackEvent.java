package com.camelgames.doomsdayserver.royalwar.callback;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

public class RWSyncAlliBattleCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncAlliBattle.Response> clazz = RPCRWSyncAlliBattle.Response.class;

    private RPCRWSyncAlliBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncAlliBattle.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCRWSyncAlliBattle-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
