package com.camelgames.expeditionwarserver.service;

import java.util.UUID;

import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWOfflineMsg;

public class ExpeditionOfflineMsgService {

    public static ExpeditionOfflineMsgService instance = new ExpeditionOfflineMsgService();

    public void pushOffline(long userId, NoticeType noticeType, int value1) {
        RPCEWOfflineMsg.Response msg = new RPCEWOfflineMsg.Response();
        msg.uniqueId = UUID.randomUUID().toString();
        msg.noticeId = noticeType.id();
        msg.value1 = value1;
        msg.userId = userId;
        msg.success = true;
        WorldExpeditionMessageManager.instance.sendToUser(userId, msg);
    }

}
