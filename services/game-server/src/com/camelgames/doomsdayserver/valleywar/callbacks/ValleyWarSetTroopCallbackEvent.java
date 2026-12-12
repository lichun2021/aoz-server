package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSetTroop;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ValleyWarSetTroopCallbackEvent extends ValleyWarCallbackEvent {
    public static Class<RPCValleyWarSetTroop.Response> clazz = RPCValleyWarSetTroop.Response.class;

    private RPCValleyWarSetTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarSetTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarSetTroop-res:" + response);
        this.commitToSend(this.response);


    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
