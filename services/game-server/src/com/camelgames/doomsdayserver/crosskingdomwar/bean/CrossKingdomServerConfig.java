package com.camelgames.doomsdayserver.crosskingdomwar.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "cksc_s_c")
public class CrossKingdomServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_kingdom_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
