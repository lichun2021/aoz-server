package com.camelgames.nppaserver.world;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.nppaserver.Bootstrap;
import com.camelgames.nppaserver.rpc.RequestContext;
import com.camelgames.nppaserver.service.LoggerService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class WorldNppaMessageManager {

    public static WorldNppaMessageManager instance;

    public WorldNppaMessageManager() {
        instance = this;
    }

    public void sendToServer(int serverId, CrossResponseMessage data) {
        WorldNppaMessage message = new WorldNppaMessage(serverId, data);
        RequestContext.addWorldMessage(message);
    }

    public void commitToSend(WorldNppaMessage message) {
        if (Bootstrap.isStarted()) {
            boolean sendSucc = false;
            List<WorldServer> svrs = WorldServerManager.getInstance().getRandomWorldServerList(message.getServerId());
            for (WorldServer svr : svrs) {
                sendSucc = svr.send(message.getData());
                if (sendSucc) {
                    writeMessageSize("MessageSize-commitToSend", message.getServerId(), message.getData());
                    break;
                }
            }
            if (!sendSucc) {
                LoggerService.error("commitToSend failed, serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
            }
        } else {
            LoggerService.debug("commitToSend failed, server: {} not start", message.getServerId());
        }
    }

    public static void writeMessageSize(String name, Integer serverId, CrossResponseMessage data) {
        if (data instanceof RPCCrossServerHeartBeat.Response) {
            return;
        }
        if (data.getBytes() == null) {
            try {
                data.toEncodedByteArray();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        LoggerService.debug("{}:{}:{}:{}:{}:{}:{}", name, data.getBytes().length, UUID.randomUUID().toString(), serverId, data.userId, JSON.toJSONString(data.users), data.getClass().getName());
    }

}
