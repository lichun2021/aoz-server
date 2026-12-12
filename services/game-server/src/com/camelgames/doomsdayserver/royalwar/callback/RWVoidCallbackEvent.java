package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWVoid;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWVoidCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWVoid.Response> clazz = RPCRWVoid.Response.class;

    private RPCRWVoid.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWVoid.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWVoid-res:" + response);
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
