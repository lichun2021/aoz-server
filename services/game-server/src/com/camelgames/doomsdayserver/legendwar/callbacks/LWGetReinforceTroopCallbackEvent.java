package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWGetReinforceTroopCallbackEvent extends LWCallbackEvent {

    public static Class<RPCGetReinforceTroop.Response> clazz = RPCGetReinforceTroop.Response.class;

    private RPCGetReinforceTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetReinforceTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCGetReinforceTroop-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCGetReinforceTroop.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
