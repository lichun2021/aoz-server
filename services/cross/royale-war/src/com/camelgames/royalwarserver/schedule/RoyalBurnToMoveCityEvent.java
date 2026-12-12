package com.camelgames.royalwarserver.schedule;

import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.tools.Time;

public class RoyalBurnToMoveCityEvent extends RoyalScheduleEvent {

    private long userId;

    @Override
    public void exec() {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        if (city == null) {
            return;
        }
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).getMapNodeWrite(RoyalCityNodeService.instance.getCityNode(userId));
        if (mapNode == null || !mapNode.isCity() || mapNode.getUserId() != userId) {
            return;
        }
        
        RoyalWar royaleWar = RoyalService.instance.findRoyalWar(city.getWarId());
        if(royaleWar == null) {
            return;
        }
        
        if (RoyalService.instance.hasBattleTroop(this.userId) || mapNode.getWaitingAttackTroops().size() > 0) {
            RoyalScheduleEventManager.instance.submit(new RoyalBurnToMoveCityEvent(userId));
        } else {
            RoyalTroopService.instance.safeRemoveTroops(userId);
            RoyalCityNodeService.instance.burnToMove(userId, city.getWarId(), royaleWar.getStatus(),city.getBattleField());
        }
    }

    public RoyalBurnToMoveCityEvent(long userId) {
        super(Time.Second);
        this.userId = userId;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
