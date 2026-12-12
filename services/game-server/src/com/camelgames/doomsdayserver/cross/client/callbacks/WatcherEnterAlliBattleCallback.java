package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.cross.AlliBattleWatcherManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherEnterAlliBattle;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class WatcherEnterAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCWatcherEnterAlliBattle.Response> clazz = RPCWatcherEnterAlliBattle.Response.class;

    private RPCWatcherEnterAlliBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCWatcherEnterAlliBattle.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.success && this.response.userId != null && this.response.userId > 0) {
            long userId = this.response.userId;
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
