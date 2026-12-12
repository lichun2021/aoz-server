package com.camelgames.doomsdayserver.configs;

import com.camelgames.tools.Time;

public class GlobalConfManager {
    public static GlobalConfManager instance = new GlobalConfManager();

    public int getGrabProtectTime() {
        return 90;
    }

    public int getGrabOppsCount() {
        return 10;
    }

    public int getMaxAddXp() {
        return 10000;
    }
    
    public boolean isLoginTimeActive(int lastLoginTime) {
        return lastLoginTime + 3 * 86400 > (Time.nowLong() / 1000L);
    }

}
