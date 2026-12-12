package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncTroop;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * TODO 跨服远征
 */
public class EWSyncTroopCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWSyncTroop.Response> clazz = RPCEWSyncTroop.Response.class;

    private RPCEWSyncTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWSyncTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWSyncTroop-res:" + response);
        if (this.response.success) {
            RPCSync.Response resp = new RPCSync.Response();
            resp.success = true;
            resp.sid = this.response.sid;
            resp.commonResponse = this.response.commonResponse;
            this.commitToSend(this.response.userId, resp);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
