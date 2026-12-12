package com.camelgames.royalwarserver.schedule;

import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalArmyService;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.tools.Time;

import java.util.Map;

public class RoyalFinishTreatmentEvent extends RoyalScheduleEvent {

    private long userId;

    public RoyalFinishTreatmentEvent(long userId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        if (city == null) {
            return;
        }
        RoyalWarArmy army = null;
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        RoyalMapNodeManager man = RoyalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField());
        if (man == null) {
            army = RoyalArmyService.instance.getArmyWithoutLock(userId);
        } else {
            man.lockUser(user.getId());
            army = RoyalArmyService.instance.getUserArmy(userId);
        }
        if (army == null) {
            LoggerService.debug("user " + userId + " no hospital");
            return;
        }
        Map<Integer, Integer> treatment = army.getTreatmentMap();
        army.addSoldiers(treatment);
        army.addPuppets(treatment);
        army.clearHospital();
        RoyalArmyService.instance.update(army);
    }

    @Override
    public String getId() {
        return RoyalFinishTreatmentEvent.class.getSimpleName() + "_" + userId;
    }
}
