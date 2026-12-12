package com.camelgames.doomsdayserver.crosskingdomwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarEnemyList;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CrossKingdomWarEnemyListCallback extends CrossKingdomWarCallbackEvent {

    public static Class<RPCCrossKingdomWarEnemyList.Response> clazz = RPCCrossKingdomWarEnemyList.Response.class;

    private RPCCrossKingdomWarEnemyList.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossKingdomWarEnemyList.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCCrossKingdomWarEnemyList-res:" + response);
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.innerReq.userId;
    }

}
