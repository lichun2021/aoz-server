package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendMarchingTroop;
import com.camelgames.legendwarserver.world.LegendMarchingTroopManager;

public class LegendFinishMarchEvent extends LegendScheduleEvent {
    long userId;
    long troopId;
    long nodeId;
    long warId;

    @Override
    public void exec() {
        LegendMapNodeManager.getInstance(warId).lockNode(nodeId);
        LegendMarchingTroop troop = LegendMarchingTroopManager.getInstance(warId).getTroopWrite(troopId);
        if (troop == null) {// 行军没过半recall 会引起 troop会因为己经返家而被删掉
            return;
        }
        setLogName(troop.getMarchType().toString());

        if (nodeId == troop.getTo()) { // 行军过半recall 会引起 node != troop.getTo()
            LegendTroopService.instance.finishMarch(troopId);
        }
    }

    public LegendFinishMarchEvent(long userId, long troopId, long nodeId, int duration, long warId) {
        super(duration);
        this.userId = userId;
        this.troopId = troopId;
        this.nodeId = nodeId;
        this.warId = warId;
    }

    @Override
    public void onFailed(Throwable e) {
        LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
        if (troopInfo != null) {
            LegendTroopService.instance.withdraw(troopInfo);
            LoggerService.debug("exec FinishMarchEvent failed , troop id {}, user {}, withdraw troop!", new Object[] { troopInfo.getId(), troopInfo.getUserId() });
        } else {
            LoggerService.debug("failed FinishMarchEvent failed , troopInfo not found, troop id {}, withdraw troop!", new Object[] { troopId });
        }
    }

    @Override
    public String getId() {
        return LegendFinishMarchEvent.class.getSimpleName() + troopId;
    }
}
