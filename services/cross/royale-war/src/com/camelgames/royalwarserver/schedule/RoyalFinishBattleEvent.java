package com.camelgames.royalwarserver.schedule;

import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.royalwarserver.world.RoyalBattle;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalBattleManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class RoyalFinishBattleEvent extends RoyalScheduleEvent {
    long battleId;
    int finishCounter;
    long nodeId;
    int battleField;

    // AtomicBoolean executed = new AtomicBoolean(false);

    public RoyalFinishBattleEvent(RoyalBattle battle) {
        this(battle, (int) (battle.getFinishTime() - Time.nowLong()));
    }

    @Override
    public String getId() {
        return RoyalFinishBattleEvent.class.getSimpleName() + battleId;
    }

    public RoyalFinishBattleEvent(RoyalBattle battle, int duration) {
        super(duration);
        this.nodeId = battle.getNodeId();
        this.battleId = battle.getId();
        battle.increaseFinishCounter();
        finishCounter = battle.getFinishCounter();
        this.battleField = battle.getBattleField();
        LoggerService.debug("finish battle event, id {} finishCounter {} arrivedTroopIds {} duration {},sendDuration {}", new Object[] { battleId, finishCounter, JsonUtils.toString(battle
                .getCurrentJoinedTroopIds()), battle.getFinishTime() - Time.nowLong(), duration });
    }

    @Override
    public void exec() {
        LoggerService.debug("try trigger RoyaleFinishBattleEvent finish battle event, id {} finishCounter {} type {} ", new Object[] { battleId, finishCounter, nodeId });
        RoyalMapNodeManager.getInstance(RoyalMapNode.getWarIdByBattleId(battleId),battleField).lockAllRelatedNodes(nodeId);
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(RoyalMapNode.getWarIdByBattleId(battleId),RoyalMapNode.getBattleFieldByBattleId(battleId)).getBattleRead(battleId,RoyalMapNode.getBattleFieldByBattleId(battleId));
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                LoggerService.debug("trigger finish battle event, id {} finishCounter {} arrivedTroopIds {}  ", new Object[] { battleId, finishCounter, JsonUtils.toString(battle
                        .getCurrentJoinedTroopIds()) });
                if (battle.isRoyalMonster()) {
                    RoyalBattleService.instance.finishRoyalMonsterBattle(battle);
                } else {
                    RoyalBattleService.instance.finishBattle(battle);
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
        RoyalBattleService.instance.failBattle(nodeId, RoyalMapNode.getWarIdByBattleId(battleId), battleField, null);
    }

    public String toString() {
        return "bid " + battleId + " fc " + finishCounter + " st " + startTime;
    }

    public int getFinishCounter() {
        return finishCounter;
    }

}
