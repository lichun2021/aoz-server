package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWError;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * TODO 跨服远征
 */
public class EWErrorCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWError.Response> clazz = RPCEWError.Response.class;

    private RPCEWError.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWError.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWError-res:" + response);
        RPCSync.Response sync = new RPCSync.Response();
        sync.success = false;
        sync.commonResponse = this.response.commonResponse;
        sync.sid = this.response.sid;
        sync.error = this.response.error;
        sync.errorText = this.response.errorText;
        this.commitToSend(this.response.userId, sync);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
