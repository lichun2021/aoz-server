package com.camelgames.doomsdayserver.schedule;

import java.time.LocalDateTime;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;

public class DungeonExplorerSendRankRewardEvent extends ScheduleEvent {
    long activityId;
    int oldPeriod;
    int oldGroup;

    public DungeonExplorerSendRankRewardEvent(long activityId, long delay, int oldPeriod, int oldGroup) {
        super(delay);
        this.activityId = activityId;
        this.oldPeriod = oldPeriod;
        this.oldGroup = oldGroup;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        LoggerService.debug("Dungeon Explorer send reward begin :{}", LocalDateTime.now());
        DungeonExplorerActivityManager.instance.sendActualRankReward(oldPeriod, oldGroup);
        LoggerService.debug("Dungeon Explorer send reward finish :{}", LocalDateTime.now());
    }
}
