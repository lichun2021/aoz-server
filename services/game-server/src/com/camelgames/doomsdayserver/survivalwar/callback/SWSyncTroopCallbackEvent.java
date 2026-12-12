package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTroop;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWSyncTroopCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWSyncTroop.Response> clazz = RPCSWSyncTroop.Response.class;

    private RPCSWSyncTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSyncTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSWSyncTroop-res:" + response);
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
