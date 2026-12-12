package com.camelgames.legendwarserver.world;

import java.util.List;

import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;

public class WorldLegendMessageManager {

    public static WorldLegendMessageManager instance;

    public WorldLegendMessageManager() {
        instance = this;
    }

    public void sendToServer(int serverId, CrossResponseMessage data) {
        WorldLegendMessage message = new WorldLegendMessage(serverId, data);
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
            WorldLegendUser lu = WorldLegendUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                return;
            }
            data.userId = userId;
            WorldLegendMessage message = new WorldLegendMessage(lu.getServerId(), data);
            RequestContext.addWorldMessage(message);
        }
    }

    public boolean tryMergeUpdateUserDataMessage(long userId, ResponseMessage data) {
        if (data instanceof RPCLWUpdateUserData.Response) {
            List<WorldLegendMessage> messages = RequestContext.getWorldMessages();
            RPCLWUpdateUserData.Response msg = (RPCLWUpdateUserData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldLegendMessage message = messages.get(i);
                if (message.getData().userId != null && message.getData().userId - msg.userId == 0) {
                    message.setData(msg);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryMerge(long userId, ResponseMessage data) {
        if (data instanceof RPCLWSyncMapData.Response) {
            List<WorldLegendMessage> messages = RequestContext.getWorldMessages();
            RPCLWSyncMapData.Response mapData = (RPCLWSyncMapData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldLegendMessage message = messages.get(i);
                if (message.getData().userId == null) {
                    return false;
                }
                if (message.getData().userId == userId && message.getData() instanceof RPCLWSyncMapData.Response) {
                    RPCLWSyncMapData.Response mapData2 = (RPCLWSyncMapData.Response) message.getData();
                    if (mapData.mapData.syncSingleNodeId != null && mapData.mapData.syncSingleNodeId.equals(mapData2.mapData.syncSingleNodeId)) {
                        return true;
                    }
                    if (ViewMapData.canMerge(mapData.mapData, mapData2.mapData)) {
                        ViewMapData newMapData = ViewMapData.merge(mapData.mapData, mapData2.mapData);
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

    public void commitToSend(WorldLegendMessage message) {
        if (Bootstrap.isStarted()) {
            WorldServer svr = WorldServerManager.getInstance().getServerWrite(message.getServerId());
            if (svr == null) {
                LoggerService.debug("commitToSend failed, serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
            } else {
                if (message.getData().userId == null) {
                    LoggerService.trace("commitToSend success, serverId:{}, msg:{}", message.getServerId(), message.getData());
                    svr.send(message.getData());
                } else if (WorldLegendUserManager.getInstance().joinWar(message.getData().userId)) {
                    LoggerService.trace("commitToSend success, serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId, message.getData());
                    svr.send(message.getData());
                }
            }
        } else {
            LoggerService.debug("commitToSend failed, server: {} not start", message.getServerId());
        }
    }

}
