package com.camelgames.survialwarserver.schedule;

import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroop;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroopManager;

public class SurvivalFinishMarchEvent extends SurvivalScheduleEvent {
    long userId;
    long troopId;
    long nodeId;
    long warId;
    boolean withdraw;

    @Override
    public void exec() {
        SurvivalMapNodeManager.getInstance(warId).lockNode(withdraw ? userId : nodeId);
        SurvivalMarchingTroop troop = SurvivalMarchingTroopManager.getInstance(warId).getTroopWrite(troopId);
        if (troop == null) {// 行军没过半recall 会引起 troop会因为己经返家而被删掉
            return;
        }
        setLogName(troop.getMarchType().toString());

        if (nodeId == troop.getTo()) { // 行军过半recall 会引起 node != troop.getTo()
            SurvivalTroopService.instance.finishMarch(troopId);
        }
    }

    public SurvivalFinishMarchEvent(long userId, long troopId, long nodeId, int duration, long warId, boolean withdraw) {
        super(duration);
        this.userId = userId;
        this.troopId = troopId;
        this.nodeId = nodeId;
        this.warId = warId;
        this.withdraw = withdraw;
    }

    @Override
    public void onFailed(Throwable e) {
        SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
        if (troopInfo != null) {
            SurvivalTroopService.instance.withdraw(troopInfo);
            LoggerService.debug("exec FinishMarchEvent failed , troop id {}, user {}, withdraw troop!", new Object[] { troopInfo.getId(), troopInfo.getUserId() });
        } else {
            LoggerService.debug("failed FinishMarchEvent failed , troopInfo not found, troop id {}, withdraw troop!", new Object[] { troopId });
        }
    }

    @Override
    public String getId() {
        return SurvivalFinishMarchEvent.class.getSimpleName() + troopId;
    }
}
