package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "royal_server_config")
public class RoyalServerConfig extends CrossServerConfig {
    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "royal_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
}
