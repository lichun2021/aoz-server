package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.legendwar.LegendWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncBattleMail;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LWSyncBattleMailCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWSyncBattleMail.Response> clazz = RPCLWSyncBattleMail.Response.class;

    private RPCLWSyncBattleMail.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWSyncBattleMail.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWSyncBattleMail-res:" + response);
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
