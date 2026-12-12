package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CrossHeartBeatCallback extends AlliBattleCallbackDefaultImpl {

    public static Class<RPCCrossServerHeartBeat.Response> clazz = RPCCrossServerHeartBeat.Response.class;
    public RPCCrossServerHeartBeat.Response response;

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public void init(ResponseMessage message) {
        this.response = (RPCCrossServerHeartBeat.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("check allibattle callback msg:{}", this.response);
        if (response.success) {
            CrossServerProxy.instance.heartbeatSuccess(response.serverId, response.connectorId);
            CrossMineDataManager.instance.setServerStatus(response.serverId, response.status == 1);
        } 
    }
}
