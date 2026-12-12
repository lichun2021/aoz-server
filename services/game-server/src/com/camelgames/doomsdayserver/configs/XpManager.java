package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.google.common.collect.Maps;

import java.util.Map;

public class XpManager {

    public static XpManager instance = new XpManager();

    private XpManager() {

    }

    private int MaxUserLevel = Integer.MIN_VALUE;
    private int MaxVipLevel = Integer.MIN_VALUE;
    private int MaxMilitaryLevel = Integer.MIN_VALUE;

    public synchronized void load() {
        MaxUserLevel = GameUtility.max(ConfigManager.getInstance().getUserLevelConfMap().keySet());
        MaxVipLevel = GameUtility.max(ConfigManager.getInstance().getVipConfMap().keySet());
        MaxMilitaryLevel = GameUtility.max(ConfigManager.getInstance().getCrossMilitaryRankConfMap().keySet());
    }

    public int getMaxUserLevel() {
        return MaxUserLevel;
    }

    public int getMaxVipLevel() {
        return MaxVipLevel;
    }

    public int getMaxMilitaryLevel() {
        return MaxMilitaryLevel;
    }

    public Map<Integer, Integer> getMilitartLevelXpMap() {
        Map<Integer, Integer> ret = Maps.newHashMap();
        int total = 0;
        Map<Integer, CrossMilitaryRankConf> map = ConfigManager.getInstance().getCrossMilitaryRankConfMap();
        for (int index = 0; index <= XpManager.instance.getMaxMilitaryLevel(); index++) {
            CrossMilitaryRankConf conf = map.get(index);
            total += conf.getExp();
            ret.put(index, total);
        }
        return ret;
    }

}
