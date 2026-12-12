package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;


public class SyncMapNodeViewEvent extends ScheduleEvent {

    private long nodeId;

    public SyncMapNodeViewEvent(long nodeId) {
        super(0);
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (mapNode != null) {
            MapNodeManager.getInstance().sendMapNodeMessage(mapNode);
        }
    }
}
