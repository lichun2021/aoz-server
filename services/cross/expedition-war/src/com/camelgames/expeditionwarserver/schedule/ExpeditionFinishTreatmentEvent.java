package com.camelgames.expeditionwarserver.schedule;

import java.util.Map;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.service.ExpeditionArmyService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.tools.Time;

public class ExpeditionFinishTreatmentEvent extends ExpeditionScheduleEvent {

    private long userId;

    public ExpeditionFinishTreatmentEvent(long userId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        ExpeditionWarArmy army = null;
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        ExpeditionMapNodeManager man = ExpeditionMapNodeManager.getInstance(user.getJoinWarId());
        if (man == null) {
            army = ExpeditionArmyService.instance.getArmyWithoutLock(userId);
        } else {
            army = ExpeditionArmyService.instance.getUserArmy(userId);
        }
        if (army == null) {
            LoggerService.debug("user " + userId + " no hospital");
            return;
        }
        Map<Integer, Integer> treatment = army.getTreatmentMap();
        army.addSoldiers(treatment);
        army.addPuppets(treatment);
        army.clearHospital();
        ExpeditionArmyService.instance.update(army);
    }

    @Override
    public String getId() {
        return ExpeditionFinishTreatmentEvent.class.getSimpleName() + "_" + userId;
    }

}
