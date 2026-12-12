package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackRally;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWSendBackRallyCallback extends LWCallbackEvent {

    public static Class<RPCSendBackRally.Response> clazz = RPCSendBackRally.Response.class;

    private RPCSendBackRally.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSendBackRally.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSendBackRally-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCSendBackRally.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
