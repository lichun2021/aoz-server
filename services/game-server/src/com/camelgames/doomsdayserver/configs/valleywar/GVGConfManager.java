package com.camelgames.doomsdayserver.configs.valleywar;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class GVGConfManager {
    private static GVGConfManager instance;
    
    public static GVGConfManager getInstance() {
        if (instance == null) {
            instance = new GVGConfManager();
        }
        return instance;
    }
    
    public List<Integer> inspireInitLv() {
        Map<Integer, GvgInspireConf> map = ConfigManager.getInstance().getGvgInspireConfMap();
        int size = map.size();
        List<Integer> lst = Lists.newArrayList();
        for (int i = 0; i < size; i++) {
            GvgInspireConf conf = map.get(i + 1);
            lst.add(conf.getLv());
        }
        return lst;
    }
    
    public Map<Integer, Integer> getEffect(List<Integer> inspire, int type) {
        Map<Integer, GvgInspireConf> map = ConfigManager.getInstance().getGvgInspireConfMap();
        Map<Integer, Integer> ret = Maps.newHashMap();
        if (inspire == null) {
            return ret;
        }
        for (int i = 0; i < inspire.size(); i++) {
            GvgInspireConf conf = map.get(i + 1);
            if (conf.getType() != type) continue; 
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
    
    public boolean canInspire(int count) {
        return count < ConfigManager.getInstance().getGvgInspireCostConfMap().size();
    }
    
    public int getInspireCost(int count) {
        if (canInspire(count)) {
            return ConfigManager.getInstance().getGvgInspireCostConfMap().get(count + 1).getCost();
        }
        return 0;
    }
    
    public int getInspireHonor(int count) {
        if (canInspire(count)) {
            return ConfigManager.getInstance().getGvgInspireCostConfMap().get(count + 1).getHonor();
        }
        return 0;
    }
}
