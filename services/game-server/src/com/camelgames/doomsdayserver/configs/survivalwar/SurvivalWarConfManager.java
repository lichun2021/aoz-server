package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.configs.ConfigManager;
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
    
    public static SurvivalWarUserRewardConf getUserRewardConfByRankAndOpenTime(int rank,int openTime) {
		List<SurvivalWarUserRewardConf> userRewardConfs = ConfigManager.getInstance().getSurvivalWarUserRewardConfs();
		for(SurvivalWarUserRewardConf conf : userRewardConfs) {
			if(rank >= conf.getMinRank() && rank <= conf.getMaxRank() && openTime >= conf.getMinServreOpenTime() && openTime <= conf.getMaxServerOpenTime()) {
				return conf;
			}
		}
		return null;
	}
    
    public static List<SurvivalWarUserRewardConf> getUserRewardConfsByOpenTime(int openTime) {
		List<SurvivalWarUserRewardConf> userRewardConfs = ConfigManager.getInstance().getSurvivalWarUserRewardConfs();
		List<SurvivalWarUserRewardConf> result = new ArrayList<>();
		for(SurvivalWarUserRewardConf conf : userRewardConfs) {
			if(openTime >= conf.getMinServreOpenTime() && openTime <= conf.getMaxServerOpenTime()) {
				result.add(conf);
			}
		}
		return result;
	}
    
    public static SurvivalWarStageRewardConf getStageRewardConfByScoreAndOpenTime(long score,int openTime) {
		List<SurvivalWarStageRewardConf> stageRewardConfs = ConfigManager.getInstance().getSurvivalWarStageRewardConf(score);
		for(SurvivalWarStageRewardConf conf : stageRewardConfs) {
			if( openTime >= conf.getMinServreOpenTime() && openTime <= conf.getMaxServerOpenTime()) {
				return conf;
			}
		}
		return null;
	}
    
    public static Map<Long, SurvivalWarStageRewardConf> getSurvivalStageRewardConfMapByOpenTime(int openTime){
    	Map<Long, SurvivalWarStageRewardConf> resultMap = Maps.newTreeMap();
    	Map<Long, List<SurvivalWarStageRewardConf>> allConfs = ConfigManager.getInstance().getSurvivalWarStageRewardConfMap();
    	for(Entry<Long, List<SurvivalWarStageRewardConf>> entry : allConfs.entrySet()) {
    		List<SurvivalWarStageRewardConf> rewardConfs = entry.getValue();
    		for(SurvivalWarStageRewardConf conf : rewardConfs) {
    			if(openTime >= conf.getMinServreOpenTime() && openTime <= conf.getMaxServerOpenTime()) {
    				resultMap.put(entry.getKey(), conf);
    			}
    		}
    	}
    	return resultMap;
    }
}
