package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class
RWSyncMapDataCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncMapData.Response> clazz = RPCRWSyncMapData.Response.class;

    private RPCRWSyncMapData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncMapData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWSyncMapData-res:" + response);
        if (this.response.success) {
            Set<Long> sendUsers = new HashSet<Long>();
            if (this.response.users != null) {
                for (long userId : this.response.users) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (wu.isJoinRoyalWar()) {
                        sendUsers.add(userId);
                    }
                }
            }
            if (this.response.userId != null && this.response.userId > 0) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(this.response.userId);
                if (wu.isJoinRoyalWar()) {
                    sendUsers.add(this.response.userId);
                }
            }
            RPCSyncMapData.Response resp = new RPCSyncMapData.Response();
            resp.commonResponse = this.response.commonResponse;
            resp.sid = this.response.sid;
            resp.success = true;
            resp.mapData = this.response.mapData;
            WorldMessageManager.instance.send(Lists.newArrayList(sendUsers), resp);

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
