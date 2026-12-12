package com.camelgames.crosskingdomwarserver.activity;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.storage.mysql.JdbcDBTool;

public abstract class ActivityManager {
    public abstract ActivityType getType();
    public abstract boolean addActivityConf(ActivityBaseConf newConf, JdbcDBTool activityDBTool, JdbcDBTool ssoDBTool);

}
