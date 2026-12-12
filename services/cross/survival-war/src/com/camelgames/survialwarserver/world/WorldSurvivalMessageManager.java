package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.service.LoggerService;

import java.util.List;

public class WorldSurvivalMessageManager {

    public static WorldSurvivalMessageManager instance;

    public WorldSurvivalMessageManager() {
        instance = this;
    }

    public void sendToServer(int serverId, CrossResponseMessage data) {
        WorldSurvivalMessage message = new WorldSurvivalMessage(serverId, data);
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
            WorldSurvivalUser lu = WorldSurvivalUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                return;
            }
            data.userId = userId;
            WorldSurvivalMessage message = new WorldSurvivalMessage(lu.getServerId(), data);
            RequestContext.addWorldMessage(message);
        }
    }

    public boolean tryMergeUpdateUserDataMessage(long userId, ResponseMessage data) {
        if (data instanceof RPCSWUpdateUserData.Response) {
            List<WorldSurvivalMessage> messages = RequestContext.getWorldMessages();
            RPCSWUpdateUserData.Response msg = (RPCSWUpdateUserData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldSurvivalMessage message = messages.get(i);
                if (message.getData().userId != null && message.getData().userId - msg.userId == 0) {
                    message.setData(msg);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryMerge(long userId, ResponseMessage data) {
        if (data instanceof RPCSWSyncMapData.Response) {
            List<WorldSurvivalMessage> messages = RequestContext.getWorldMessages();
            RPCSWSyncMapData.Response mapData = (RPCSWSyncMapData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldSurvivalMessage message = messages.get(i);
                if (message.getData().userId == null) {
                    return false;
                }
                if (message.getData().userId == userId && message.getData() instanceof RPCSWSyncMapData.Response) {
                    RPCSWSyncMapData.Response mapData2 = (RPCSWSyncMapData.Response) message.getData();
                    if (mapData.mapData.nodeId != null && mapData.mapData.nodeId.equals(mapData2.mapData.nodeId)) {
                        return true;
                    }
                    if (ViewSWMapData.canMerge(mapData.mapData, mapData2.mapData)) {
                        ViewSWMapData newMapData = ViewSWMapData.merge(mapData.mapData, mapData2.mapData);
                        mapData2.mapData = newMapData;
                        return true;
                    }
                }
            }
        }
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

    public void commitToSend(WorldSurvivalMessage message) {
        if (Bootstrap.isStarted()) {
            WorldServer svr = WorldServerManager.getInstance().getServerWrite(message.getServerId());
            if (svr == null) {
                LoggerService.debug("commitToSend failed, serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
            } else {
                if (message.getData().userId == null) {
                    LoggerService.trace("commitToSend success, serverId:{}, msg:{}", message.getServerId(), message.getData());
                    svr.send(message.getData());
                } else if (WorldSurvivalUserManager.getInstance().joinWar(message.getData().userId)) {
                    LoggerService.trace("commitToSend success, serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId, message.getData());
                    svr.send(message.getData());
                }
            }
        } else {
            LoggerService.debug("commitToSend failed, server: {} not start", message.getServerId());
        }
    }

}
