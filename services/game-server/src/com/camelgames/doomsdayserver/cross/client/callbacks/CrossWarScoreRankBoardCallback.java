package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarScoreRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class CrossWarScoreRankBoardCallback extends CrossCallbackEvent {

    public static Class<RPCCrossWarScoreRankBoard.Response> clazz = RPCCrossWarScoreRankBoard.Response.class;

    private RPCCrossWarScoreRankBoard.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossWarScoreRankBoard.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCrossWarInfo-res:" + response);
        }
        if (this.response.userId != null && this.response.userId > 0) {
            if (this.response.ranks != null) {
                for (ViewAlliance rank : this.response.ranks) {
                    rank.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(rank.id, rank.crossWarScore);
                }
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
