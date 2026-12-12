package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.common.CityMineAddActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CityMineAddActivityManager extends CommonActivityManager {
    public static CityMineAddActivityManager instance;

    public CityMineAddActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.cityMineAdd;
    }


    public float getAddRate(GlobalType productionType, int startTime, int endTime) {
        float current = 0;
        try {
            for (CommonActivityConf commConf : activityList) {
                CityMineAddActivityConf conf = (CityMineAddActivityConf) commConf;
                if (!conf.isFinished() && (conf.timeIsInActivity(startTime) || conf.timeIsInActivity(endTime))) {
                    float value = conf.getAddRate(productionType);
                    if (value > current) {
                        current = value;
                    }
                }

            }
        } catch (Exception e) {
            LoggerService.error("CityMineAddActivityManager。getAddRate error. ptype:" + productionType.getId() + " startTime=" + startTime + " endTime=" + endTime, e);
        }
        return current;
    }

}
