package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarEnemyAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class CrossWarEnemyAllianceCallback extends CrossCallbackEvent {

    public static Class<RPCCrossWarEnemyAlliance.Response> clazz = RPCCrossWarEnemyAlliance.Response.class;

    private RPCCrossWarEnemyAlliance.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossWarEnemyAlliance.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCrossWarEnemyAlliance-res:" + response);
        }
        if (this.response.userId != null && this.response.userId > 0) {
            for (ViewAlliance view : this.response.allianceList) {
                view.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(view.id, view.crossWarScore);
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
