package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarVoid;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ValleyWarVoidCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarVoid.Response> clazz = RPCValleyWarVoid.Response.class;

    private RPCValleyWarVoid.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarVoid.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarVoid-res:" + response);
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
