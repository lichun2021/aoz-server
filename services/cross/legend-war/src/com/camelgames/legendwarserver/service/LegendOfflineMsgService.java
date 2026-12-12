package com.camelgames.legendwarserver.service;

import java.util.UUID;

import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWOfflineMsg;

public class LegendOfflineMsgService {

    public static LegendOfflineMsgService instance = new LegendOfflineMsgService();

    public void pushOffline(long userId, NoticeType noticeType, int value1) {
        RPCLWOfflineMsg.Response msg = new RPCLWOfflineMsg.Response();
        msg.uniqueId = UUID.randomUUID().toString();
        msg.noticeId = noticeType.id();
        msg.value1 = value1;
        msg.userId = userId;
        msg.success = true;
        WorldLegendMessageManager.instance.sendToUser(userId, msg);
    }

}
