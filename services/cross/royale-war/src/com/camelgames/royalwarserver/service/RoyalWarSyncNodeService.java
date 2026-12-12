package com.camelgames.royalwarserver.service;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncCityNode;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;

public class RoyalWarSyncNodeService {

    public static RoyalWarSyncNodeService instance = new RoyalWarSyncNodeService();

    public void pushSyncCityNodeMsg(long userId, long warId,int battleField, int x, int y) {
        RPCRWSyncCityNode.Response msg = new RPCRWSyncCityNode.Response();
        msg.userId = userId;
        msg.success = true;
        msg.sid = 0;
        msg.x = x;
        msg.y = y;
        msg.warId = warId;
        msg.battleField = battleField;
        WorldRoyalMessageManager.instance.sendToUser(userId, msg);
    }

}
