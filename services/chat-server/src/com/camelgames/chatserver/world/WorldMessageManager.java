package com.camelgames.chatserver.world;

import com.camelgames.chatserver.Bootstrap;
import com.camelgames.chatserver.rpc.RequestContext;
import com.camelgames.chatserver.service.LoggerService;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;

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
            AlliBattleResponseMessage res = message.getData();
            wServer.send(res);
        }
    }

}
