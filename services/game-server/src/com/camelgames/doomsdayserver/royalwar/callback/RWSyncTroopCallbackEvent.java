package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

public class RWSyncTroopCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncTroop.Response> clazz = RPCRWSyncTroop.Response.class;

    private RPCRWSyncTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCRWSyncTroop-res:" + response);
        if (this.response.success) {
            RPCSync.Response resp = new RPCSync.Response();
            resp.success = true;
            resp.sid = this.response.sid;
            resp.commonResponse = this.response.commonResponse;
            this.commitToSend(this.response.userId, resp);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCLWSyncTroop.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
