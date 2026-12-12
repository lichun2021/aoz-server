package com.camelgames.legendwarserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.legendwarserver.service.LegendRewardService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendMapRegion;
import com.camelgames.legendwarserver.world.WorldLegendMapRegionManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class LegendWarUpdateNpc9ScoreEvent extends LegendScheduleEvent {

    public static Map<Long, Long> lastUpdateScoreTimeMap = Maps.newConcurrentMap();
    private static int updateScoreInterval = 60000;

    private final long warId;

    public LegendWarUpdateNpc9ScoreEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        LegendWar war = LegendService.instance.findLegendWar(warId);
        if (war != null && war.inBattleServer() && war.inFight()) {
            long lastUpdateScoreTime = lastUpdateScoreTimeMap.containsKey(warId) ? lastUpdateScoreTimeMap.get(warId) : 0l;
            long nowTime = Time.nowLong();
            if (nowTime - lastUpdateScoreTime >= updateScoreInterval) {
                List<WorldLegendMapRegion> regions = WorldLegendMapRegionManager.getInstance(war.getId()).getAllRegions();
                for (WorldLegendMapRegion region : regions) {
                    for (long nodeId : region.getNpc9Nodes()) {
                        LegendMapNode node = LegendMapNodeManager.getInstance(war.getId()).getMapNodeRead(nodeId);
                        if (node.isNpc9() && node.hasDefencing()) {
                            for (long userId : node.getDefendTroops().values()) {
                                LegendRewardService.instance.giveReward(userId, GlobalType.lwScore.id(), 0, GlobalConf.instance.getLegendWarTowerScore());
                            }
                        }
                    }
                }
                lastUpdateScoreTime = nowTime;
                lastUpdateScoreTimeMap.put(warId, lastUpdateScoreTime);
            }
        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
