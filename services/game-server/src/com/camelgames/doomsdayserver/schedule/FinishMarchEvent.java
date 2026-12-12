package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;

public class FinishMarchEvent extends ScheduleEvent {
    long userId;
    long troopId;
    long nodeId;
    boolean isNpc;

    @Override
    public void exec() {
        MapNodeManager.getInstance().lockAllRelatedNodesForFinishMarch(userId, troopId, nodeId, isNpc);
        MarchingTroop troop = MarchingTroopManager.getInstance().getTroopWrite(troopId);
        if (troop == null) {// 行军没过半recall 会引起 troop会因为己经返家而被删掉
            return;
        }
        setLogName(troop.getMarchType().toString());
        if (MapNodeManager.getInstance().getMapNodeRead(nodeId).isNpc4()) {
            setLogName("npc4");
        } else if (MapNodeManager.getInstance().getMapNodeRead(nodeId).isArtifactBoss()) {
            setLogName("artifactboss");
        } else if (MapNodeManager.getInstance().getMapNodeRead(nodeId).isSummonMonster()) {
            setLogName("summon_monster");
        }
        RequestContext.addRewardLogExtData("marchType", "" + troop.getMarchType().toString());
        RequestContext.addRewardLogExtData("troopId", "" + troop.getId());
        RequestContext.addRewardLogExtData("from", "" + MapNodeManager.getInstance().getMapNodeRead(troop.getFrom()).getUserId());
        if (nodeId == troop.getTo()) { // 行军过半recall 会引起 node != troop.getTo()
            TroopService.instance.finishMarch(troopId);
        }
    }

    public FinishMarchEvent(long userId, long troopId, long nodeId, boolean isNpc, int duration) {
        super(duration);
        this.userId = userId;
        this.troopId = troopId;
        this.nodeId = nodeId;
        this.isNpc = isNpc;
    }

    @Override
    public void onFailed(Throwable e) {
    	LoggerService.debug("thread {} userId {} troopId {} MapNode{} FinishMarchEvent exec failed", Thread.currentThread().getName(), userId, troopId, nodeId);
        MapNodeManager.getInstance().lockNode(nodeId);
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
        if (troopInfo != null) {
            TroopService.instance.withdraw(troopInfo);
            LoggerService.debug("exec FinishMarchEvent failed , troop id {}, user {}, withdraw troop!", new Object[] { troopInfo.getId(), troopInfo.getUserId() });
        } else {
            LoggerService.debug("failed FinishMarchEvent failed , troopInfo not found, troop id {}, withdraw troop!", new Object[] { troopId });
        }
    }

    @Override
    public String getId() {
        return FinishMarchEvent.class.getSimpleName() + troopId;
    }
}
