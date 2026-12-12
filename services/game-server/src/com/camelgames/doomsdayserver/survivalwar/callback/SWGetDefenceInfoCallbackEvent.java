package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetDefenceInfo;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWGetDefenceInfoCallbackEvent extends SWCallbackEvent {
    public static Class<RPCSWGetDefenceInfo.Response> clazz = RPCSWGetDefenceInfo.Response.class;

    private RPCSWGetDefenceInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWGetDefenceInfo.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWGetDefenceInfo-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
