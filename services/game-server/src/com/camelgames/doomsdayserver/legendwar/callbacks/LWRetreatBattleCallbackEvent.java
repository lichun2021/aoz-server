package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWRetreatBattleCallbackEvent extends LWCallbackEvent {

    public static Class<RPCRetreatBattle.Response> clazz = RPCRetreatBattle.Response.class;

    private RPCRetreatBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRetreatBattle.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCRetreatBattle-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCRetreatBattle.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
