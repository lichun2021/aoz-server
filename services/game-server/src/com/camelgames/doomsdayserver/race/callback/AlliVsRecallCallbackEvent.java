package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsRecall;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsRecallCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsRecall.Response> clazz = RPCAlliVsRecall.Response.class;

    private RPCAlliVsRecall.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsRecall.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsRecall-res:" + response);
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
