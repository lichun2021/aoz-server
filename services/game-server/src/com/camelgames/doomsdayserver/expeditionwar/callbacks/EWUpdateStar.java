package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUpdateStar;
import com.camelgames.doomsdayserver.service.LoggerService;

public class EWUpdateStar extends EWCallbackEvent {

    public static Class<RPCEWUpdateStar.Response> clazz = RPCEWUpdateStar.Response.class;

    private RPCEWUpdateStar.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWUpdateStar.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWUpdateStar-res:" + response);
        if (this.response.userId != null) {
            this.commitToSend(this.response.userId, this.response);
        }
        if (this.response.success) {
            ExpeditionWarMailManager.tryCreateSetStarMail(this.response.userId, 0);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
