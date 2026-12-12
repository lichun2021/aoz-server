package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class AlliPveNodeBattleFinishEvent extends ScheduleEvent {
    private long battleId;
    int finishCounter;
    long nodeId;

    public AlliPveNodeBattleFinishEvent(BattlefieldNodeBattle battle, long finishTime) {
        super(finishTime - Time.nowLong());
        this.battleId = battle.getId();
        battle.increaseFinishCounter();
        this.finishCounter = battle.getFinishCounter();
        this.nodeId = battle.getNodeId();
        LoggerService.debug("finish battle event, id {} finishCounter {} arrivedTroopIds {} duration {} ", new Object[] { battleId, finishCounter,
                JsonUtils.toString(battle.getCurrentJoinedTroopIds()), battle.getFinishTime() - Time.nowLong() });
    }

    @Override
    public void exec() {
        AlliPveBattleLogic.instance.lockRelateNodes(nodeId);
        BattlefieldNodeBattle battle = AlliPveBattleLogic.instance.getBattleWrite(battleId);
        if (battle != null) {
            if (finishCounter == battle.getFinishCounter()) {
                BattleFieldMapNode battleNode = AlliPveBattleLogic.instance.getWriteNode(nodeId);
                if (battleNode == null) {
                    LoggerService.debug("nodeId:{},battleId:{} node is null", nodeId, battleId);
                } else {
                    LoggerService.debug("trigger finish battle event, id {} finishCounter {} arrivedTroopIds {}  ", new Object[] { battleId, finishCounter,
                            JsonUtils.toString(battle.getCurrentJoinedTroopIds()) });
                    AlliPveBattleService.instance.finishBattle(battle);
                }
                
                // 秘境内存泄漏,utc 零点比较容易复现
                LoggerService.debug("nodeId:{},battleId:{} node is delete", nodeId, battleId);
                AlliPveBattleLogic.instance.submitDeleteBattle(battle);
            } else if (finishCounter > battle.getFinishCounter()) {
                LoggerService.error("trigger finish battle event error! id {}, event finishCounter {}, battle finishCounter {}", battleId, finishCounter,
                        battle.getFinishCounter());
            } else if (finishCounter < battle.getFinishCounter()) {
                LoggerService.debug("ignore finish battle event ! id {}, event finishCounter {}, battle finishCounter {}", battleId, finishCounter,
                        battle.getFinishCounter());
            }
        }
    }

    @Override
    public void onFailed(Throwable e) {
        // 与transaction的成功无关,如果触发failed必须增加一个check
        ScheduleEventManager.instance.submitOnCommit(new AlliPveNodeBattleFailedCheckEvent(35 * Time.Second, battleId, nodeId));
        LoggerService.debug("finishBattleFinish onFailed id:{},finishCounter:{} ,nodeId:{}", battleId, finishCounter, nodeId);
        AlliPveBattleService.instance.failedBattle(nodeId, battleId);

    }

}
