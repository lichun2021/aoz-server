package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionBattleManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class ExpeditionFinishBattleEvent extends ExpeditionScheduleEvent {
    long battleId;
    int finishCounter;
    long nodeId;

    // AtomicBoolean executed = new AtomicBoolean(false);

    public ExpeditionFinishBattleEvent(ExpeditionBattle battle) {
        this(battle, (int) (battle.getFinishTime() - Time.nowLong()));
    }

    @Override
    public String getId() {
        return ExpeditionFinishBattleEvent.class.getSimpleName() + battleId;
    }

    public ExpeditionFinishBattleEvent(ExpeditionBattle battle, int duration) {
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
        ExpeditionMapNodeManager.getInstance(ExpeditionMapNode.getWarIdByBattleId(battleId)).lockAllRelatedNodes(nodeId);
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(ExpeditionMapNode.getWarIdByBattleId(battleId)).getBattleRead(battleId);
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                LoggerService.debug("trigger finish battle event, id {} finishCounter {} arrivedTroopIds {}  ", new Object[] { battleId, finishCounter, JsonUtils.toString(battle
                        .getCurrentJoinedTroopIds()) });

                 if (battle.isWaterMonster()) {
                } else {
                    ExpeditionBattleService.instance.finishBattle(battle);
                }
            } else {
                LoggerService.debug("ignore finish battle event, id {} finishCounter {}  ", new Object[] { battleId, finishCounter });
            }
        } else {
            LoggerService.debug("finish battle event failed, battle {} found {}", new Object[] { battleId, finishCounter });

        }
    }

    @Override
    public void onFailed(Throwable e) {
        ExpeditionBattleService.instance.failBattle(nodeId, ExpeditionMapNode.getWarIdByBattleId(battleId));
    }

    public String toString() {
        return "bid " + battleId + " fc " + finishCounter + " st " + startTime;
    }
}
