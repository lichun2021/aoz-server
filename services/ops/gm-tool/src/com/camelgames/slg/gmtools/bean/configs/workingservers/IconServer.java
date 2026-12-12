package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

public class IconServer  extends ServerBase {
    public IconServer(String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String url) {
        super(ServerType.iconServer, name, dataDbUrl, dataDbUser, dataDbPassword, url);
    }

    public static IconServer fromMap(Map data) {
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        String dbUrl = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUrl);
        String dbUser = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUser);
        String dataDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.dataDbPassword);
        String url = (String) data.get(WorkingGroupConfigKeyConstants.url);
        IconServer ret = new IconServer(name, dbUrl, dbUser, dataDbPassword, url);
        return ret;
    }
}
