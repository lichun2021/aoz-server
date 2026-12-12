package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWVoid;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * TODO 跨服远征
 */
public class EWVoidCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWVoid.Response> clazz = RPCEWVoid.Response.class;

    private RPCEWVoid.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWVoid.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWVoid-res:" + response);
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
