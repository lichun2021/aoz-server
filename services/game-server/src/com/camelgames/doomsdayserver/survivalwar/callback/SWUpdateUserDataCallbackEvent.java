package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUpdateUserData;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWUpdateUserDataCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWUpdateUserData.Response> clazz = RPCSWUpdateUserData.Response.class;

    private RPCSWUpdateUserData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWUpdateUserData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSWUpdateUserData-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
