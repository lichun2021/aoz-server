package com.camelgames.doomsdayserver.battlechat.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "battlechat_server_config_")
public class BattleChatServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "battlechat_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
