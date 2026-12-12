package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.doomsdayserver.service.LoggerService;

public class BatchUpdateSpeedUpAllianceBattleTroopCallbackEvent extends EWCallbackEvent {

    public static Class<RPCBatchUpdateSpeedUpAllianceBattleTroop.Response> clazz = RPCBatchUpdateSpeedUpAllianceBattleTroop.Response.class;

    private RPCBatchUpdateSpeedUpAllianceBattleTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCBatchUpdateSpeedUpAllianceBattleTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCBatchUpdateSpeedUpAllianceBattleTroop-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
