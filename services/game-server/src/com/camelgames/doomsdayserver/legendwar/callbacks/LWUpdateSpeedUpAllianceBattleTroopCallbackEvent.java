package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWUpdateSpeedUpAllianceBattleTroopCallbackEvent extends LWCallbackEvent {

    public static Class<RPCUpdateSpeedUpAllianceBattleTroop.Response> clazz = RPCUpdateSpeedUpAllianceBattleTroop.Response.class;

    private RPCUpdateSpeedUpAllianceBattleTroop.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCUpdateSpeedUpAllianceBattleTroop.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCUpdateSpeedUpAllianceBattleTroop-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCUpdateSpeedUpAllianceBattleTroop.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
