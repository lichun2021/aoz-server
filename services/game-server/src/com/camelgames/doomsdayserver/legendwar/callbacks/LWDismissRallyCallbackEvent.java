package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissRally;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWDismissRallyCallbackEvent extends LWCallbackEvent {

    public static Class<RPCDismissRally.Response> clazz = RPCDismissRally.Response.class;

    private RPCDismissRally.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCDismissRally.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCUseSkill-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCDeleteMarchingTroop.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
