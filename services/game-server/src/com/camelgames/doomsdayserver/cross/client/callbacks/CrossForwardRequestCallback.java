package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ByteArrayResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

/**
 * 废弃,功能移动到CrossForwardOptimize
 */
public class CrossForwardRequestCallback extends CrossCallbackEvent {

    public static Class<RPCCrossForward.Response> clazz = RPCCrossForward.Response.class;

    private RPCCrossForward.Response response;
    private long createTime;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossForward.Response) message;
        createTime = Time.nowLong();
    }

    @Override
    public void exec() {
        LoggerService.error("deprecated method invoke CrossForwardRequestCallback");
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("crossmsg CrossForwardCallback recv uniqueId:{} msg:{}", response.uuid, response);
        }
        sendToUser();
    }

    public void sendToUser() {
        Set<Long> sendUsers = new HashSet<Long>();
        if (response.users != null) {
            sendUsers.addAll(response.users);
        }
        if (response.userId != null && response.userId > 0) {
            sendUsers.add(response.userId);
        }
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("crossmsg CrossForwardCallback recv uniqueId:{} users:{},respUserId:{},msg:{}", response.uuid, JsonUtils.toString(sendUsers),
                    response.userId, response);
        }
        WorldMessageManager.instance.send(new ArrayList<Long>(sendUsers), new ByteArrayResponseMessage(response.responseData));
        if (SystemConfigService.instance.isLogCrossMessageTime()) {
            long timeNow = Time.nowLong();
            int localDelay = (int) (timeNow - createTime);
            int totalDelay = (int) (this.response.requestSendTimestamp != null ? timeNow - response.requestSendTimestamp : -1);
            int size = response.responseData != null ? response.responseData.length : 0;
            String logData = SystemConfigService.instance.isLogCrossMessageTimeData() ? this.response.toString() : "";
            for (long userId : sendUsers) {
                LoggerService.logCrossMessageTime(userId, this.response.action, size, timeNow, totalDelay, localDelay, logData);
            }
        }

        if (response.sid != null && response.sid != 0) {
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
        }
    }

    @Override
    public String getId() {
        return this.response.uuid;
    }
}
