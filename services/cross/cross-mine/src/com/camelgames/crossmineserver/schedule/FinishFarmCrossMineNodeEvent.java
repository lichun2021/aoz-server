package com.camelgames.crossmineserver.schedule;

import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.camelgames.tools.Time;

/**
 * 自动收获矿点
 * 
 * @author ocean
 *
 */
public class FinishFarmCrossMineNodeEvent extends CrossMineScheduleEvent {
    private long nodeId;
    private long userId;

    public FinishFarmCrossMineNodeEvent(long userId, long nodeId, long finishTime) {
        super(finishTime - Time.nowLong() + 1);
        this.nodeId = nodeId;
        this.userId = userId;
    }
    @Override
    public void exec() {
        CrossMineLoggerService.debug("finish farm cross mine node event!nodeid={}, user={}", nodeId, userId);
        CrossMineService.instance.finishFarmCrossMineNode(userId, nodeId, true);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + nodeId;
    }

}
