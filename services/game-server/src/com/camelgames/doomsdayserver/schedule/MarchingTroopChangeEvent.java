package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class MarchingTroopChangeEvent  extends ScheduleEvent {
    private long nodeId;

    public MarchingTroopChangeEvent(long nodeId) {
        super();
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        MapNodeManager.getInstance().updateTroopCount(node);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + nodeId;
    }

}
