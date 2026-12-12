package com.camelgames.survialwarserver.schedule;

import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalBattleManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class SurvivalFinishBattleEvent extends SurvivalScheduleEvent {
    long battleId;
    int finishCounter;
    long nodeId;

    public SurvivalFinishBattleEvent(SurvivalBattle battle) {
        this(battle, (int) (battle.getFinishTime() - Time.nowLong()));
    }

    @Override
    public String getId() {
        return SurvivalFinishBattleEvent.class.getSimpleName() + battleId;
    }

    public SurvivalFinishBattleEvent(SurvivalBattle battle, int duration) {
        super(duration);
        this.nodeId = battle.getNodeId();
        this.battleId = battle.getId();
        battle.increaseFinishCounter();
        finishCounter = battle.getFinishCounter();
        LoggerService.debug("finish battle event, id {} finishCounter {} arrivedTroopIds {} duration {},sendDuration {}", new Object[] { battleId, finishCounter, JsonUtils.toString(battle
                .getCurrentJoinedTroopIds()), battle.getFinishTime() - Time.nowLong(), duration });
    }

    @Override
    public void exec() {
        LoggerService.debug("try trigger finish battle event, id {} finishCounter {}  ", new Object[] { battleId, finishCounter });
        SurvivalMapNodeManager.getInstance(SurvivalMapNode.getWarIdByBattleId(battleId)).lockAllRelatedNodes(nodeId);
        long warId = SurvivalMapNode.getWarIdByBattleId(battleId);
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(warId).getBattleRead(battleId);
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                LoggerService.debug("trigger finish battle event, id {} finishCounter {} arrivedTroopIds {}  ", new Object[] { battleId, finishCounter, JsonUtils.toString(battle
                        .getCurrentJoinedTroopIds()) });

//                if (battle.isSurvivalMonster()) {
//                    SurvivalBattleService.instance.finishSurvivalMonsterBattle(battle);
//                } else if (battle.isWaterMonster()) {
//                    LoggerService.error("trigger finish battle event, id {}, unsupport water monster!", new Object[] { battleId });
//                } else {
//                    SurvivalBattleService.instance.finishBattle(battle);
//                }
                SurvivalBattleService.instance.finishBattle(battle);
                SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
                SurvivalMapNodeManager.getInstance(warId).updateTroopCount(node);
            } else if (finishCounter < battle.getFinishCounter()) {
                LoggerService.debug("ignore finish battle event, id {} event finishCounter {} battle finishCounter ",
                        new Object[] { battleId, finishCounter, battle.getFinishCounter() });
            } else if (finishCounter > battle.getFinishCounter()) {
                LoggerService.error("trigger finish battle event error, id {} event finishCounter {} battle finishCounter ",
                        new Object[] { battleId, finishCounter, battle.getFinishCounter() });
            }
        } else {
            LoggerService.debug("finish battle event failed, battle {} found {}", new Object[] { battleId, finishCounter });

        }
    }

    @Override
    public void onFailed(Throwable e) {
        SurvivalBattleService.instance.failBattle(nodeId, SurvivalMapNode.getWarIdByBattleId(battleId));
    }

    public String toString() {
    	 return "bid " + battleId + " fc " + finishCounter + " st " + startTime;
    }
    
    public int getFinishCounter() {
        return finishCounter;
    }
}
