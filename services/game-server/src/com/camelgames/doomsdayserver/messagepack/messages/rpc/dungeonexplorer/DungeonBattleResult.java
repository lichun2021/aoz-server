package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import java.util.Map;

import com.camelgames.doomsdayserver.bean.BattleReport;

/**
 * @ClassName DungeonBattleResult
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 地牢打架结果
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/8/14
 * @Version V1.1.0
 */
public class DungeonBattleResult {
    public boolean isAttackerWin;
    public Long attacker;
    public Long defender;
    public BattleReport battleReport;
    public Map<Integer, Integer> survivedSoldierMap;
    public Map<Integer, Integer> woundedSoliderMap;


    public DungeonBattleResult(boolean isAttackerWin, Long attacker,
                               Long defender, BattleReport battleReport, Map<Integer, Integer> survivedSoldierMap,
                               Map<Integer, Integer> woundedSoliderMap) {
        this.isAttackerWin = isAttackerWin;
        this.attacker = attacker;
        this.defender = defender;
        this.battleReport = battleReport;
        this.survivedSoldierMap = survivedSoldierMap;
        this.woundedSoliderMap = woundedSoliderMap;
    }
}
