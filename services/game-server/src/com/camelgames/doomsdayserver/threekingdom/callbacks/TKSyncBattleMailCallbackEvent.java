package com.camelgames.doomsdayserver.threekingdom.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSyncBattleMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSyncBattleMail;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomMailManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarMailManager;

/**
 * 
 */
public class TKSyncBattleMailCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKSyncBattleMail.Response> clazz = RPCTKSyncBattleMail.Response.class;

    private RPCTKSyncBattleMail.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKSyncBattleMail.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKSyncBattleMail-res:" + response);
        if (this.response.success) {
            if (this.response.type == 1) {
                ThreeKingdomMailManager.createPvpMail(this.response.nodeId, this.response.startTime, this.response.finishTime, this.response.battleData, this.response.pvps, this.response.nodeScore);
            }

        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.battleId;
    }

}
