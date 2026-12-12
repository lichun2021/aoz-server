package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.legendwar.callbacks.LWCallbackEvent;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCCrossMineServerError;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CrossMineServerErrorCallbackEvent extends LWCallbackEvent {

    public static Class<RPCCrossMineServerError.Response> clazz = RPCCrossMineServerError.Response.class;

    private RPCCrossMineServerError.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossMineServerError.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.userId != null) {
            if (CrossMineLocalService.instance.processErrorMsg(response.userId, response.getAction(), response.error, response.msgUUID)) {
                RPCSync.Response sync = new RPCSync.Response();
                sync.success = false;
                sync.commonResponse = this.response.commonResponse;
                sync.sid = this.response.sid;
                sync.error = this.response.error;
                this.commitToSend(this.response.userId, sync);
                LoggerService.debug("RPCCrossMineServerError with user:" + response);
            }
        } else {
            LoggerService.debug("RPCCrossMineServerError with no user:" + response);
        }
    }

}
