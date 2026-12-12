package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.tools.Time;

public class FinishTreatmentEvent extends ScheduleEvent {

    private long userId;

    public FinishTreatmentEvent(long userId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        BattleUserService.instance.finishTreatment(this.userId);
    }

    @Override
    public String getId() {
        return getEventId(userId);
    }

    public static String getEventId(long userId) {
        return FinishTreatmentEvent.class.getSimpleName() + "_" + userId;
    }

}
