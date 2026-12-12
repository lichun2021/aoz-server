package com.camelgames.valleywarserver.service.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.world.Battle;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ThreeKingdomBattleResult {
    public Battle battle;
    public boolean isAttackerWin;
    public ArrayList<TroopInfo> troops;
    public Set<Long> retreatUserIds;
    public List<Long> userIds;
    public Set<Long> attackers;
    public Set<Long> defenders;
    public Map<Long, Integer> powerLoseMap;
    public Map<Long, Integer> powerBeforeBattleMap;
    public BattleReport battleReport;
    public Map<Long, Map<Integer, Integer>> survivedSoldierMap;
    public Map<Long, Map<Integer, Integer>> woundedSoliderMap;
    public Map<Long, Map<Integer, Integer>> deathSoliderMap;
    
    public Map<Long, Map<Integer, Integer>> killSoliderMap;
    public Map<Long, Map<Integer, Integer>> killSoldierPopMap;

    public ThreeKingdomBattleResult(Battle battle, boolean isAttackerWin, ArrayList<TroopInfo> troops, List<Long> userIds, Set<Long> attackers, Set<Long> defenders, Map<Long, Integer> powerLoseMap,
            Map<Long, Integer> powerBeforeBattleMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap,Map<Long, Map<Integer, Integer>> killSoldierPopMap,
            Set<Long> retreatUserIds) {
        this.battle = battle;
        this.isAttackerWin = isAttackerWin;
        this.troops = troops;
        this.userIds = userIds;
        this.attackers = attackers;
        this.defenders = defenders;
        this.powerLoseMap = powerLoseMap;
        this.powerBeforeBattleMap = powerBeforeBattleMap;
        this.battleReport = battleReport;
        this.survivedSoldierMap = survivedSoldierMap;
        this.woundedSoliderMap = woundedSoliderMap;
        this.deathSoliderMap = deathSoliderMap;
        this.killSoliderMap = killSoliderMap;
        this.killSoldierPopMap = killSoldierPopMap;
        this.retreatUserIds = retreatUserIds;
    }

    public ThreeKingdomBattleResult() {
        this.userIds = Lists.newArrayList();
        this.survivedSoldierMap = Maps.newHashMap();
        this.woundedSoliderMap = Maps.newHashMap();
        this.deathSoliderMap = Maps.newHashMap();
        this.powerLoseMap = Maps.newHashMap();
        this.powerBeforeBattleMap = Maps.newHashMap();
        this.killSoliderMap = Maps.newHashMap();
        this.killSoldierPopMap = Maps.newHashMap();
    }

}
