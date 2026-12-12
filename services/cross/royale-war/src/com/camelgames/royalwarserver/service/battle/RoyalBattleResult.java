package com.camelgames.royalwarserver.service.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.world.RoyalBattle;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.google.common.collect.Maps;

public class RoyalBattleResult {

    public RoyalMapNode mapNode;
    public RoyalBattle battle;
    public boolean isAttackerWin;
    public ArrayList<RoyalWarTroop> troops;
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
    public Set<Long> sosUserIds;
    public Set<Long> petStaminaUserIds;
    public Boolean kwfirst;
    public Boolean kwsecond;
    
    public Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap = Maps.newHashMap();

    public RoyalBattleResult(RoyalMapNode mapNode, RoyalBattle battle, boolean isAttackerWin, ArrayList<RoyalWarTroop> troops, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Integer> powerLoseMap, Map<Long, Integer> powerBeforeBattleMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap,Map<Long, Map<Integer, Integer>> killSoldierPopMap,
            Set<Long> retreatUserIds,
            Set<Long> sosUserIds, Set<Long> petStaminaUserIds, boolean kwfirst, boolean kwsecond,
            Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        this.mapNode = mapNode;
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
        this.sosUserIds = sosUserIds;
        this.petStaminaUserIds = petStaminaUserIds;
        this.kwfirst = kwfirst;
        this.kwsecond = kwsecond;
        
        this.heroWoundToSurvivedMap = heroWoundToSurvivedMap;
    }

}
