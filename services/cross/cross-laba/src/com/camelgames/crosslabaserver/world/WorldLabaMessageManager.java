package com.camelgames.crosslabaserver.world;

import java.util.List;

import com.camelgames.crosslabaserver.Bootstrap;
import com.camelgames.crosslabaserver.rpc.RequestContext;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class WorldLabaMessageManager {

    public static WorldLabaMessageManager instance;

    public WorldLabaMessageManager() {
        instance = this;
    }

    public void sendToServer(int serverId, CrossResponseMessage data) {
        WorldLabaMessage message = new WorldLabaMessage(serverId, data);
        RequestContext.addWorldMessage(message);
    }

    /**
     * data不允许传引用
     */
    public void sendToUser(long userId, CrossResponseMessage data) {
        data.userId = userId;
        if (tryMergeUpdateUserDataMessage(userId, data)) {
            return;
        }
        if (!tryMerge(userId, data)) {
            WorldLabaUser lu = WorldLabaUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                return;
            }
            data.userId = userId;
            WorldLabaMessage message = new WorldLabaMessage(lu.getServerId(), data);
            RequestContext.addWorldMessage(message);
        }
    }

    public boolean tryMergeUpdateUserDataMessage(long userId, ResponseMessage data) {
        return false;
    }

    private boolean tryMerge(long userId, ResponseMessage data) {
        return false;

    }

    /**
     * 废弃掉,绝对不能用, 导致2的幂次方的bug,
     * sendToUser里面给userId赋值,然后data对象传的是引用,导致每次都会出现修改data中的数据
     */
    public void sendToUser(List<Long> userIds, CrossResponseMessage data) {
        for (long userId : userIds) {
            sendToUser(userId, data);
        }
    }

    public void commitToSend(WorldLabaMessage message) {
        if (Bootstrap.isStarted()) {
            WorldLabaServer svr = WorldLabaServerManager.getInstance().getServerWrite(message.getServerId());
            if (svr == null) {
                LoggerService.error("commitToSend failed, serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
            } else {
                if (message.getData().userId == null) {
                    LoggerService.trace("commitToSend success, serverId:{}, msg:{}", message.getServerId(), message.getData());
                    svr.send(message.getData());
                } else if (WorldLabaUserManager.getInstance().joinWar(message.getData().userId)) {
                    LoggerService.trace("commitToSend success, serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId, message.getData());
                    svr.send(message.getData());
                }
            }
        } else {
            LoggerService.debug("commitToSend failed, server: {} not start", message.getServerId());
        }
    }

}
