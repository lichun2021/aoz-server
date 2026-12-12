package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryAlliRank;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWQueryAlliRankCallbackEvent extends SWCallbackEvent {
    
    public static Class<RPCSWQueryAlliRank.Response> clazz = RPCSWQueryAlliRank.Response.class;
    private RPCSWQueryAlliRank.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWQueryAlliRank.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWQueryAlliRank-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.innerReq.warId;
    }
}
