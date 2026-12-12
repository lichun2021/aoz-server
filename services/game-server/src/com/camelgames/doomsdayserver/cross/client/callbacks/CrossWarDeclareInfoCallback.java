package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarDeclareInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class CrossWarDeclareInfoCallback extends CrossCallbackEvent {

    public static Class<RPCCrossWarDeclareInfo.Response> clazz = RPCCrossWarDeclareInfo.Response.class;

    private RPCCrossWarDeclareInfo.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossWarDeclareInfo.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCrossWarDeclareInfo-res:" + response);
        }
        if (this.response.userId != null && this.response.userId > 0) {
            if (this.response.war != null && this.response.war.crossWarScore != null) {
                this.response.war.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(this.response.war.id, this.response.war.crossWarScore);
            }
            WorldMessageManager.instance.send(response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
