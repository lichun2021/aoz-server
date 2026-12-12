package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class RoyalWarConfManager {

    private static RoyalWarConfManager instance;

    public static RoyalWarConfManager getInstance() {
        if (instance == null) {
            instance = new RoyalWarConfManager();
        }
        return instance;
    }

    public List<Integer> inspireInitLv() {
        Map<Integer, RoyalWarInspireConf> inspireConfs = ConfigManager.getInstance().getRoyalWarInspireConfs();
        int size = inspireConfs.size();
        List<Integer> lst = Lists.newArrayList();
        for (int i = 0; i < size; i++) {
            lst.add(0);
        }
        return lst;
    }

    public boolean canInspire(int count) {
        return count < ConfigManager.getInstance().getRoyalWarInspireCostConfList().size();
    }

    public int getInspireCost(int stage, int count) {
        if (stage >= 0 && canInspire(count)) {
            return ConfigManager.getInstance().getRoyalWarInspireCostConfList().get(count).getCost().get(stage);
        }
        return -1;
    }

    public Map<Integer, Integer> getInspireEffect(List<Integer> inspire) {
        Map<Integer, RoyalWarInspireConf> map = ConfigManager.getInstance().getRoyalWarInspireConfs();
        Map<Integer, Integer> ret = Maps.newHashMap();
        if (inspire == null) {
            return ret;
        }
        for (int i = 0; i < inspire.size(); i++) {
            RoyalWarInspireConf conf = map.get(i + 1);
            int level = inspire.get(i);
            if (level > 0) {
                List<Integer> effect = conf.getEffect();
                int lvValue = conf.getLvValue();
                for (int gid : effect) {
                    GameUtility.addAnyValue(ret, gid, level * lvValue);
                }
            }
        }
        return ret;
    }

    public int getInspireValue(List<Integer> inspire, int gid) {
        Map<Integer, Integer> effects = getInspireEffect(inspire);
        return effects.getOrDefault(gid, 0);
    }
}
