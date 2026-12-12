package com.camelgames.doomsdayserver.cross.bean;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "c_f_s_c_")
public class CatchFishServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = 4905929933156775262L;

    public static final String EntryTableName = "catch_fish_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
}
