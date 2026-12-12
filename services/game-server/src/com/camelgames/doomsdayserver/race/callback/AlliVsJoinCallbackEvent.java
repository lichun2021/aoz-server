package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsJoin;
import com.camelgames.doomsdayserver.race.AlliVsFlagService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsJoinCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsJoin.Response> clazz = RPCAlliVsJoin.Response.class;

    private RPCAlliVsJoin.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsJoin.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsJoin-res:" + response);
        if (response.success) {
            AlliVsFlagService.instance.tryCreateFlagUser(response.innerReq.warId, response.innerReq.userId, response.innerReq.allianceId);
        }
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
