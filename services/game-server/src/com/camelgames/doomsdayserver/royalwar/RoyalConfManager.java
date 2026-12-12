package com.camelgames.doomsdayserver.royalwar;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConstantConf;

public class RoyalConfManager {
    public static RoyalConfManager instance = new RoyalConfManager();

    
    public long getMaxMarchTime() {
        RoyalWarConstantConf conf = ConfigManager.getInstance().getRoyalWarConstantConf();
        return conf.getMaxMarchTime();
    }
}
