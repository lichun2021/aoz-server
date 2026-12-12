package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWGetSmallMapDataCallbackEvent extends LWCallbackEvent {

    public static Class<RPCGetSmallMapData.Response> clazz = RPCGetSmallMapData.Response.class;

    private RPCGetSmallMapData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetSmallMapData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCGetSmallMapData-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCGetSmallMapData.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
