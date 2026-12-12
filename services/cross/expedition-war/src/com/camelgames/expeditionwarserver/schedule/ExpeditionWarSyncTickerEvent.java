package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.service.ExpeditionBaseNodeService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.tools.Time;

public class ExpeditionWarSyncTickerEvent extends ExpeditionScheduleEvent {

    private long warId;
    private long nodeId;

    public ExpeditionWarSyncTickerEvent(long warId, long nodeId) {
        super(Time.Second * 4);
        this.warId = warId;
        this.nodeId = nodeId;
    }

    @Override
    public void exec() {
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        ExpeditionBaseNodeService.instance.syncWarBuffTicker(node);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.warId + "_" + this.nodeId;
    }

    public static void submitTickerEvent(long warId, long nodeId) {
        ExpeditionWarSyncTickerEvent evt = new ExpeditionWarSyncTickerEvent(warId, nodeId);
        if (ExpeditionScheduleEventManager.instance.hasFuture(evt.getId())) {
            return;
        }
        ExpeditionScheduleEventManager.instance.submit(evt);
    }

}
