package com.camelgames.doomsdayserver.nppa.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "NppaServerConfig_")
public class NppaServerConfig extends CrossServerConfig {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "nppa_server_config";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
