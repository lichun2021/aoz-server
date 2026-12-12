package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsBet;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsBetCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsBet.Response> clazz = RPCAlliVsBet.Response.class;

    private RPCAlliVsBet.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsBet.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsBet-res:" + response);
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
