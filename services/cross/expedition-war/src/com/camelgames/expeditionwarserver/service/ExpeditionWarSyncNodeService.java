package com.camelgames.expeditionwarserver.service;

import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncCityNode;

public class ExpeditionWarSyncNodeService {

    public static ExpeditionWarSyncNodeService instance = new ExpeditionWarSyncNodeService();

    public void pushSyncCityNodeMsg(long userId, long warId, int x, int y) {
        RPCEWSyncCityNode.Response msg = new RPCEWSyncCityNode.Response();
        msg.userId = userId;
        msg.success = true;
        msg.sid = 0;
        msg.x = x;
        msg.y = y;
        msg.warId = warId;
        WorldExpeditionMessageManager.instance.sendToUser(userId, msg);
    }

}
