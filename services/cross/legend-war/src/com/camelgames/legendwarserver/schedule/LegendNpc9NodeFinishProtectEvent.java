package com.camelgames.legendwarserver.schedule;

import java.util.List;

import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendNpc9Node;
import com.camelgames.legendwarserver.world.WorldLegendMapRegion;
import com.camelgames.legendwarserver.world.WorldLegendMapRegionManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.tools.Time;

public class LegendNpc9NodeFinishProtectEvent extends LegendScheduleEvent {

    private long warId;

    public LegendNpc9NodeFinishProtectEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted())
            return;
        LegendWar war = LegendService.instance.findLegendWar(warId);
        if (war != null && war.inBattleServer()) {
            long sync = 0;
            switch (war.getStatus()) {
            case Fight1:
                sync = war.getFight1() * Time.Second + GlobalConf.instance.getLegendWarTowerProtectTime() * Time.Second;
                break;
            case Fight2:
                sync = war.getFight2() * Time.Second + GlobalConf.instance.getLegendWarTowerProtectTime() * Time.Second;
                break;
            case Fight3:
                sync = war.getFight3() * Time.Second + GlobalConf.instance.getLegendWarTowerProtectTime() * Time.Second;
                break;
            case Fight4:
                sync = war.getFight4() * Time.Second + GlobalConf.instance.getLegendWarTowerProtectTime() * Time.Second;
                break;
            }

            long now = Time.nowLong();
            if (now <= sync && sync <= now + Time.Second) {
                List<WorldLegendMapRegion> regions = WorldLegendMapRegionManager.getInstance(war.getId()).getAllRegions();
                for (WorldLegendMapRegion region : regions) {
                    for (long nodeId : region.getNpc9Nodes()) {
                        LegendNpc9Node node = (LegendNpc9Node) LegendMapNodeManager.getInstance(war.getId()).getMapNodeWrite(nodeId);
                        node.setShield(0);
                        node.needSync();
                        node.update();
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
