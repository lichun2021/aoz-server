package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarError;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ValleyWarErrorCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarError.Response> clazz = RPCValleyWarError.Response.class;

    private RPCValleyWarError.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarError.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarError-res:" + response);
        RPCSync.Response sync = new RPCSync.Response();
        sync.success = false;
        sync.commonResponse = this.response.commonResponse;
        sync.sid = this.response.sid;
        sync.error = this.response.error;
        this.commitToSend(this.response.userId, sync);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
