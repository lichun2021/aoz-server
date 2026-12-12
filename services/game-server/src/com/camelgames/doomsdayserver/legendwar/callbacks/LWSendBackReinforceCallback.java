package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWSendBackReinforceCallback extends LWCallbackEvent {

    public static Class<RPCSendBackReinforce.Response> clazz = RPCSendBackReinforce.Response.class;

    private RPCSendBackReinforce.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSendBackReinforce.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSendBackReinforce-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCSendBackReinforce.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
