package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendBattleManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class LegendFinishBattleEvent extends LegendScheduleEvent {
    long battleId;
    int finishCounter;
    long nodeId;

    // AtomicBoolean executed = new AtomicBoolean(false);

    public LegendFinishBattleEvent(LegendBattle battle) {
        this(battle, (int) (battle.getFinishTime() - Time.nowLong()));
    }

    @Override
    public String getId() {
        return LegendFinishBattleEvent.class.getSimpleName() + battleId;
    }

    public LegendFinishBattleEvent(LegendBattle battle, int duration) {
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
        // if (!executed.compareAndSet(false, true)) {
        // LoggerService.debug("finish battle event has executed failed, id {}
        // finishCounter {} ",
        // new Object[] { battleId, finishCounter });
        // return;
        // }
        LegendMapNodeManager.getInstance(LegendMapNode.getWarIdByBattleId(battleId)).lockAllRelatedNodes(nodeId);
        LegendBattle battle = WorldLegendBattleManager.getInstance(LegendMapNode.getWarIdByBattleId(battleId)).getBattleRead(battleId);
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                LoggerService.debug("trigger finish battle event, id {} finishCounter {} arrivedTroopIds {}  ", new Object[] { battleId, finishCounter, JsonUtils.toString(battle
                        .getCurrentJoinedTroopIds()) });

                if (battle.isLegendMonster()) {
                    LegendBattleService.instance.finishLegendMonsterBattle(battle);
                } else if (battle.isWaterMonster()) {
                    LoggerService.error("trigger finish battle event, id {}, unsupport water monster!", new Object[] { battleId });
                } else {
                    LegendBattleService.instance.finishBattle(battle);
                }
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
        LegendBattleService.instance.failBattle(nodeId, LegendMapNode.getWarIdByBattleId(battleId));
    }

    public String toString() {
        return "bid " + battleId + " fc " + finishCounter + " st " + startTime;
    }
}
