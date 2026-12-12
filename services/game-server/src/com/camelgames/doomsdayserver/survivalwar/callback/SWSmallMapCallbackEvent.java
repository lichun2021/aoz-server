package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSmallMap;
import com.camelgames.doomsdayserver.service.LoggerService;

import java.util.UUID;

public class SWSmallMapCallbackEvent extends SWCallbackEvent {
    public static Class<RPCSWSmallMap.Response> clazz = RPCSWSmallMap.Response.class;

    private RPCSWSmallMap.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSmallMap.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWSmallMap-res:" + response);
        if (this.response.success) {
            this.commitToSend(response.userId, response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }
}
