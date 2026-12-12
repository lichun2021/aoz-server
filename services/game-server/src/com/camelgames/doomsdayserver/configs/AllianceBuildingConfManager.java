package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class AllianceBuildingConfManager {
    private static AllianceBuildingConfManager instance;

    private Set<Integer> effectBuildingSet = new HashSet<Integer>();
    
    private Map<Integer, Integer> honourBuildingMap = new HashMap<>();
    
    private List<AllianceBuildingCarnivalConf> carnivalBuildingConfs = new ArrayList<>();
    

	public static AllianceBuildingConfManager getInstance() {
        if (instance == null) {
            instance = new AllianceBuildingConfManager();
        }
        return instance;
    }

    public AllianceBuildingConf getAllianceBuildingConf(int gid) {
        return ConfigManager.getInstance().getAllianceBuildingConfMap().get(gid);
    }

    public void addEffectBuilding(int gid) {
        effectBuildingSet.add(gid);
    }

    public boolean isEffectBuilding(int gid) {
        return effectBuildingSet.contains(gid);
    }

    public Map<Integer, Integer> getBuildingEffect(int gid, int level) {
        if (effectBuildingSet.contains(gid)) {
            AllianceBuildingConf conf = getAllianceBuildingConf(gid);
            if (conf != null) {
                AllianceBuildingLevelConf levelConf = conf.getLevelConf(level);
                return levelConf != null ? levelConf.getEffectMap() : null;
            }
        }
        if (honourBuildingMap.containsKey(gid)) {
            AllianceBuildingConf conf = getAllianceBuildingConf(gid);
            if (conf != null) {
                AllianceBuildingHonourConf honourConf = conf.getHonourConf();
                return honourConf != null ? GameUtility.convertIntListToMap(honourConf.getEffect()) : null; 
            }
        }
        return null;
    }

    public Map<Integer, Integer> getHonourBuildingMap() {
        return honourBuildingMap;
    }

    public boolean isHonourBuilding(int gid) {
        return honourBuildingMap.containsKey(gid);
    }
    
    public int getHonourBuildingSerie(int gid) {
        if (honourBuildingMap.containsKey(gid)) {
            return honourBuildingMap.get(gid);
        }
        throw RPCExceptions.error(RPCErrorType.ErrorDataError);
    }
    
    public List<AllianceBuildingCarnivalConf> getCarnivalBuildingConfs() {
		return carnivalBuildingConfs;
	}
    
    public AllianceBuildingCarnivalConf getCarnivalBuildingConfByLv(int level) {
    	for(AllianceBuildingCarnivalConf conf : carnivalBuildingConfs) {
    		if(conf.getLevel() == level)
    			return conf;
    	}
    	return null;
    }
}
