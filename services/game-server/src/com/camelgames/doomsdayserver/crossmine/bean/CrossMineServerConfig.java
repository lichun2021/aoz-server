package com.camelgames.doomsdayserver.crossmine.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "cross_mine_server_config")
public class CrossMineServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "cross_mine_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
