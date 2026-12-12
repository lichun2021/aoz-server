package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;

public class ThreeKingdomServerConfig extends CrossServerConfig {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
}
