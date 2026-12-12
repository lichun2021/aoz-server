package com.camelgames.doomsdayserver.crosskingdomwar.schedule;

import java.util.UUID;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

public class ClearJumpedCityNodeEvent extends ScheduleEvent {

    private long userId;
    private long nodeId;

    public ClearJumpedCityNodeEvent(long userId, long nodeId, long delay) {
        super(delay);
        this.userId = userId;
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        LoggerService.debug("finish cross kingdomwar, clear attack user {} city node {} event start", userId, nodeId);
        MapNode readNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (readNode == null) {
            LoggerService.debug("finish cross kingdomwar, clear attack user {} city node {} node is null", userId, nodeId);
            return;
        }
        if (!readNode.isCity() || readNode.getUserId() != userId) {
            LoggerService.debug("finish cross kingdomwar, clear attack user {} city node {} node user {}", userId, nodeId, readNode.getUserId());
            return;
        }
        if (readNode.isInBattle()) {
            LoggerService.debug("finish cross kingdomwar, clear attack user {} city node {} node in battle", userId, nodeId);
            ScheduleEventManager.instance.submit(new ClearJumpedCityNodeEvent(userId, nodeId, 10 * Time.Second));
            return;
        }
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        if (node.isCity() && node.getUserId() == userId) {
            node.delete();
            LoggerService.debug("finish cross kingdomwar, clear attack user {} city node {} delete success", userId, nodeId);
        }
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
