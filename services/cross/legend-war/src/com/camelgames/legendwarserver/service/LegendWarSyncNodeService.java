package com.camelgames.legendwarserver.service;

import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncCityNode;

public class LegendWarSyncNodeService {

    public static LegendWarSyncNodeService instance = new LegendWarSyncNodeService();

    public void pushSyncCityNodeMsg(long userId, long warId, int x, int y) {
        RPCLWSyncCityNode.Response msg = new RPCLWSyncCityNode.Response();
        msg.userId = userId;
        msg.success = true;
        msg.sid = 0;
        msg.x = x;
        msg.y = y;
        msg.warId = warId;
        WorldLegendMessageManager.instance.sendToUser(userId, msg);
    }

}
