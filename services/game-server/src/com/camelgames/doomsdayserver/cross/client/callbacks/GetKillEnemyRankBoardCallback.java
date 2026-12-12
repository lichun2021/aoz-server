package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetKillEnemyRankBoard;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class GetKillEnemyRankBoardCallback extends CrossCallbackEvent {

    public static Class<RPCGetKillEnemyRankBoard.Response> clazz = RPCGetKillEnemyRankBoard.Response.class;

    private RPCGetKillEnemyRankBoard.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetKillEnemyRankBoard.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCGetKillEnemyRankBoard-res:" + response);
        }
        if (this.response.userId != null && this.response.userId > 0) {
            WorldMessageManager.instance.send(this.response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
