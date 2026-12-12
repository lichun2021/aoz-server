package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.Set;

import com.camelgames.doomsdayserver.cross.AlliBattleWatcherManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherUpdateAlliBattleData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.JsonUtils;

public class WatcherUpdateAlliBattleDataCallback extends CrossCallbackEvent {

    public static Class<RPCWatcherUpdateAlliBattleData.Response> clazz = RPCWatcherUpdateAlliBattleData.Response.class;

    private RPCWatcherUpdateAlliBattleData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCWatcherUpdateAlliBattleData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("AlliBattleLive RPCWatcherUpdateAlliBattleData-res:" + this.response);
        if (this.response.updates != null) {
            Set<Long> watchers = AlliBattleWatcherManager.findWatchers(this.response.warId);
            LoggerService.trace("AlliBattleLive watcher update alli battle war:{} watchers:{}", this.response.warId, JsonUtils.toString(watchers));
            for (long userId : watchers) {
                WorldMessageManager.instance.send(userId, this.response);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.warId;
    }

}
