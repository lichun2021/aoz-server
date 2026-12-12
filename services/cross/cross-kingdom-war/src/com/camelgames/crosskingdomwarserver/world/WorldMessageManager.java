package com.camelgames.crosskingdomwarserver.world;

import com.camelgames.crosskingdomwarserver.Bootstrap;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class WorldMessageManager {
    public static WorldMessageManager instance;

    public WorldMessageManager() {
        instance = this;
    }

    public void send(WorldMessage message) {
        RequestContext.addWorldMessage(message);
    }

    public void commitToSend(WorldMessage message) {
        if (!Bootstrap.isStarted())
            return;
        WorldServer wServer = WorldServerManager.instance.getServerWrite(message.getServerId());
        if (wServer == null) {
            LoggerService.error("serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
        } else {
            LoggerService.trace("serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId, message.getData());
            CrossResponseMessage res = message.getData();
            wServer.send(res);
        }
    }

}
