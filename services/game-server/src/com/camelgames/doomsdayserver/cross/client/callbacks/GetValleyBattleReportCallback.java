package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyGetBattleReport;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class GetValleyBattleReportCallback extends CrossCallbackEvent {

    public static Class<RPCValleyGetBattleReport.Response> clazz = RPCValleyGetBattleReport.Response.class;

    private RPCValleyGetBattleReport.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyGetBattleReport.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCGetValleyBattleReport-res:" + response);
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
