package com.camelgames.doomsdayserver.antibot;

import org.apache.commons.lang.StringUtils;

import com.camelgames.tools.FileConfig;

public class ConstantConfig {
    public static boolean is_allow_test_api = false;
    public static boolean debug = false;
    public void init() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();

        String debugStr = config.getProperty("battle_engine_server");
        if (!StringUtils.isEmpty(debugStr)) {
            debug = Boolean.parseBoolean(debugStr);
        }
    }

}
