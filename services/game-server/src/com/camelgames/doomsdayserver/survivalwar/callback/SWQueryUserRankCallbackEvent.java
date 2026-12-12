package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryAlliRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryUserRank;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWQueryUserRankCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWQueryUserRank.Response> clazz = RPCSWQueryUserRank.Response.class;
    private RPCSWQueryUserRank.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWQueryUserRank.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWQueryUserRank-res:" + response);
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
