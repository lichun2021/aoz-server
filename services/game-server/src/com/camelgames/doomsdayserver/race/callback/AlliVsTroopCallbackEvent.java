package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsTroop;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsTroopCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsTroop.Response> clazz = RPCAlliVsTroop.Response.class;

    private RPCAlliVsTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsTroop-res:" + response);
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
