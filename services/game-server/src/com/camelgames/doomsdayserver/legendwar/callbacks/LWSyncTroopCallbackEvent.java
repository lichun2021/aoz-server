package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

public class LWSyncTroopCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWSyncTroop.Response> clazz = RPCLWSyncTroop.Response.class;

    private RPCLWSyncTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWSyncTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWSyncTroop-res:" + response);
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
