package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAddMarchingTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWAddMarchingTroopCallbackEvent extends LWCallbackEvent {

    public static Class<RPCAddMarchingTroop.Response> clazz = RPCAddMarchingTroop.Response.class;

    private RPCAddMarchingTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAddMarchingTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCAddMarchingTroop-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCAddMarchingTroop.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
