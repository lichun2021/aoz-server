package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryRankInMap;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWQueryRankInMapCallbackEvent extends RWCallbackEvent {
    public static Class<RPCRWQueryRankInMap.Response> clazz = RPCRWQueryRankInMap.Response.class;

    private RPCRWQueryRankInMap.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWQueryRankInMap.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWQueryRankInMap-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            this.commitToSend(userId, this.response);
        }
    }
}
