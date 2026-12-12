package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.StageInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;

public class WorldStageInitEvent extends ScheduleEvent {

    public WorldStageInitEvent(long delay) {
        super(delay);
    }

    @Override
    public void exec() {
        StageInfo stage = null;
        try {
            WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
            if (worldStage.getStageId() == 0) {
                int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
                if (serverOpenTime > 0) {
                    stage = WorldStageService.instance.createFirstStage(serverOpenTime);
                    worldStage = WorldStageManager.getInstance().getStageWrite();
                    WorldStageManager.getInstance().fillData(worldStage, stage);
                    worldStage.update();
                    WorldStageService.instance.onStageChange(worldStage, true);
                }
            }
        } catch (Exception e) {
            LoggerService.error("stage init error!", e);
        }

        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        if (worldStage.getStageId() == 0) {
            ScheduleEventManager.instance.submit(new WorldStageInitEvent(1000));
        }
        
    }
}
