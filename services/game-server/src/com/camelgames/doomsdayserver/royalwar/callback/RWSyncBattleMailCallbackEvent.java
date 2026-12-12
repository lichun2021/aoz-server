package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.legendwar.LegendWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncBattleMail;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWSyncBattleMailCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncBattleMail.Response> clazz = RPCRWSyncBattleMail.Response.class;

    private RPCRWSyncBattleMail.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncBattleMail.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWSyncBattleMail-res:" + response);
        if (this.response.success) {
            if (this.response.type == 1) {
                LegendWarMailManager.createPvpMail(this.response.nodeId, this.response.startTime, this.response.finishTime, this.response.battleData, this.response.pvps);
            }
            if (this.response.type == 2) {
                LegendWarMailManager.createSpyPassiveMail(this.response.spyPassiveMail);
            }
            if (this.response.type == 3) {
                LegendWarMailManager.createSpyActiveMail(this.response.spyActiveMail);
            }
            if (this.response.type == 4) {
                LegendWarMailManager.createPveMail(this.response.nodeId, this.response.startTime, this.response.finishTime, this.response.battleData, this.response.pve);
            }
            if (this.response.type == 5) {
                LegendWarMailManager.createActivityMonsterMil(this.response.nodeId, this.response.startTime, this.response.finishTime, this.response.battleData, this.response.monsters);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.battleId;
    }

}
