package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.service.LoggerService;

import java.util.List;

public class WorldRoyalMessageManager {

    public static WorldRoyalMessageManager instance;

    public WorldRoyalMessageManager() {
        instance = this;
    }

    public void sendToServer(int serverId, CrossResponseMessage data) {
        WorldRoyalMessage message = new WorldRoyalMessage(serverId, data);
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
            WorldRoyalUser lu = WorldRoyalUserManager.getInstance().getUserRead(userId);
            if (lu == null || !WorldRoyalUserManager.getInstance().joinWar(userId)) {
                return;
            }
            data.userId = userId;
            WorldRoyalMessage message = new WorldRoyalMessage(lu.getServerId(), data);
            RequestContext.addWorldMessage(message);
        }
    }

    public boolean tryMergeUpdateUserDataMessage(long userId, ResponseMessage data) {
        if (data instanceof RPCRWUpdateUserData.Response) {
            List<WorldRoyalMessage> messages = RequestContext.getWorldMessages();
            RPCRWUpdateUserData.Response msg = (RPCRWUpdateUserData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldRoyalMessage message = messages.get(i);
                if (message.getData().userId != null && message.getData().userId - msg.userId == 0) {
                    message.setData(msg);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryMerge(long userId, ResponseMessage data) {
        if (data instanceof RPCRWSyncMapData.Response) {
            List<WorldRoyalMessage> messages = RequestContext.getWorldMessages();
            RPCRWSyncMapData.Response mapData = (RPCRWSyncMapData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldRoyalMessage message = messages.get(i);
                if (message.getData().userId == null) {
                    return false;
                }
                if (message.getData().userId == userId && message.getData() instanceof RPCRWSyncMapData.Response) {
                    RPCRWSyncMapData.Response mapData2 = (RPCRWSyncMapData.Response) message.getData();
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
//    public void sendToUser(List<Long> userIds, CrossResponseMessage data) {
//        for (long userId : userIds) {
//            sendToUser(userId, data);
//        }
//    }

    public void commitToSend(WorldRoyalMessage message) {
        if (Bootstrap.isStarted()) {
            boolean sendSucc = false;
            List<WorldServer> svrs = WorldServerManager.getInstance().getRandomWorldServerList(message.getServerId());
            for (WorldServer svr : svrs) {
                if (message.getData().userId == null) {
                    LoggerService.trace("commitToSend success, serverId:{}, msg:{}", message.getServerId(), message.getData());
                    sendSucc = svr.send(message.getData());
                } else if (WorldRoyalUserManager.getInstance().joinWar(message.getData().userId)) {
                    LoggerService.trace("commitToSend success, serverId:{}, userId:{}, msg:{}", message.getServerId(), message.getData().userId, message.getData());
                    sendSucc = svr.send(message.getData());
                }
                if (sendSucc) {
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

}
