package com.camelgames.survialwarserver.schedule;

import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;

public class SurvivalMarchingTroopChangeEvent extends SurvivalScheduleEvent {
    private long nodeId;
    private long warId;

    public SurvivalMarchingTroopChangeEvent(long nodeId, long warId) {
        super();
        this.nodeId = nodeId;
        this.warId = warId;
    }

    @Override
    public void exec() {
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
        SurvivalMapNodeManager.getInstance(warId).updateTroopCount(node);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + nodeId;
    }
}
