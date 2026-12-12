package com.camelgames.iconserver.service;

import com.camelgames.iconserver.bean.UserIconInfo;
import com.camelgames.storage.mysql.JdbcDBTool;

public class UserIconInfoService {

    public static UserIconInfoService instance;

    private JdbcDBTool dbTool;

    public UserIconInfoService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public UserIconInfo createIcon(UserIconInfo iconInfo) {
        dbTool.save(iconInfo);
        return iconInfo;
    }

    public void updateIconInfo(UserIconInfo iconInfo) {
        dbTool.update(iconInfo);
    }

    public void deleteIconInfo(UserIconInfo iconInfo) {
        dbTool.delete(iconInfo);
    }

    public UserIconInfo getIconInfo(long id) {
        return dbTool.get(UserIconInfo.class, id);
    }

}
