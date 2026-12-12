package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "SurvivalServerConfig_")
public class SurvivalServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
