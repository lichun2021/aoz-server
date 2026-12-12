package com.camelgames.doomsdayserver.configs;

import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.tools.Time;

public class SummonMonsterConfManager {

	public static final SummonMonsterConfManager instance = new SummonMonsterConfManager();
	
	private SummonMonsterConfManager() {
	}
	
	public SummonMonsterLevelConf getMonsterConf() {
		int serverDay = Time.getDaysToNow(ActivityConfManager.instance.getServerLoopOpenTime());
		return getMonsterConf(serverDay);
	}
	
	public SummonMonsterLevelConf getMonsterConf(int serverDay) {
		Map<Integer, SummonMonsterLevelConf> map = ConfigManager.getInstance().getSummonMonsterLevelConfMap();
		int key = getDifficulty(serverDay, map);
        return map.get(key);
    }
	
	public int getDifficulty() {
		int serverDay = Time.getDaysToNow(ActivityConfManager.instance.getServerLoopOpenTime());
		Map<Integer, SummonMonsterLevelConf> map = ConfigManager.getInstance().getSummonMonsterLevelConfMap();
		return getDifficulty(serverDay, map);
	}

	public int getDifficulty(int serverDay, Map<Integer, SummonMonsterLevelConf> map) {
		return GameUtility.getKeyInRange(serverDay, map.keySet().iterator());
	}
	
	
}
