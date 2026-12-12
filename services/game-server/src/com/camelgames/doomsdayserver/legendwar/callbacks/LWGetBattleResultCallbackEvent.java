package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWGetBattleResultCallbackEvent extends LWCallbackEvent {

    public static Class<RPCGetBattleResult.Response> clazz = RPCGetBattleResult.Response.class;

    private RPCGetBattleResult.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetBattleResult.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCGetBattleResult-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCGetBattleResult.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
