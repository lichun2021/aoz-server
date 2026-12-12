package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsHistoryInfo;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsHistotryInfoCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsHistoryInfo.Response> clazz = RPCAlliVsHistoryInfo.Response.class;

    private RPCAlliVsHistoryInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsHistoryInfo.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsHistoryInfo-res:" + response);
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
