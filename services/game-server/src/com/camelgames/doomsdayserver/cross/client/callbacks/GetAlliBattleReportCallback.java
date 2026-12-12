package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetAlliBattleReport;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class GetAlliBattleReportCallback extends CrossCallbackEvent {

    public static Class<RPCGetAlliBattleReport.Response> clazz = RPCGetAlliBattleReport.Response.class;

    private RPCGetAlliBattleReport.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetAlliBattleReport.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCGetAlliBattleReport-res:" + response);
        }
        if (this.response.userId != null && this.response.userId > 0) {
            WorldMessageManager.instance.send(response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
