package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SWSyncMapDataCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWSyncMapData.Response> clazz = RPCSWSyncMapData.Response.class;

    private RPCSWSyncMapData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSyncMapData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWSyncMapData-res:" + response);
        if (this.response.success) {
            Set<Long> sendUsers = new HashSet<Long>();
            if (this.response.users != null) {
                for (long userId : this.response.users) {
                    if (SurvivalWarService.instance.isUserJoinWar(userId)) {
                        sendUsers.add(this.response.userId);
                    }
                }
            }
            if (this.response.userId != null && this.response.userId > 0) {
                if (SurvivalWarService.instance.isUserJoinWar(this.response.userId)) {
                    sendUsers.add(this.response.userId);
                }
            }
            WorldMessageManager.instance.send(Lists.newArrayList(sendUsers), response);
            if (response.mapData.nodeId != null) {
                Long userId = this.response.innerReq.userId;
                long nodeId = response.mapData.nodeId;
                if (userId != null) {
                    WorldUser user = WorldUserManager.getInstance().getUserWrite(userId);
                    user.setViewportNodeId(nodeId);
                    user.update();
                    LoggerService.debug("RPCSWSyncMapData changeUserViewPort {} : {}", userId, nodeId);
                }

            }

            for (long userId : sendUsers) {
                if (SystemConfigService.instance.isLogCrossMessageTime()) {
                    long timeNow = Time.nowLong();
                    int localDelay = (int) (timeNow - createTime);
                    Long requestSendTimestamp = response.requestSendTimestamp;
                    int totalDelay = (int) (requestSendTimestamp != null ? timeNow - requestSendTimestamp : -1);
                    int size = 0;
                    //这里处理特殊，需要用母消息的response.getAction, 更直观的统计相关数据
                    LoggerService.logCrossMessageTime(userId, response.getAction(), size, timeNow, totalDelay, localDelay, "");
                }
            }

            //            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCRWSyncMapData.Response");
        }
        if (this.response.userId != null && this.response.userId > 0 && this.response.sid != null && this.response.sid > 0) {
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(this.response.userId, this.response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }
}
