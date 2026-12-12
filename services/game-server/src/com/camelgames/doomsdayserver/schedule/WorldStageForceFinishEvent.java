package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.tools.Time;

public class WorldStageForceFinishEvent extends ScheduleEvent {
    private int stageLevel;
    private int forceFinishTime;

    public WorldStageForceFinishEvent(int stageLevel, int forceFinishTime) {
        super(Math.max(0, forceFinishTime * 1000L - Time.nowLong()));
        this.stageLevel = stageLevel;
        this.forceFinishTime = forceFinishTime;
    }

    @Override
    public void exec() {
        WorldStageService.instance.forceFinishStage(stageLevel, forceFinishTime);
    }

    @Override
    public void onFailed(Throwable e) {
        super.onFailed(e);
    }
}
