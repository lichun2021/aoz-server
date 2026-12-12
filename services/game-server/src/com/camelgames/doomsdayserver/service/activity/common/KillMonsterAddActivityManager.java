package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.KillMonsterAddActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class KillMonsterAddActivityManager extends CommonActivityManager {
    public static KillMonsterAddActivityManager instance;

    public KillMonsterAddActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.killMonsterAdd;
    }


    public float getAddRate() {
        float current = 0;
        try {
            for (CommonActivityConf commConf : activityList) {
                KillMonsterAddActivityConf conf = (KillMonsterAddActivityConf) commConf;
                if (conf.timeIsInActivity(Time.nowInt())) {
                    float value = conf.getAddValue();
                    if (value > current) {
                        current = value;
                    }
                }

            }
        } catch (Exception e) {
            LoggerService.error("KillMonsterAddActivityManager。getAddRate error.", e);
        }
        return current;
    }
}
