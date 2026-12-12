package com.camelgames.doomsdayserver.schedule;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class DeleteInvalidCityNodeEvent extends ScheduleEvent {
    private static Set<Long> nodeIds = Collections.synchronizedSet(new HashSet<Long>());

    @Override
    public void exec() {
        Long[] ids = nodeIds.toArray(new Long[0]);
        MapNodeManager.getInstance().lockNodes(ids);
        for (Long nodeId : ids) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
            if (mapNode.isCity() && WorldUserManager.getInstance().isLocalUser(mapNode.getUserId())) {
                try {
                    mapNode.delete();
                    LoggerService.debug("delete invalid city node success " + nodeId);
                } catch (Exception e) {
                    LoggerService.error("delete invalid city node failed " + nodeId, e);
                }
            }
        }
        nodeIds.clear();
    }

    public static void addNode(long id) {
        nodeIds.add(id);
    }

    public DeleteInvalidCityNodeEvent() {
        super(0);
    }
}
