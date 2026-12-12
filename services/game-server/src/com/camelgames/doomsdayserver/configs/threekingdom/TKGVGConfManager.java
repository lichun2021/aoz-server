package com.camelgames.doomsdayserver.configs.threekingdom;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgInspireConf;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class TKGVGConfManager {

    private static TKGVGConfManager instance;
    
    public static TKGVGConfManager getInstance() {
        if (instance == null) {
            instance = new TKGVGConfManager();
        }
        return instance;
    }
    
    public List<Integer> inspireInitLv() {
        Map<Integer, TKGVGInspireConf> map = ConfigManager.getInstance().getTKGVGInspireConfMap();
        int size = map.size();
        List<Integer> lst = Lists.newArrayList();
        for (int i = 0; i < size; i++) {
            TKGVGInspireConf conf = map.get(i + 1);
            lst.add(conf.getLv());
        }
        return lst;
    }
    
    public List<Integer> breakInitLv() {
        Map<Integer, TKGVGBreakConf> map = ConfigManager.getInstance().getTKGVGBreakConfMap();
        int size = map.size();
        List<Integer> lst = Lists.newArrayList();
        for (int i = 0; i < size; i++) {
            lst.add(0);
        }
        return lst;
    }
    
    public Map<Integer, Integer> getEffect(List<Integer> inspire, List<Integer> destroy, int type) {
        Map<Integer, TKGVGInspireConf> map = ConfigManager.getInstance().getTKGVGInspireConfMap();
        Map<Integer, TKGVGBreakConf> dmap = ConfigManager.getInstance().getTKGVGBreakConfMap();
        Map<Integer, Integer> ret = Maps.newHashMap();
        if (inspire == null && destroy == null) {
            return ret;
        }
        if (inspire != null) {
            for (int i = 0; i < inspire.size(); i++) {
                int level = inspire.get(i);
                if (level > 0) {
                    TKGVGInspireConf conf = map.get(i + 1);
                    if (conf.getType() != type) continue; 
                    List<Integer> effect = conf.getEffect();
                    int lvValue = conf.getLvValue();
                    for (int gid : effect) {
                        GameUtility.addAnyValue(ret, gid, level * lvValue);
                    }
                }
            }
        }
        
        if (destroy != null) {
            for (int i = 0; i < destroy.size(); i++) {
                int level = destroy.get(i);
                if (level > 0) {
                    TKGVGBreakConf conf = dmap.get(i + 1);
                    if (conf.getType() != type) continue;
                    List<Integer> effect = conf.getEffect();
                    int lvValue = conf.getLvValue();
                    for (int gid : effect) {
                        GameUtility.addAnyValue(ret, gid, level * lvValue * -1);
                    }
                }
            }
        }
        
        return ret;
    }
    
    public boolean canInspire(int count) {
        return count < ConfigManager.getInstance().getTKGVGInspireCostConfMap().size();
    }
    
    public int getInspireCost(int count) {
        if (canInspire(count)) {
            return ConfigManager.getInstance().getTKGVGInspireCostConfMap().get(count + 1).getCost();
        }
        return 0;
    }
    
    public int getInspireHonor(int count) {
        if (canInspire(count)) {
            return ConfigManager.getInstance().getTKGVGInspireCostConfMap().get(count + 1).getHonor();
        }
        return 0;
    }
    
}
