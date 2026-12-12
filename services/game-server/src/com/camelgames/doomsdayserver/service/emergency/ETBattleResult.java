package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;

import java.util.Map;

public class ETBattleResult {
    public BattleData battleData;
    public boolean isAttackerWin;
    public Long attacker;
    public Long defender;
    public BattleReport battleReport;
    public Map<Long, Map<Integer, Integer>> joinedSoldierMap;
    public Map<Long, Map<Integer, Integer>> survivedSoldierMap;
    public Map<Long, Map<Integer, Integer>> woundedSoldierMap;
    public Map<Long, Map<Integer, Integer>> deadSoldierMap;
    public Map<Long, Map<Integer, Integer>> killSoldierMap;

    public ETBattleResult(BattleData battledata, boolean isAttackerWin, Long attacker, Long defender, BattleReport battleReport, Map<Long, Map<Integer, Integer>> joinedSoldierMap,
                          Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoldierMap, Map<Long, Map<Integer, Integer>> deadSoldierMap,
                          Map<Long, Map<Integer, Integer>> killSoldierMap) {
        this.battleData = battledata;
        this.isAttackerWin = isAttackerWin;
        this.attacker = attacker;
        this.defender = defender;
        this.battleReport = battleReport;
        this.joinedSoldierMap = joinedSoldierMap;
        this.survivedSoldierMap = survivedSoldierMap;
        this.woundedSoldierMap = woundedSoldierMap;
        this.deadSoldierMap = deadSoldierMap;
        this.killSoldierMap = killSoldierMap; // 记录的是人口数
    }
}
