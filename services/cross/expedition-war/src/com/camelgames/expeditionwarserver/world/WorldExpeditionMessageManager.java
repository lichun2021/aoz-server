package com.camelgames.expeditionwarserver.world;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.LoggerService;

public class WorldExpeditionMessageManager {

    public static WorldExpeditionMessageManager instance;

    public WorldExpeditionMessageManager() {
        instance = this;
    }

    public void sendToServer(int serverId, CrossResponseMessage data) {
        WorldExpeditionMessage message = new WorldExpeditionMessage(serverId, data);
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
            WorldExpeditionUser lu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                return;
            }
            data.userId = userId;
            WorldExpeditionMessage message = new WorldExpeditionMessage(lu.getServerId(), data);
            RequestContext.addWorldMessage(message);
        }
    }

    public boolean tryMergeUpdateUserDataMessage(long userId, ResponseMessage data) {
        if (data instanceof RPCEWUpdateUserData.Response) {
            List<WorldExpeditionMessage> messages = RequestContext.getWorldMessages();
            RPCEWUpdateUserData.Response msg = (RPCEWUpdateUserData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldExpeditionMessage message = messages.get(i);
                if (message.getData().userId != null && message.getData().userId - msg.userId == 0) {
                    message.setData(msg);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryMerge(long userId, ResponseMessage data) {
        if (data instanceof RPCEWSyncMapData.Response) {
            List<WorldExpeditionMessage> messages = RequestContext.getWorldMessages();
            RPCEWSyncMapData.Response mapData = (RPCEWSyncMapData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldExpeditionMessage message = messages.get(i);
                if (message.getData().userId == null) {
                    return false;
                }
                if (message.getData().userId == userId && message.getData() instanceof RPCEWSyncMapData.Response) {
                    RPCEWSyncMapData.Response mapData2 = (RPCEWSyncMapData.Response) message.getData();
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

    public void commitToSend(WorldExpeditionMessage message) {
        if (Bootstrap.isStarted()) {
            boolean sendSucc = false;
            boolean userNotJoinWar = false;
            long userId = 0;
            List<WorldServer> svrs = WorldServerManager.getInstance().getRandomWorldServerList(message.getServerId());
            for (WorldServer svr : svrs) {
                userNotJoinWar = false;
                if (message.getData().userId == null) {
                    LoggerService.trace("commitToSend success, serverId:{}, msg:{}", message.getServerId(), message.getData());
                    sendSucc = svr.send(message.getData());
                } else if (WorldExpeditionUserManager.getInstance().joinWar(message.getData().userId)) {
                    LoggerService.trace("commitToSend success, serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId, message.getData());
                    sendSucc = svr.send(message.getData());
                    userId = message.getData().userId;
                } else {
                    userNotJoinWar = true;
                }
                if (sendSucc) {
                    break;
                }
            }
            if (userNotJoinWar) {
                LoggerService.debug("commitToSend failed, user {} not joinwar! serverId:{} ,message:{}", userId, message.getServerId(), message.getData());
            } else if (!sendSucc) {
                LoggerService.debug("commitToSend failed, serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
            }
        } else {
            LoggerService.debug("commitToSend failed, server: {} not start", message.getServerId());
        }
    }

}
