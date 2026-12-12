package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarDeclare;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class CrossWarDeclareCallback extends CrossCallbackEvent {

    public static Class<RPCCrossWarDeclare.Response> clazz = RPCCrossWarDeclare.Response.class;

    private RPCCrossWarDeclare.Response response;

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCrossWarDeclare-res:" + response);
        }
        if (this.response.userId != null && this.response.userId > 0) {
            WorldMessageManager.instance.send(response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossWarDeclare.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
