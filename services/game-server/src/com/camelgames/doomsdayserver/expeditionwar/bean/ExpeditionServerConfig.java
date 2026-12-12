package com.camelgames.doomsdayserver.expeditionwar.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;

@CacheAnnotation(prefix = "expedition_server_config_")
public class ExpeditionServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
