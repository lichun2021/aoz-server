package com.camelgames.valleywarserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.valleywarserver.Bootstrap;
import com.camelgames.valleywarserver.rpc.RequestContext;
import com.camelgames.valleywarserver.service.LoggerService;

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
        WorldServer wServer = WorldServerManager.instance.getOnlineServer(message.getServerId());
        if (wServer == null) {
            LoggerService.error("serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
        } else {
            LoggerService.trace("serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId, message.getData());
            CrossResponseMessage res = message.getData();
            wServer.send(res);
        }
    }

}
