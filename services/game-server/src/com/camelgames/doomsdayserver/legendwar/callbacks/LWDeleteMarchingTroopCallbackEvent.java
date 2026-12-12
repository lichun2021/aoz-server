package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWDeleteMarchingTroopCallbackEvent extends LWCallbackEvent {

    public static Class<RPCDeleteMarchingTroop.Response> clazz = RPCDeleteMarchingTroop.Response.class;

    private RPCDeleteMarchingTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCDeleteMarchingTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCDeleteMarchingTroop-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCDeleteMarchingTroop.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
