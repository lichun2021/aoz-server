package com.camelgames.doomsdayserver.legendwar.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;

@CacheAnnotation(prefix = "legend_server_config")
public class LegendServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "legend_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
