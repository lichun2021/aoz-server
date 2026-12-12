package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.tools.Time;

public class WorldStageBeginFinishEvent extends ScheduleEvent {
    private int stageLevel;
    private int beginFinishTime;

    public WorldStageBeginFinishEvent(int stageLevel, int beginFinishTime) {
        super(Math.max(0, beginFinishTime * 1000L - Time.nowLong()));
        this.stageLevel = stageLevel;
        this.beginFinishTime = beginFinishTime;
    }

    @Override
    public void exec() {
        synchronized (WorldStageBeginFinishEvent.class) {
            LoggerService.debug("WorldStageBeginFinishEvent stageLevel {} beginFinishTime {}", stageLevel, beginFinishTime);
            WorldStageService.instance.beginFinishStage(stageLevel, beginFinishTime);
        }
    }
}
