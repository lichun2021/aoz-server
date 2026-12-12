package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWVoid;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWVoidCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWVoid.Response> clazz = RPCSWVoid.Response.class;

    private RPCSWVoid.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWVoid.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWVoid-res:" + response);
        RPCSync.Response sync = new RPCSync.Response();
        sync.success = true;
        sync.commonResponse = this.response.commonResponse;
        this.commitToSend(this.response.userId, sync);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
