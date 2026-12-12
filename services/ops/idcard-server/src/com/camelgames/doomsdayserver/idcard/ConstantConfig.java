package com.camelgames.doomsdayserver.idcard;

import com.camelgames.tools.FileConfig;

public class ConstantConfig {

    public static int cache_timeout = 3600 * 24; // in seconds
    public static boolean is_allow_test_api = false;
    

    public void init() {
        ConstantConfig.loadSystemConf();
    }

    public static void loadSystemConf() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();
        String allTestStr = config.getProperty("is_allow_test_api");
        if (allTestStr != null) {
            is_allow_test_api = Boolean.parseBoolean(allTestStr);
        }
    }
}