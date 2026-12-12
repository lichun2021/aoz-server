package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.tools.Time;

public class ExpeditionBurnToMoveCityEvent extends ExpeditionScheduleEvent {

    private long userId;

    @Override
    public void exec() {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
        if (city == null) {
            return;
        }
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(city.getWarId()).getMapNodeWrite(ExpeditionCityNodeService.instance.getCityNode(userId));
        if (mapNode == null || !mapNode.isCity() || mapNode.getUserId() != userId) {
            return;
        }
        if (ExpeditionService.instance.hasBattleTroop(this.userId) || mapNode.getWaitingAttackTroops().size() > 0) {
            ExpeditionScheduleEventManager.instance.submit(new ExpeditionBurnToMoveCityEvent(userId, Time.Second));
        } else {
            ExpeditionTroopService.instance.safeRemoveTroops(userId);
            ExpeditionCityNodeService.instance.burnToMove(userId);
        }
    }

    public ExpeditionBurnToMoveCityEvent(long userId) {
        super(0);
        this.userId = userId;
    }

    public ExpeditionBurnToMoveCityEvent(long userId, long delayTime) {
        super(delayTime);
        this.userId = userId;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
