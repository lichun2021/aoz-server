package com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;

public class GroupPurchasingServerConfig extends CrossServerConfig {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "group_purchasing_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
}
