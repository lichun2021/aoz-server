package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.cross.AlliBattleWatcherManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherSyncAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class WatcherSyncAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCWatcherSyncAlliBattle.Response> clazz = RPCWatcherSyncAlliBattle.Response.class;

    private RPCWatcherSyncAlliBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCWatcherSyncAlliBattle.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("AlliBattleLive RPCCrossWarShareReprotInfo-res:" + this.response);
        if (this.response.innerReq != null && this.response.innerReq.userId != null && this.response.innerReq.userId > 0) {
            long userId = this.response.innerReq.userId;
            long warId = this.response.innerReq.warId;

            AlliBattleWatcherManager.watch(userId, warId);

            WorldMessageManager.instance.send(userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(userId, this.response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
