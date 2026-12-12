package com.camelgames.survialwarserver.schedule;

import java.util.Map;

import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalArmyService;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.tools.Time;

public class SurvivalFinishTreatmentEvent extends SurvivalScheduleEvent {

    private long userId;

    public SurvivalFinishTreatmentEvent(long userId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        SurvivalWarArmy army = null;
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        SurvivalMapNodeManager man = SurvivalMapNodeManager.getInstance(user.getJoinWarId());
        if (man == null) {
            army = SurvivalArmyService.instance.getArmyWithoutLock(userId);
        } else {
            man.lockNode(user.getId());
            army = SurvivalArmyService.instance.getUserArmy(userId);
        }
        if (army == null) {
            LoggerService.debug("user " + userId + " no hospital");
            return;
        }
        Map<Integer, Integer> treatment = army.getTreatmentMap();
        army.addSoldiers(treatment);
        army.clearHospital();
        SurvivalArmyService.instance.update(army);
    }

    @Override
    public String getId() {
        return SurvivalFinishTreatmentEvent.class.getSimpleName() + "_" + userId;
    }
}
