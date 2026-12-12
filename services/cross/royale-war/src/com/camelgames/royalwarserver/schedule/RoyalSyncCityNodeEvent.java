package com.camelgames.royalwarserver.schedule;

import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.world.RoyalCityNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;

public class RoyalSyncCityNodeEvent extends RoyalScheduleEvent {
    private long warId;
    private long userId;
    private int battleField;

    public RoyalSyncCityNodeEvent(long warId, int battleField, long userId) {
        super(0);
        this.warId = warId;
        this.userId = userId;
        this.battleField = battleField;
    }

    @Override
    public void exec() {
        RoyalMapNodeManager man = RoyalMapNodeManager.getInstance(warId, battleField);
        if (man == null) {
            return;
        }
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        if (city == null) {
            return;
        }
        if (man.isCityNode(userId, city.getNodeId())) {
            RoyalCityNode cityNode = (RoyalCityNode) man.getMapNodeWrite(city.getNodeId());
            cityNode.needSync();
            cityNode.update();
        }
    }

    @Override
    public String getId() {
        return "RoyalSyncCityNode_war_" + warId + "_field_" + battleField + "_user_" + userId;
    }

    public static void submitEvent(long warId, int battleField, long userId) {
        RoyalSyncCityNodeEvent ent = new RoyalSyncCityNodeEvent(warId, battleField, userId);
        if (RoyalScheduleEventManager.instance.hasFuture(ent.getId())) {
            return;
        }
        RoyalScheduleEventManager.instance.submit(ent);
    }
}
