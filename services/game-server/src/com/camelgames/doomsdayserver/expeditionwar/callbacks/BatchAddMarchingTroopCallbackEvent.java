package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.expeditionwar.callbacks.EWCallbackEvent;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchAddMarchingTroop;
import com.camelgames.doomsdayserver.service.LoggerService;

public class BatchAddMarchingTroopCallbackEvent extends EWCallbackEvent {

    public static Class<RPCBatchAddMarchingTroop.Response> clazz = RPCBatchAddMarchingTroop.Response.class;

    private RPCBatchAddMarchingTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCBatchAddMarchingTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCBatchAddMarchingTroop-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
