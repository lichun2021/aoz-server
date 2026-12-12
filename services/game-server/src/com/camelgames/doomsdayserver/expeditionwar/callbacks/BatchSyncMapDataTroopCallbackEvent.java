package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.expeditionwar.callbacks.EWCallbackEvent;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapDataTroop;
import com.camelgames.doomsdayserver.service.LoggerService;

public class BatchSyncMapDataTroopCallbackEvent extends EWCallbackEvent {

    public static Class<RPCSyncMapDataTroop.Response> clazz = RPCSyncMapDataTroop.Response.class;

    private RPCSyncMapDataTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSyncMapDataTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSyncMapDataTroop-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
