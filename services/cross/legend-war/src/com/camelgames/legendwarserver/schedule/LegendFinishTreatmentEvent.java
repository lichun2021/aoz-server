package com.camelgames.legendwarserver.schedule;

import java.util.Map;

import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.service.LegendArmyService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.tools.Time;

public class LegendFinishTreatmentEvent extends LegendScheduleEvent {

    private long userId;

    public LegendFinishTreatmentEvent(long userId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        LegendWarArmy army = null;
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        LegendMapNodeManager man = LegendMapNodeManager.getInstance(user.getJoinWarId());
        if (man == null) {
            army = LegendArmyService.instance.getArmyWithoutLock(userId);
        } else {
            army = LegendArmyService.instance.getUserArmy(userId);
        }
        if (army == null) {
            LoggerService.debug("user " + userId + " no hospital");
            return;
        }
        Map<Integer, Integer> treatment = army.getTreatmentMap();
        army.addSoldiers(treatment);
        army.addPuppets(treatment);
        army.clearHospital();
        LegendArmyService.instance.update(army);
    }

    @Override
    public String getId() {
        return LegendFinishTreatmentEvent.class.getSimpleName() + "_" + userId;
    }

}
