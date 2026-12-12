package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.configs.ConfigManager;

public class SurvivalWarLadderConfManager {

	public static SurvivalWarUserLadderScoreConf getUserLadderConfByRank(int rank) {
		 List<SurvivalWarUserLadderScoreConf> userLadderScoreConfs = ConfigManager.getInstance().getSurvivalWarUserLadderScoreConfs();
		 for(SurvivalWarUserLadderScoreConf conf : userLadderScoreConfs) {
		 	if(rank >= conf.getMin() && rank <= conf.getMax()) {
		 		return conf;
		 	}
		 }
		 return null;
	}

	public static int getUserLadderMaxLimit() {
		List<SurvivalWarUserLadderScoreConf> userLadderScoreConfs = ConfigManager.getInstance().getSurvivalWarUserLadderScoreConfs();
		int max = 0;
		for (SurvivalWarUserLadderScoreConf conf : userLadderScoreConfs) {
			max = Math.max(conf.getMax(), max);
		}
		return max;
	}
}