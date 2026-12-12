package com.camelgames.doomsdayserver.raid;

import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;

public class AlliBattleScoreManager {

    public static int calcKillScore(Map<Integer, Integer> killSoliders) {
        int score = 0;
        for (Entry<Integer, Integer> ent : killSoliders.entrySet()) {
            WarriorConf conf = ConfigManager.getInstance().getWarriorConfMap().get(ent.getKey());
            if (conf != null) {
                int unitPop = conf.getPopulation();
                score += (conf.getLevel() + 1) * ent.getValue() * unitPop;
            }
        }
        return score;
    }

}
