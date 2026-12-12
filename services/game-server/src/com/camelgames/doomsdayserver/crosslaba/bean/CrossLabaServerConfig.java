package com.camelgames.doomsdayserver.crosslaba.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "cross_laba_server_config")
public class CrossLabaServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "cross_laba_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
