package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class AlliPveSpecialBuffRefreshEvent extends ScheduleEvent {
    private long warId;
    private long nodeId;

    public AlliPveSpecialBuffRefreshEvent(long warId, long nodeId) {
        super(Time.Second * GlobalConf.instance.getAlliRaidBuffRefreshTime());
        this.warId = warId;
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        BattleFieldMapNode node = null;
        boolean failed = false;
        try {
            LoggerService.debug("AlliPveSpcBuffRefreshEvent refresh warId:{},nodeId:", warId, nodeId);
            node = AlliPveBattleLogic.instance.getWriteNode(nodeId);
            if (node == null) {
                LoggerService.debug("AlliPveBuffRefreshEvent node is null id:{},warId:{}", nodeId, warId);
                return;
            }
            AlliPveBattleLogic.instance.tryToRefreshNodeBuff(node);
        } catch (Exception e) {
            e.printStackTrace();
            failed = true;
        } finally {
            if (failed) {
                if (node != null && node.hasRefreshCount()) {
                    ScheduleEventManager.instance.submit(new AlliPveSpecialBuffRefreshEvent(warId, nodeId));
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + nodeId;
    }

}
