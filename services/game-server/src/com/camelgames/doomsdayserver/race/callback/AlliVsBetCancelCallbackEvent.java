package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsBetCancel;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsBetCancelCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsBetCancel.Response> clazz = RPCAlliVsBetCancel.Response.class;

    private RPCAlliVsBetCancel.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsBetCancel.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsBetCancel-res:" + response);
        this.commitToSend(response);
        if (this.response.success) {
            AlliVsDataManager.instance.updateAlliVsBetLimit(this.response.recordId, this.response.warId, this.response.userId, this.response.serverId, this.response.bet16, this.response.bet8,
                    this.response.bet4, this.response.bet2, this.response.bet1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
