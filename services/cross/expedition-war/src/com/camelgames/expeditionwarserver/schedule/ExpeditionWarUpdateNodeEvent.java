package com.camelgames.expeditionwarserver.schedule;

import java.util.List;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeBase;
import com.camelgames.expeditionwarserver.service.ExpeditionBaseNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ExpeditionWarUpdateNodeEvent extends ExpeditionScheduleEvent {

    private long warId;

    public ExpeditionWarUpdateNodeEvent(long warId) {
        super(Time.Second * 5);
        this.warId = warId;
    }

    @Override
    public void exec() {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (war == null) {
            LoggerService.debug("expedition_war " + warId + " is null");
            return;
        }
        boolean syncMap = false;
        long now = Time.nowLong();
        List<Long> shieldCloseTime = Lists.newArrayList(GlobalConf.instance.getExpeditionWarBaseProtectTime() * Time.Second, GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second);
        for (long protectTime : shieldCloseTime) {
            if (war.getFight1() + protectTime <= now && now <= war.getFight1() + protectTime + 5 * Time.Second) {
                syncMap = true;
            }
            if (war.getFight2() + protectTime <= now && now <= war.getFight2() + protectTime + 5 * Time.Second) {
                syncMap = true;
            }
            if (war.getFight3() + protectTime <= now && now <= war.getFight3() + protectTime + 5 * Time.Second) {
                syncMap = true;
            }
        }

        if (syncMap) {
            List<ExpeditionWarNodeBase> baseNodes = ExpeditionBaseNodeService.instance.findBaseNodes(warId);
            for (ExpeditionWarNodeBase baseNode : baseNodes) {
                ExpeditionMapNode readNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeWrite(baseNode.getNodeId());
                if (readNode.isInBattle()) {
                    continue;
                }
                ExpeditionMapNode writeNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeWrite(baseNode.getNodeId());
                writeNode.needSync();
                writeNode.update();
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
