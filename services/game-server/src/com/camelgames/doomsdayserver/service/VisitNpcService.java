package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.VisitNpcNodeInfo;
import com.camelgames.doomsdayserver.world.HalloweenNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class VisitNpcService {

    public static VisitNpcService instance;

    protected GameStorageManager storageManager;

    public VisitNpcService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(VisitNpcNodeInfo npc) {
        this.storageManager.create(npc);
    }

    public void delete(VisitNpcNodeInfo npc) {
        this.storageManager.delete(npc);
    }

    public VisitNpcNodeInfo getVisitNpcNode(long id) {
        return this.storageManager.get(VisitNpcNodeInfo.class, id);
    }

    public VisitNpcNodeInfo createHalloweenNPCInfo(long nodeId, int gid, int level, long activityId) {
        VisitNpcNodeInfo npc = new VisitNpcNodeInfo();
        npc.setNodeId(nodeId);
        npc.setGid(gid);
        npc.setLevel(level);
        npc.setActivityId(activityId);
        this.create(npc);
        return npc;
    }

    public void deleteHalloweenNPCInfo(HalloweenNode node) {
        VisitNpcNodeInfo npc = getVisitNpcNode(node.getInfoId());
        if (npc != null)
            this.delete(npc);
        node.delete();
    }

    public HalloweenNode createHalloweenNPCNode(long nodeId, int gid, int level, long infoId, long activityId) {
        HalloweenNode node = new HalloweenNode(nodeId, gid, level, infoId, activityId);
        node.create();
        return node;
    }

    public void finishHalloweenActivity() {
        List<VisitNpcNodeInfo> list = GameStorageManager.getInstance().getDbTool().findAll(VisitNpcNodeInfo.class);
        for (VisitNpcNodeInfo npc : list) {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(npc.getNodeId());
            if (node != null && node.isHalloweenNpc()) {
                node.delete();
            }
            this.storageManager.delete(npc);
        }
    }

}
