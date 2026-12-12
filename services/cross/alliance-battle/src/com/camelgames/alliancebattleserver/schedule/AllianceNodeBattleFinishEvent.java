package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.nodeoperator.NodeOperator;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldNodeBattleManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class AllianceNodeBattleFinishEvent extends ScheduleEvent {

    private long battleId;
    int finishCounter;
    long nodeId;

    public AllianceNodeBattleFinishEvent(NodeBattle battle, long finishTime) {
        super(finishTime - Time.nowLong());
        this.battleId = battle.getId();
        battle.increaseFinishCounter();
        this.finishCounter = battle.getFinishCounter();
        this.nodeId = battle.getNodeId();
        LoggerService.debug("finish battle event, id {} finishCounter {} arrivedTroopIds {} duration {} nodeId {}", new Object[] { battleId, finishCounter,
                JsonUtils.toString(battle.getCurrentJoinedTroopIds()), battle.getFinishTime() - Time.nowLong(), nodeId });
    }

    public static AllianceNodeBattleFinishEvent createQuicklyBattle(NodeBattle battle) {
        LoggerService.debug("finish battle event, createQuicklyBattle battleId {} ,threadName:{}", new Object[] { battle.getId(), Thread.currentThread().getName() });
        return new AllianceNodeBattleFinishEvent(battle, Time.nowLong());
    }

    @Override
    public void exec() {
        boolean lockRes = NodeOperator.lockRelateNodes(nodeId);
        if (lockRes == false) {
            LoggerService.debug("lockRelateNodes-error nodeId:{} ,battleId:{}", nodeId, battleId);
            NodeBattle currentBattle = WorldNodeBattleManager.instance.getBattleWrite(battleId);
            WorldNodeBattleManager.instance.submitDeleteBattle(currentBattle);
            return;
        }
        // 正常情况下需要先锁定node 再获取Battle
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(battleId);
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                LoggerService.debug("trigger finish battle event, id {} finishCounter {} arrivedTroopIds {}  ", new Object[] { battleId, finishCounter,
                        JsonUtils.toString(battle.getCurrentJoinedTroopIds()) });
                AllianceWarBattleService.instance.finishBattle(battle);
                WorldNodeBattleManager.instance.submitDeleteBattle(battle);
            } else if (finishCounter < battle.getFinishCounter()) {
                LoggerService.debug("ignore finish battle event, id {} event finishCounter {} battle finishCounter {} ",
                        new Object[] { battleId, finishCounter, battle.getFinishCounter() });
            } else if (finishCounter > battle.getFinishCounter()) {
                //这种情况确认是因为battle有多线程操作脏数据, 正常流程下面  event finishCounter <= battle.getFinishCounter
                LoggerService.error("trigger finish battle event error , id {} event finishCounter {} battle finishCounter {} ",
                        new Object[] { battleId, finishCounter, battle.getFinishCounter() });
            }
        }
    }

    @Override
    public void onFailed(Throwable e) {
        // 与transaction的成功无关,如果触发failed必须增加一个check
        LoggerService.debug("finishBattleFinish onFailed id:{},finishCounter:{},nodeId:{}", battleId, finishCounter, nodeId);
        ScheduleEventManager.instance.submitOnCommit(new AlliNodeBattleFailedCheckEvent(35 * Time.Second, battleId, nodeId, finishCounter));

        AllianceWarMapNodeManager.instance.lockNodes(nodeId);
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(battleId);
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                LoggerService.debug("finishBattleFinish onFailed-dofailedOperation id:{},finishCounter:{},nodeId:{}", battleId, finishCounter, nodeId);
                AllianceWarBattleService.instance.failedBattle(nodeId, battleId);
            } else {
                LoggerService.debug("finishBattleFinish onFailed id:{},finishCounter:{},battleCurrentFinishCounter:{},nodeId:{}", battleId, finishCounter, battle.getFinishCounter(), nodeId);
            }
        }
    }
}
