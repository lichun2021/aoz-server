package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class DeleteMapNodesEvent extends ScheduleEvent {
    List<Long> nodeIds;

    @Override
    public void exec() {
        MapNodeManager.getInstance().lockNodes(nodeIds.toArray(new Long[0]));
        for (Long nodeId : nodeIds) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
            mapNode.delete();
        }
    }

    public DeleteMapNodesEvent(List<Long> nodeIds) {
        super(0);
        this.nodeIds = nodeIds;
    }
}
