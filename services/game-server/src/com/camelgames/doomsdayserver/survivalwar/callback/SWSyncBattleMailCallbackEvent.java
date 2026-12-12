package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.legendwar.LegendWarMailManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncBattleMail;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarMailManager;

public class SWSyncBattleMailCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWSyncBattleMail.Response> clazz = RPCSWSyncBattleMail.Response.class;

    private RPCSWSyncBattleMail.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSyncBattleMail.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWSyncBattleMail-res:" + response);
        if (this.response.success) {
            SurvivalWarMailManager.createPvpMail(this.response.nodeId, this.response.startTime, this.response.finishTime, this.response.battleData, this.response.pvps);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.battleId;
    }

}
