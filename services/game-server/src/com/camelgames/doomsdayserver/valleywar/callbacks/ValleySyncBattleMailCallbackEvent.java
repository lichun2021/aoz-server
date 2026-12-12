package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSyncBattleMail;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarMailManager;

/**
 * 
 */
public class ValleySyncBattleMailCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarSyncBattleMail.Response> clazz = RPCValleyWarSyncBattleMail.Response.class;

    private RPCValleyWarSyncBattleMail.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarSyncBattleMail.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarSyncBattleMail-res:" + response);
        if (this.response.success) {
            if (this.response.type == 1) {
                ValleyWarMailManager.createPvpMail(this.response.nodeId, this.response.startTime, this.response.finishTime, this.response.battleData, this.response.pvps, this.response.nodeScore);
            }

        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.battleId;
    }

}
