package com.camelgames.doomsdayserver.schedule;

import java.time.LocalDateTime;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;

public class DungeonExplorerRunAutoGroupFotTestEvent extends ScheduleEvent {
    long activityId;

    public DungeonExplorerRunAutoGroupFotTestEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        LoggerService.debug("Dungeon Explorer run auto :{}", LocalDateTime.now());
        DungeonExplorerActivityManager.instance.testDeleteServerGroup();
        DungeonExplorerActivityManager.instance.testRunGenServerGroup(0);
        LoggerService.debug("Dungeon Explorer run auto finish :{}", LocalDateTime.now());
    }
}
