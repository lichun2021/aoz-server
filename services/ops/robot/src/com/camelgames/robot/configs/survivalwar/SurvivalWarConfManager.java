package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.RoyalWarInspireConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Maps;

public class SurvivalWarConfManager {
    private static SurvivalWarConfManager instance;
    
    public static SurvivalWarConfManager getInstance() {
        if (instance == null) {
            instance = new SurvivalWarConfManager();
        }
        return instance;
    }
    
    public Map<Integer, Integer> getInspireEffects(int count) {
        Map<Integer, SurvivalWarInspireConf> map = ConfigManager.getInstance().getSurvivalWarInspireConfMap();
        Map<Integer, Integer> ret = Maps.newHashMap();
        if(count == 0)
        	return ret;
        
        for(SurvivalWarInspireConf inspireConf : map.values()) {
        	List<Integer> effectGidList = inspireConf.getEffect();
        	for(Integer gid : effectGidList) {
        		int effectValue = inspireConf.getLvValue() * count;
        		ret.put(gid, effectValue);
        	}
        }
        return ret;
    }
    
    public boolean canInspire(int count) {
        return count < ConfigManager.getInstance().getSurvivalWarInspireCostConfMap().size();
    }
    
    public int getInspireCost(int count) {
        if (canInspire(count)) {
            return ConfigManager.getInstance().getSurvivalWarInspireCostConfMap().get(count + 1).getCost();
        }
        return 0;
    }
    
    public int getInspireHonor(int count) {
        if (canInspire(count)) {
            return ConfigManager.getInstance().getSurvivalWarInspireCostConfMap().get(count + 1).getHonor();
        }
        return 0;
    }
    
    public int getInspireValue(int count,int gid) {
        Map<Integer, Integer> effects = getInspireEffects(count);
        return effects.getOrDefault(gid, 0);
    }
    
    public static SurvivalWarUserRewardConf getUserRewardConfByRank(int rank) {
		List<SurvivalWarUserRewardConf> userRewardConfs = ConfigManager.getInstance().getSurvivalWarUserRewardConfs();
		for(SurvivalWarUserRewardConf conf : userRewardConfs) {
			if(rank >= conf.getMinRank() && rank <= conf.getMaxRank()) {
				return conf;
			}
		}
		return null;
	}
}
