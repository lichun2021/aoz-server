package com.camelgames.doomsdayserver.configs;

import java.util.Set;

import com.google.common.collect.Sets;

public class BadgeConfManager {

    public static BadgeConf getBadgeLevelConf(int gid, int level) {
        for (BadgeConf conf : ConfigManager.getInstance().getBadgeConfList()) {
            if (conf.getGid() == gid && conf.getLevel() == level) {
                return conf;
            }
        }
        return null;
    }

    public static boolean isBadgeItem(int gid) {
        for (BadgeConf conf : ConfigManager.getInstance().getBadgeConfList()) {
            if (conf.getGid() == gid)
                return true;
        }
        return false;
    }

    public static Set<Integer> getBadgeGidByPos(int gid) {
        Set<Integer> sets = Sets.newHashSet();
        int pos = getBadgePos(gid);
        for (BadgeConf temp : ConfigManager.getInstance().getBadgeConfList()) {
            if (temp.getPos() == pos) {
                sets.add(temp.getGid());
            }
        }
        return sets;
    }

    public static int getBadgePos(int gid) {
        for (BadgeConf temp : ConfigManager.getInstance().getBadgeConfList()) {
            if (temp.getGid() == gid) {
                return temp.getPos();
            }
        }
        return 0;
    }

}
