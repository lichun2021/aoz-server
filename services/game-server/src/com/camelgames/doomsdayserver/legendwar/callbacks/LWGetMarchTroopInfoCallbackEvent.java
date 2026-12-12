package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWGetMarchTroopInfoCallbackEvent extends LWCallbackEvent {

    public static Class<RPCGetMarchTroopInfo.Response> clazz = RPCGetMarchTroopInfo.Response.class;

    private RPCGetMarchTroopInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetMarchTroopInfo.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCGetMarchTroopInfo-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCGetMarchTroopInfo.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
