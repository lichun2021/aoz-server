package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync.Response;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWError;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWErrorCallbackEvent extends RWCallbackEvent {
    public static Class<RPCRWError.Response> clazz = RPCRWError.Response.class;

    private RPCRWError.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWError.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.userId != null) {
            RPCSync.Response sync = new Response();
            sync.success = false;
            sync.commonResponse = this.response.commonResponse;
            sync.sid = this.response.sid;
            sync.error = this.response.error;
            sync.errorText = this.response.errorText;
            this.commitToSend(this.response.userId, sync);
            LoggerService.debug("RPCRWError-res with user:" + response);
        } else {
            LoggerService.debug("RPCRWError-res with no user:" + response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
