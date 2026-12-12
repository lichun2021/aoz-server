package com.camelgames.doomsdayserver.service.battle;

import java.util.Map;

import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;

public class NpcBattleResult {
    public Map<Integer, Double> bossLeftHpMap;
    public Map<Long, Double> userDamageMap;
    public Map<Long, Long> damageScoreMap;
    public NpcConf conf;
    public double bossLeftHpRate = 0;
    
    public WarriorConf wrriorConf;

    public int getBossLeftHp() {
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(conf.getSoldierGid());
        return (int) (bossLeftHpRate * warriorConf.getHp());

        //        if (bossLeftHpMap == null || bossLeftHpMap.isEmpty()) {
        //            return 0;
        //        } else {
        //            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(conf.getSoldierGid());
        //            return (int) (bossLeftHpMap.values().iterator().next() * warriorConf.getHp());
        //        }
    }
}
