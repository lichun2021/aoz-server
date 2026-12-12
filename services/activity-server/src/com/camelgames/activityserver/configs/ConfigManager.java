package com.camelgames.activityserver.configs;

import com.camelgames.tools.FileConfig;

public class ConfigManager {
    public static ConfigManager instance;

    private FileConfig systemConfig;

    public boolean whitelist = false;

    public FileConfig getSystemConfig() {
        return systemConfig;
    }

    public void setSystemConfig(FileConfig systemConfig) {
        this.systemConfig = systemConfig;
    }

    public ConfigManager() {
        instance = this;
    }

    public void init() {
        ActivationCodeConfManager.instance.start();
        UQMobileConfManager.init();
        
    }
}
