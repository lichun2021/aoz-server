package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class FinishBattleEvent extends ScheduleEvent {
    long battleId;
    int finishCounter;
    long nodeId;

    // AtomicBoolean executed = new AtomicBoolean(false);

    public FinishBattleEvent(Battle battle) {
        this(battle, (int) (battle.getFinishTime() - Time.nowLong()));
    }

    @Override
    public String getId() {
        return FinishBattleEvent.class.getSimpleName() + battleId;
    }

    public FinishBattleEvent(Battle battle, int duration) {
        super(duration);
        this.nodeId = battle.getNodeId();
        this.battleId = battle.getId();
        battle.increaseFinishCounter();
        finishCounter = battle.getFinishCounter();
        LoggerService.debug("finish battle event, id {} finishCounter {} arrivedTroopIds {} duration {},sendDuration {}", new Object[] { battleId, finishCounter,
                JsonUtils.toString(battle.getCurrentJoinedTroopIds()), battle.getFinishTime() - Time.nowLong(), duration });
    }

    @Override
    public void exec() {
        LoggerService.debug("try trigger finish battle event, id {} finishCounter {} ", new Object[] { battleId, finishCounter });
        // if (!executed.compareAndSet(false, true)) {
        // LoggerService.debug("finish battle event has executed failed, id {} finishCounter {}  ",
        // new Object[] { battleId, finishCounter });
        // return;
        // }
        MapNodeManager.getInstance().lockAllRelatedNodes(nodeId);
        Battle battle = WorldBattleManager.getInstance().getBattleRead(battleId);
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                MapNode nodeRead = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                LoggerService.debug(
                        "trigger finish battle event, id {} finishCounter {} arrivedTroopIds {} battleType {} isAllianceNpcAttack {} MapNodeClass {} x {}, y {}",
                        new Object[] { battleId, finishCounter, JsonUtils.toString(battle.getCurrentJoinedTroopIds()), battle.getType(),
                                battle.isAllianceNpcAttack(), nodeRead.getClass().getName(), nodeRead.x(), nodeRead.y() });
                RequestContext.addRewardLogExtData("from", "" + nodeRead.getUserId());

                if (battle.isAllianceNpcAttack()) {
                    BattleService.instance.finishAllianceNpcBattle(battle);
                } else if (battle.isActivityMonster()) {
                    BattleService.instance.finishActivityBattle(battle);
                } else if (battle.isWaterMonster()) {
                    BattleService.instance.finishWaterMonsterBattle(battle);
                } else if (battle.isSummonMonster()) {
                    BattleService.instance.finishSummonMonsterBattle(battle);
                } else if(battle.isPveChapter()) {
                    BattleService.instance.finishPveChapterBattle(battle);
                } else {
                    BattleService.instance.finishBattle(battle);
                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                    if (node.needTroopCount()) {
                        MapNodeManager.getInstance().updateTroopCount(node);
                    }
                }
            } else if (finishCounter < battle.getFinishCounter()) {
                LoggerService.debug("ignore finish battle event, id {} event finishCounter {} battle finishCounter {} ",
                        new Object[] { battleId, finishCounter, battle.getFinishCounter() });
            } else if (finishCounter > battle.getFinishCounter()) {
                //这种情况确认是因为battle有多线程操作脏数据, 正常流程下面  event finishCounter <= battle.getFinishCounter
                LoggerService.error("trigger finish battle event error , id {} event finishCounter {} battle finishCounter {} ",
                        new Object[] { battleId, finishCounter, battle.getFinishCounter() });
            }
        } else {
            LoggerService.debug("finish battle event failed, battle {} found {}", new Object[] { battleId, finishCounter });

        }
    }

    @Override
    public void onFailed(Throwable e) {
        BattleService.instance.failBattle(nodeId);
    }

    public String toString() {
        return "bid " + battleId + " fc " + finishCounter + " st " + startTime;
    }
}
