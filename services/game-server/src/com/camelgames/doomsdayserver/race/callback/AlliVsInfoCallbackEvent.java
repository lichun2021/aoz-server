package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsInfo;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsInfoCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsInfo.Response> clazz = RPCAlliVsInfo.Response.class;

    private RPCAlliVsInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsInfo.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsInfo-res:" + response);
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
