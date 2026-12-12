package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.TreasureNode;

public class RefreshTreasureNodeEvent extends ScheduleEvent {

    private long nodeId;

    public RefreshTreasureNodeEvent(long nodeId) {
        super(0l);
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        TreasureService.instance.refresh(nodeId);
    }

    @Override
    public void onFailed(Throwable e) {
        TreasureNode node = (TreasureNode) MapNodeManager.getInstance().getMapNodeRead(nodeId);
        for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
            TroopService.instance.withdraw(troopInfo);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + nodeId;
    }
}
