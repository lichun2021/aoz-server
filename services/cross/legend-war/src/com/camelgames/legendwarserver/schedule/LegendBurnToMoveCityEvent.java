package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.tools.Time;

public class LegendBurnToMoveCityEvent extends LegendScheduleEvent {

    private long userId;

    @Override
    public void exec() {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        if (city == null) {
            return;
        }
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(LegendCityNodeService.instance.getCityNode(userId));
        if (mapNode == null || !mapNode.isCity() || mapNode.getUserId() != userId) {
            return;
        }
        if (LegendService.instance.hasBattleTroop(this.userId) || mapNode.getWaitingAttackTroops().size() > 0) {
            LegendScheduleEventManager.instance.submit(new LegendBurnToMoveCityEvent(userId, Time.Second));
        } else {
            LegendTroopService.instance.safeRemoveTroops(userId);
            LegendCityNodeService.instance.burnToMove(userId);
        }
    }

    public LegendBurnToMoveCityEvent(long userId) {
        super(0);
        this.userId = userId;
    }

    public LegendBurnToMoveCityEvent(long userId, long delayTime) {
        super(delayTime);
        this.userId = userId;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
