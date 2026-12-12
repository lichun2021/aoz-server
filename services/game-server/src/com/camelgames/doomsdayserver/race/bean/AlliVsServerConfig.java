package com.camelgames.doomsdayserver.race.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "race_s_c")
public class AlliVsServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
