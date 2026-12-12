package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.tools.Time;

public class RefRankFirstOneEvent extends ScheduleEvent {

    RankInfoType rankType;

    public RefRankFirstOneEvent(RankInfoType rankType) {
        super(Time.Minute / 2);
        this.rankType = rankType;
    }

    @Override
    public void exec() {
        try {
            RankingManager.instance.refRankLimit(rankType);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + rankType.id();
    }

    public static void submitEvent(RankInfoType rankType) {
        RefRankFirstOneEvent evt = new RefRankFirstOneEvent(rankType);
        if (ScheduleEventManager.instance.hasFuture(evt.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(evt);
    }

}

