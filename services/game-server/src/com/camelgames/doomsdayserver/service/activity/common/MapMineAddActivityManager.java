package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MapMineAddActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;

public class MapMineAddActivityManager extends CommonActivityManager {
    public static MapMineAddActivityManager instance;

    public MapMineAddActivityManager() {
        instance = this;
    }

    public float getAddRate(GlobalType resourceType, int startTime, int endTime) {
        float current = 0;
        try {
            for (CommonActivityConf commConf : activityList) {
                MapMineAddActivityConf conf = (MapMineAddActivityConf) commConf;
                if (!conf.isFinished() && (conf.timeIsInActivity(startTime) || conf.timeIsInActivity(endTime))) {
                    float value = conf.getAddValue(resourceType);
                    if (value > current) {
                        current = value;
                    }
                }
            }
            LoggerService.debug("load mapMineAdd rate :{}", current);
        } catch (Exception e) {
            LoggerService.error("MapMineAddActivityManager。getAddRate error. resourceGid:" + resourceType.getId() + " startTime:" + startTime + " endTime:" + endTime, e);
        }
        return current;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.mapMineAdd;
    }


}
