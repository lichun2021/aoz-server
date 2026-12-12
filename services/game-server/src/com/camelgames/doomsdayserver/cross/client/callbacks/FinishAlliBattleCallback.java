package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.manager.SettleMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCFinishAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;

public class FinishAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCFinishAlliBattle.Response> clazz = RPCFinishAlliBattle.Response.class;

    private RPCFinishAlliBattle.Response response;

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("FinishAlliBattleCallback-res:" + response);
        }
        try {
            SettleMailManager.sendSettleMail(this.response.warId);
        } catch (Exception e) {
            LoggerService.error(this.getClass().getSimpleName() + e.getMessage());
        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCFinishAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.warId;
    }

}
