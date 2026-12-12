package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.ServerEnums.WorldMissionType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.WorldStageService;

/**
 * 系统启动的时候
 * 
 * @author ocean
 *
 */
public class InitCityLevelWorldMissionEvent extends ScheduleEvent {

    private int gid;
    private WorldMissionType missionType;

    public InitCityLevelWorldMissionEvent(int gid, WorldMissionType missionType) {
        super(0);
        this.gid = gid;
        this.missionType = missionType;
    }

    @Override
    public void exec() {
        int cityCount = CityService.instance.getCityLevelCount(missionType.getLevel() - 1);
        WorldStageService.instance.changeWorldMission(gid, cityCount, false);
    }

    @Override
    public String getId() {
        return "init_city_level_world_mission_" + gid;
    }

}