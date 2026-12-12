package com.camelgames.expeditionwarserver.schedule;

import java.util.List;

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.world.ExpeditionBaseNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegion;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegionManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.tools.Time;

public class ExpeditionBaseNodeFinishProtectEvent extends ExpeditionScheduleEvent {

    private long warId;

    public ExpeditionBaseNodeFinishProtectEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted())
            return;
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (war != null && war.inBattleServer()) {
            long syncBase = 0;
            long syncTower = 0;
            switch (war.getWarStatus()) {
            case Fight1:
                syncBase = war.getFight1() + GlobalConf.instance.getExpeditionWarBaseProtectTime() * Time.Second;
                syncTower = war.getFight1() + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
                break;
            case Fight2:
                syncBase = war.getFight2() + GlobalConf.instance.getExpeditionWarBaseProtectTime() * Time.Second;
                syncTower = war.getFight2() + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
                break;
            case Fight3:
                syncBase = war.getFight3() + GlobalConf.instance.getExpeditionWarBaseProtectTime() * Time.Second;
                syncTower = war.getFight3() + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
                break;
            }

            long now = Time.nowLong();
            if (now <= syncTower && syncTower <= now + Time.Second) {
                List<WorldExpeditionMapRegion> regions = WorldExpeditionMapRegionManager.getInstance(war.getId()).getAllRegions();
                for (WorldExpeditionMapRegion region : regions) {
                    for (long nodeId : region.getBaseNodeIds()) {
                        ExpeditionBaseNode node = (ExpeditionBaseNode) ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeWrite(nodeId);
                        if (node.getGid() == GlobalType.mapExpeditionBuffTower.id() || node.getGid() == GlobalType.mapExpeditionWatchTower.id()) {
                            node.needSync();
                            node.update();
                        }
                    }
                }
            }
            if (now <= syncBase && syncBase <= now + Time.Second) {
                List<WorldExpeditionMapRegion> regions = WorldExpeditionMapRegionManager.getInstance(war.getId()).getAllRegions();
                for (WorldExpeditionMapRegion region : regions) {
                    for (long nodeId : region.getBaseNodeIds()) {
                        ExpeditionBaseNode node = (ExpeditionBaseNode) ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeWrite(nodeId);
                        if (node.getGid() == GlobalType.mapExpeditionBaseTower.id()) {
                            node.needSync();
                            node.update();
                        }
                    }
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
