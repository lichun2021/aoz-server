package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWGetNpcInfoCallbackEvent extends LWCallbackEvent {

    public static Class<RPCGetNpcInfo.Response> clazz = RPCGetNpcInfo.Response.class;

    private RPCGetNpcInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetNpcInfo.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCGetNpcInfo-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCGetNpcInfo.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
