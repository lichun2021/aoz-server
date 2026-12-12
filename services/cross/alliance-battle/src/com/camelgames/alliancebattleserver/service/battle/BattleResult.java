package com.camelgames.alliancebattleserver.service.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReport;

public class BattleResult {
    public AllianceWarMapNode mapNode;
    public NodeBattle battle;
    public boolean isAttackerWin;
    public ArrayList<TroopInfo> troops;
    public Set<Long> retreatUserIds;
    public List<Long> userIds;
    public Set<Long> attackers;
    public Set<Long> defenders;
    public Map<Long, Integer> powerLoseMap;
    public Map<Long, Integer> powerBeforeBattleMap;
    public AlliBattleReport battleReport;
    public Map<Long, Map<Integer, Integer>> survivedSoldierMap;
    public Map<Long, Map<Integer, Integer>> woundedSoliderMap;
    public Map<Long, Map<Integer, Integer>> deathSoliderMap;
    public Map<Long, Map<Integer, Integer>> killSoliderMap;
    public Map<Long, Map<Integer, Integer>> killSoldierPopMap;
    private long battleResultId;
    private Map<Integer,List<Long>> battleResultServerUsers;

    public BattleResult(AllianceWarMapNode mapNode, NodeBattle battle, boolean isAttackerWin, ArrayList<TroopInfo> troops, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Integer> powerLoseMap, Map<Long, Integer> powerBeforeBattleMap, AlliBattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap,Map<Long, Map<Integer, Integer>> killSoldierPopMap, Set<Long> retreatUserIds) {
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
        this.killSoldierPopMap = killSoldierPopMap;
    }

    public long getBattleResultId() {
        return battleResultId;
    }

    public void setBattleResultId(long battleResultId) {
        this.battleResultId = battleResultId;
    }

    public Map<Integer, List<Long>> getBattleResultServerUsers() {
        return battleResultServerUsers;
    }

    public void setBattleResultServerUsers(Map<Integer, List<Long>> battleResultServerUsers) {
        this.battleResultServerUsers = battleResultServerUsers;
    }
    
    
    
}
