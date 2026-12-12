package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class CrossWarInfoCallback extends CrossCallbackEvent {

    public static Class<RPCCrossWarInfo.Response> clazz = RPCCrossWarInfo.Response.class;

    private RPCCrossWarInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossWarInfo.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCrossWarInfo-res:" + response);
        }
        if (this.response.userId != null && this.response.userId > 0) {
            this.response.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(this.response.innerReq.allianceId, this.response.battleScore);
            WorldMessageManager.instance.send(this.response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
