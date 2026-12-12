package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWVoid;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LWVoidCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWVoid.Response> clazz = RPCLWVoid.Response.class;

    private RPCLWVoid.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWVoid.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWVoid-res:" + response);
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
