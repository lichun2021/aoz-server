package com.camelgames.doomsdayserver.threekingdom.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKWarSetTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.callbacks.ValleyWarCallbackEvent;

public class TKWarSetTroopCallbackEvent extends ValleyWarCallbackEvent {
    public static Class<RPCTKWarSetTroop.Response> clazz = RPCTKWarSetTroop.Response.class;

    private RPCTKWarSetTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKWarSetTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKWarSetTroop-res:" + response);
        this.commitToSend(this.response);


    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
