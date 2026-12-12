package com.camelgames.doomsdayserver.raid.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.tools.Time;

public class AlliPveNormalBuffRefreshEvent extends ScheduleEvent {
    private long warId;

    public AlliPveNormalBuffRefreshEvent(long warId, long delay) {
        super(delay);
        this.warId = warId;
    }

    @Override
    public void exec() {
        LoggerService.debug("AlliPveNormalBuffRefreshEvent refresh warId:{}",warId);
        WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getReadRaid(warId);
        if (worldRaid == null) {
            LoggerService.debug("AlliPveBuffRefreshEvent raid is null raidId:{}", warId);
            return;
        }
        try {
            List<Long> nodeIdList = worldRaid.getAllNodeIds();
            AlliPveBattleLogic.instance.lockNodes(nodeIdList.toArray(new Long[0]));
            for (Long nodeId : nodeIdList) {
                BattleFieldMapNode node = AlliPveBattleLogic.instance.getWriteNode(nodeId);
                if (node == null) {
                    //有一个节点为null就代表战场已经结束
                    LoggerService.debug("AlliPveBuffRefreshEvent node is null id:{}", nodeId);
                    break;
                }

                if (node.hasWaitingBuffType(BattleFieldBuffType.Bomb)) {
                    // 炸弹类buff走单独的定时器
                    continue;
                }
                AlliPveBattleLogic.instance.tryToRefreshNodeBuff(node);
            }
        } finally {
            ScheduleEventManager.instance.submit(new AlliPveNormalBuffRefreshEvent(warId, GlobalConf.instance.getAlliRaidBuffRefreshTime() * Time.Second));
        }
    }

    @Override
    public String getId() {
        return getEventId(warId);
    }

    public static String getEventId(long warId2) {
        return AlliPveNormalBuffRefreshEvent.class.getSimpleName() + warId2;
    }
}
