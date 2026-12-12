package com.camelgames.doomsdayserver.battlefield;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.battlefield.bean.BattleFieldBattleReport;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;

public class BattleFieldBattleResult {
    public BattleFieldMapNode mapNode;
    public BattlefieldNodeBattle battle;
    public boolean isAttackerWin;
    public ArrayList<BattleUnit> troops;
    public Set<Long> retreatUserIds;
    public List<Long> userIds;
    public Set<Long> attackers;
    public Set<Long> defenders;
    public Map<Long, Integer> powerLoseMap;
    public Map<Long, Integer> powerBeforeBattleMap;
    public BattleFieldBattleReport battleReport;
    public Map<Long, Map<Integer, Integer>> survivedSoldierMap;
    public Map<Long, Map<Integer, Integer>> woundedSoliderMap;
    public Map<Long, Map<Integer, Integer>> deathSoliderMap;
    public Map<Long, Map<Integer, Integer>> killSoliderMap;
    public Map<Long, Map<Integer, Integer>> killSoldierPopMap;
    public Map<Integer,List<Long>> serverReportResultIds;
    public Map<Long, Map<Integer, Integer>> npcTroopAllSoldierBefore = new HashMap<Long, Map<Integer,Integer>>();
    public  Map<Long, Map<Integer, Integer>> userKilledSoldierMap = new HashMap<Long, Map<Integer,Integer>>();

    public BattleFieldBattleResult(BattleFieldMapNode mapNode, BattlefieldNodeBattle battle, boolean isAttackerWin, ArrayList<BattleUnit> troops, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Integer> powerLoseMap, Map<Long, Integer> powerBeforeBattleMap, BattleFieldBattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap,Map<Long, Map<Integer, Integer>> killSoliderPopMap, Set<Long> retreatUserIds,Map<Integer,List<Long>> resultIds) {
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
        this.retreatUserIds = retreatUserIds;
        this.serverReportResultIds = resultIds;
        this.killSoldierPopMap = killSoliderPopMap;
    }
}
