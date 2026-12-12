package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

public class ActivityServer extends ServerBase {
    public ActivityServer(String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String url) {
        super(ServerType.activityServer, name, dataDbUrl, dataDbUser, dataDbPassword, url);
    }

    public static ActivityServer fromMap(Map data) {
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        String dbUrl = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUrl);
        String dbUser = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUser);
        String dataDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.dataDbPassword);
        String url = (String) data.get(WorkingGroupConfigKeyConstants.url);
        ActivityServer ret = new ActivityServer(name, dbUrl, dbUser, dataDbPassword, url);
        return ret;
    }
}
