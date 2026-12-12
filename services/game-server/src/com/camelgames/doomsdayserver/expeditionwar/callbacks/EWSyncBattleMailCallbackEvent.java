package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncBattleMail;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * TODO 跨服远征
 */
public class EWSyncBattleMailCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWSyncBattleMail.Response> clazz = RPCEWSyncBattleMail.Response.class;

    private RPCEWSyncBattleMail.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWSyncBattleMail.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWSyncBattleMail-res:" + response);
        if (this.response.success) {
            if (this.response.type == 1) {
                ExpeditionWarMailManager.createPvpMail(this.response.nodeId, this.response.startTime, this.response.finishTime, this.response.battleData, this.response.pvps);
            }
            if (this.response.type == 2) {
                ExpeditionWarMailManager.createSpyPassiveMail(this.response.spyPassiveMail);
            }
            if (this.response.type == 3) {
                ExpeditionWarMailManager.createSpyActiveMail(this.response.spyActiveMail);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.battleId;
    }

}
