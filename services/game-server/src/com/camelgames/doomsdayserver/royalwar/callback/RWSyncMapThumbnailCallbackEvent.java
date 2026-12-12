package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapThumbnail;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashSet;
import java.util.Set;

public class RWSyncMapThumbnailCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncMapThumbnail.Response> clazz = RPCRWSyncMapThumbnail.Response.class;

    private RPCRWSyncMapThumbnail.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncMapThumbnail.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWSyncMapThumbnail-res:" + response);
        if (this.response.success) {
            Set<Long> sendUsers = new HashSet<Long>();
            if (this.response.users != null) {
                sendUsers.addAll(this.response.users);
            }
            if (this.response.userId != null && this.response.userId > 0) {
                sendUsers.add(this.response.userId);
            }
            LoggerService.debug("RPCRWSyncMapThumbnail-res: {}", sendUsers);
            RPCSyncMapThumbnail.Response resp = new RPCSyncMapThumbnail.Response();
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
                    LoggerService.logCrossMessageTime(userId, response.getAction(), size, timeNow, totalDelay, localDelay, "");
                }
            }
        }
        if (this.response.userId != null && this.response.userId > 0 && this.response.sid != null && this.response.sid > 0) {
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(this.response.userId, this.response.sid);
        }
    }
}
