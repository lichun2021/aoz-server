package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCrossVoidResponse;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * 废弃,功能移动到CrossForwardOptimize
 */
@Deprecated
public class CrossVoidResponseCallback extends CrossCallbackEvent {

    public static Class<RPCCrossVoidResponse> clazz = RPCCrossVoidResponse.class;

    private RPCCrossVoidResponse response;

    @Override
    public void exec() {
        LoggerService.error("deprecated method invoke CrossVoidResponseCallback");
        commitToSend(this.response);
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossVoidResponse) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
