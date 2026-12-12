package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.cross.client.callbacks.CrossCallbackEvent;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public abstract class EWCallbackEvent extends CrossCallbackEvent {
    protected long createTime = System.currentTimeMillis();
    public void commitToSend(long userId, ResponseMessage resp) {
        WorldMessageManager.instance.send(Lists.newArrayList(userId), resp);
        if (SystemConfigService.instance.isLogCrossMessageTime()) {
            long timeNow = Time.nowLong();
            int localDelay = (int) (timeNow - createTime);
            Long requestSendTimestamp = null;
            if (resp instanceof CrossResponseMessage) {
                requestSendTimestamp = ((CrossResponseMessage) resp).requestSendTimestamp;
            }
            int totalDelay = (int) (requestSendTimestamp != null ? timeNow - requestSendTimestamp : -1);
            int size = 0;
            LoggerService.logCrossMessageTime(userId, resp.getAction(), size, timeNow, totalDelay, localDelay, "");
        }

        if (resp.sid != null && resp.sid != 0) {
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(userId, resp.sid);
        }
    }

    public void sendUpdateUserMsg(long userId, ViewEWUpdateUserData userData, int sid) {
        RPCEWUpdateUserData.Response resp = new RPCEWUpdateUserData.Response();
        resp.userData = userData;
        resp.success = true;
        resp.sid = sid;
        WorldMessageManager.instance.send(userId, resp);
    }

}
