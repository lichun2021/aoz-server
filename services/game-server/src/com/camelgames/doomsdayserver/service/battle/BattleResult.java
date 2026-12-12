package com.camelgames.doomsdayserver.service.battle;

import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.MapNode;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BattleResult {
    public MapNode mapNode;
    public Battle battle;
    public boolean isAttackerWin;
    public ArrayList<TroopInfo> troops;
    public Set<Long> retreatUserIds;
    public List<Long> userIds;
    public Set<Long> attackers;
    public Set<Long> defenders;
    public long attackAlli;
    public long defendAlli;
    public Map<Long, Integer> powerLoseMap;
    public Map<Long, Integer> powerBeforeBattleMap;
    public BattleReport battleReport;
    public Map<Long, Map<Integer, Integer>> survivedSoldierMap;
    public Map<Long, Map<Integer, Integer>> woundedSoliderMap;
    public Map<Long, Map<Integer, Integer>> deathSoliderMap;
    public Map<Long, Map<Integer, Integer>> killSoliderMap;
    public Map<Long, Map<Integer, Integer>> killSoldierPopMap;
    public Map<Long, Map<Integer, Double>> specialArmyDamage;
    public Set<Long> sosUserIds;
    public Set<Long> petStaminaUserIds;
    public Boolean kwfirst;
    public Boolean kwsecond;
    public Set<Long> massacreUserIds = Sets.newHashSet();
    public Set<Long> heroWoundToDeathUserIds = Sets.newHashSet();
    public Map<Integer, Integer> massacreToDeathMap = Maps.newHashMap();
    public long localCarnivalId = 0;
    public long crossCarnivalId = 0;
    
    public Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap = Maps.newHashMap();
    public Map<Integer, Integer> heroWoundToDeathMap = Maps.newHashMap();
    public Map<Long, Map<Integer, Integer>> heroDeadToWoundMap = Maps.newHashMap();
    public Map<Long, Map<Integer, Integer>> zombieHospitalMap = Maps.newHashMap();
    
    public Map<Long, Map<Integer, Integer>> titanStaminaCostMap = Maps.newHashMap();

    public BattleResult(MapNode mapNode, Battle battle, boolean isAttackerWin, ArrayList<TroopInfo> troops, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            long attackAlli, long defendAlli, Map<Long, Integer> powerLoseMap, Map<Long, Integer> powerBeforeBattleMap, BattleReport battleReport,
            Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> killSoldierPopMap, Set<Long> retreatUserIds,
            Set<Long> sosUserIds, Set<Long> petStaminaUserIds, boolean kwfirst, boolean kwsecond, Set<Long> massacreUserIds,Set<Long> heroWoundToDeathUserIds,
            Map<Integer, Integer> massacreToDeathMap, long localCarnivalId, long crossCarnivalId, Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap,
            Map<Integer, Integer> heroWoundToDeathMap, Map<Long, Map<Integer, Integer>> heroDeadToWoundMap, Map<Long, Map<Integer, Integer>> zombieHospitalMap,
            Map<Long, Map<Integer, Integer>> titanStaminaCostMap, Map<Long, Map<Integer, Double>> specialArmyDamage) {
        this.mapNode = mapNode;
        this.battle = battle;
        this.isAttackerWin = isAttackerWin;
        this.troops = troops;
        this.userIds = userIds;
        this.attackers = attackers;
        this.defenders = defenders;
        this.attackAlli = attackAlli;
        this.defendAlli = defendAlli;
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
        this.massacreUserIds = massacreUserIds;
        this.heroWoundToDeathUserIds = heroWoundToDeathUserIds;
        this.massacreToDeathMap = massacreToDeathMap;
        this.localCarnivalId = localCarnivalId;
        this.crossCarnivalId = crossCarnivalId;
        
        this.heroWoundToSurvivedMap = heroWoundToSurvivedMap;
        this.heroWoundToDeathMap = heroWoundToDeathMap;
        this.heroDeadToWoundMap = heroDeadToWoundMap;
        this.zombieHospitalMap = zombieHospitalMap;
        this.titanStaminaCostMap = titanStaminaCostMap;
        this.specialArmyDamage = specialArmyDamage;
    }

    public BattleResult(boolean isAttackerWin, Set<Long> attackers, Set<Long> defenders, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
                        Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap,
                        Map<Long, Map<Integer, Integer>> killSoldierPopMap) {
        this.isAttackerWin = isAttackerWin;
        this.attackers = attackers;
        this.defenders = defenders;
        this.survivedSoldierMap = survivedSoldierMap;
        this.woundedSoliderMap = woundedSoliderMap;
        this.deathSoliderMap = deathSoliderMap;
        this.killSoliderMap = killSoliderMap;
        this.killSoldierPopMap = killSoldierPopMap;
    }

}
