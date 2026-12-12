package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;

public class DailyTaskConfManager {

    public static DailyTaskConf getDailyTaskConfByType(DailyTaskType type) {
        DailyTaskConf conf = null;
        for (DailyTaskConf temp : ConfigManager.getInstance().getDailyTaskConfMap().values()) {
            if (temp.getName() == type.id()) {
                conf = temp;
                break;
            }
        }
        return conf;
    }

}
