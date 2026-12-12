package com.camelgames.expeditionwarserver.service;

import java.util.List;

import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeMine;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionAllianceBattleManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;

public class ExpeditionMineNodeService {

    public static ExpeditionMineNodeService instance;

    protected GameStorageManager storageManager;

    public ExpeditionMineNodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createMine(ExpeditionWarNodeMine ent) {
        this.storageManager.create(ent);
    }

    public List<ExpeditionWarNodeMine> findMineNodes(long warId) {
        return this.storageManager.query(ExpeditionWarNodeMine.class, warId);
    }

    public ExpeditionWarNodeMine createMine(long nodeId, long warId, int gid, int level) {
        ExpeditionWarNodeMine nodeInfo = new ExpeditionWarNodeMine();
        nodeInfo.setNodeId(nodeId);
        nodeInfo.setWarId(warId);
        nodeInfo.setGid(gid);
        nodeInfo.setLevel(level);
        this.createMine(nodeInfo);
        return nodeInfo;
    }

    public void deleteMineNode(ExpeditionWarNodeMine info) {
        if (info != null) {
            this.storageManager.delete(info);
        }
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(info.getWarId()).getMapNodeWrite(info.getNodeId());
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getMarchingTroopList(info.getNodeId(), info.getWarId());
        if (node != null) {
            node.delete();
        }
        for (ExpeditionWarTroop troop : troops) {
            LoggerService.debug("remove AllianceBattleManager warId:{} troop:{} userId:{}", info.getWarId(), troop.getId(), troop.getUserId());
            ExpeditionAllianceBattleManager.getInstance(info.getWarId()).refreshOnRemoveAttackingTroop(troop);
        }
    }

}
