package com.camelgames.royalwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.world.WorldRoyalMapRegionManager;
import com.google.common.collect.Lists;

import java.util.List;

public class RoyalRefreshActNodeEvent extends RoyalScheduleEvent {
    private long warId;

    public RoyalRefreshActNodeEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
        if (war != null && war.inFight()) {
            List<Integer> fields = RoyalWarStatus.RefreshBattleField().getOrDefault(war.getStatus(), Lists.newArrayList());
            for (int field : fields) {
                WorldRoyalMapRegionManager.getInstance(warId, field).refreshRandomNode(war.getStatus());
//                WorldRoyalMapRegionManager.getInstance(warId, field).refreshMapBuilding();
            }
        }
    }
}
