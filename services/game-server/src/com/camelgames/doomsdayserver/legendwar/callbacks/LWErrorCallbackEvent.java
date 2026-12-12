package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWError;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LWErrorCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWError.Response> clazz = RPCLWError.Response.class;

    private RPCLWError.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWError.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.userId != null) {
            RPCSync.Response sync = new RPCSync.Response();
            sync.success = false;
            sync.commonResponse = this.response.commonResponse;
            sync.sid = this.response.sid;
            sync.error = this.response.error;
            sync.errorText = this.response.errorText;
            this.commitToSend(this.response.userId, sync);
            LoggerService.debug("RPCLWError-res with user:" + response);
        } else {
            LoggerService.debug("RPCLWError-res with no user:" + response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
