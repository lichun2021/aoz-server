package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroopManager;

public class ExpeditionFinishMarchEvent extends ExpeditionScheduleEvent {
    long userId;
    long troopId;
    long nodeId;
    long warId;

    @Override
    public void exec() {
        ExpeditionMapNodeManager.getInstance(warId).lockNode(nodeId);
        ExpeditionMarchingTroop troop = ExpeditionMarchingTroopManager.getInstance(warId).getTroopWrite(troopId);
        if (troop == null) {// 行军没过半recall 会引起 troop会因为己经返家而被删掉
            return;
        }
        setLogName(troop.getMarchType().toString());

        if (nodeId == troop.getTo()) { // 行军过半recall 会引起 node != troop.getTo()
            ExpeditionTroopService.instance.finishMarch(troopId);
        }
    }

    public ExpeditionFinishMarchEvent(long userId, long troopId, long nodeId, int duration, long warId) {
        super(duration);
        this.userId = userId;
        this.troopId = troopId;
        this.nodeId = nodeId;
        this.warId = warId;
    }

    @Override
    public void onFailed(Throwable e) {
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
        if (troopInfo != null) {
            ExpeditionTroopService.instance.withdraw(troopInfo);
            LoggerService.debug("exec FinishMarchEvent failed , troop id {}, user {}, withdraw troop!", new Object[] { troopInfo.getId(), troopInfo.getUserId() });
        } else {
            LoggerService.debug("failed FinishMarchEvent failed , troopInfo not found, troop id {}, withdraw troop!", new Object[] { troopId });
        }
    }

    @Override
    public String getId() {
        return ExpeditionFinishMarchEvent.class.getSimpleName() + troopId;
    }
}
