package com.camelgames.doomsdayserver.race.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.race.RPCAlliVsApply;
import com.camelgames.doomsdayserver.race.AlliVsMailManager;
import com.camelgames.doomsdayserver.service.LoggerService;

public class AlliVsApplyCallbackEvent extends AlliVsServerCallbackEvent {

    public static Class<RPCAlliVsApply.Response> clazz = RPCAlliVsApply.Response.class;

    private RPCAlliVsApply.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAlliVsApply.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCAlliVsApply-res:" + response);
        if (response.success) {
            AlliVsMailManager.checkAnSendAllianceApplyMail(this.response.innerReq.warId, this.response.innerReq.allianceId);
        }
        this.commitToSend(response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
