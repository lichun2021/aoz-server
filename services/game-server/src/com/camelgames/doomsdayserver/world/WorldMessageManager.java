package com.camelgames.doomsdayserver.world;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossCommonResponseSync;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCaptcha;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.Time;

public class WorldMessageManager {
    public static WorldMessageManager instance;

    public WorldMessageManager() {
        instance = this;
    }

    public void send(long userId, ResponseMessage data) {
        if (!tryMerge(userId, data)) {
            WorldMessage message = new WorldMessage(userId, data);
            RequestContext.addWorldMessage(message);
        }
    }

    /**
     * 这个消息是把大地图上数据推给某一批玩家,不走tryMerge机制
     */
    public void sendBatchNoMergeSyncMapDataCross(long userId, RPCSyncMapData.Response data) {
        WorldMessage message = new WorldMessage(userId, data);
        RequestContext.addBatchSyncMapDataCrossWorldMessage(message);
    }

    public WorldMessage createMessage(ResponseMessage data, long userId) {
        return new WorldMessage(userId, data);
    }

    private boolean tryMerge(long userId, ResponseMessage data) {
        if (data instanceof RPCSyncMapData.Response) {
            List<WorldMessage> messages = RequestContext.getWorldMessages();
            RPCSyncMapData.Response mapData = (RPCSyncMapData.Response) data;
            for (int i = 0; i < messages.size(); i++) {
                WorldMessage message = messages.get(i);
                if (message.userId == userId && message.getData() instanceof RPCSyncMapData.Response) {
                    RPCSyncMapData.Response mapData2 = (RPCSyncMapData.Response) message.getData();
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

    public void send(Collection<Long> userIds, ResponseMessage data) {
        for (long userId : userIds) {
            send(userId, data);
        }
    }

    public void commitToSend(WorldMessage message) {
        if (WorldUserManager.getInstance().isOnline(message.getUserId())) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(message.getUserId());
            if (user != null && user.isOnline()) {
                if (user.isLocalUser()) {
                    if (!user.isInCaptcha() || message.data instanceof RPCGetCaptcha.Response) {
                        sendToUser(user, message.data);
                    }
                } else {
                    sendToUser(user, message.data);
                }
            }
        }
    }

    protected void sendToUser(WorldUser user, ResponseMessage message) {
        String uniqueId = "";
        boolean sendSuccess = false;
        if (!user.isLocalUser()) {
            RPCCrossForward.Response crossResponse = new RPCCrossForward.Response();
            uniqueId = crossResponse.uuid;
            try {
                crossResponse.responseData = MyMessagePack.getInstance().write(message);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            crossResponse.action = message.getAction();
            crossResponse.success = true;
            crossResponse.userId = user.getId();
            if (message instanceof CrossResponseMessage) {
                CrossResponseMessage temp = (CrossResponseMessage) message;
                if (temp.users != null) {
                    crossResponse.users = temp.users;
                }
            }
            crossResponse.requestSendTimestamp = Time.nowLong();
            sendSuccess = user.send(crossResponse);
        } else {
            sendSuccess = user.send(message);
        }
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("crossmsg CrossForward send message to send:{} uniqueId:{} user:{} data:{} ",
                    new Object[] { sendSuccess, uniqueId, user.id, message.toString() });
        }
    }

    public void commitToSendCrossServerWithRPCSyncMessage(WorldUser user, List<RPCSync.Response> messages) {
        boolean sendSuccess = false;
        RPCCrossCommonResponseSync.Response crossResponse = new RPCCrossCommonResponseSync.Response();
        for (RPCSync.Response sync : messages) {
            byte[] ba = null;
            try {
                ba = MyMessagePack.getInstance().write(sync);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (ba != null) {
                crossResponse.syncDatas.put(sync.crossSyncUserId + UUID.randomUUID().toString().replaceAll("-", ""), ba);
                if (LoggerService.isTraceEnabled()) {
                    LoggerService.trace("crossmsg CrossCommonResponseSync send uniqueId:{}, user:{},msg:{}", crossResponse.uuid, sync.crossSyncUserId,
                            sync.toString());
                }
            }
        }
        crossResponse.success = true;
        crossResponse.sid = 0;
        crossResponse.requestSendTimestamp = Time.nowLong();
        sendSuccess = user.send(crossResponse);
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("crossmsg CrossCommonResponseSync send success:{}, uniqueId:{}", sendSuccess, crossResponse.uuid);
        }
    }

    public void syncView(long userId, CommonResponse commonResponse) {
        if (!WorldUserManager.getInstance().exists(userId)) {
            return;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null || !user.isOnline() || commonResponse.isEmpty() || !user.isLocalUser()) {
            return;
        }
        ResponseMessage message = ViewService.instance.createSyncViewMessage(commonResponse);
        sendToUser(user, message);
    }

    public void sendUpdateData(ViewAlliBattleUpdataData createAlliBattleData, List<Long> users) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        response.success = true;
        response.updateData = createAlliBattleData;
        send(users, response);
    }
}
