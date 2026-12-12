package com.camelgames.alliancebattleserver.world;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.alliancebattleserver.Bootstrap;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;

public class AllianceWarMapNodeManager extends WorldEntityProcessor<AllianceWarMapNode> {
    public static AllianceWarMapNodeManager instance = new AllianceWarMapNodeManager();
    ConcurrentHashMap<Long, AllianceWarMapNode> mapNodes = new ConcurrentHashMap<Long, AllianceWarMapNode>();

    public AllianceWarMapNode getReadMapNode(long alliBattleId, int nodeIndex) {
        long nodeId = AllianceWarMapNode.toId(alliBattleId, nodeIndex);
        return getMapNode(nodeId, true);
    }

    public AllianceWarMapNode getWriteMapNode(long alliBattleId, int nodeIndex) {
        long nodeId = AllianceWarMapNode.toId(alliBattleId, nodeIndex);
        return getMapNode(nodeId, false);
    }

    public AllianceWarMapNode getWriteNode(long nodeId) {
        return getMapNode(nodeId, false);
    }

    public AllianceWarMapNode getReadNode(long nodeId) {
        return getMapNode(nodeId, true);
    }

    private AllianceWarMapNode getMapNode(long id, boolean readOnly) {
        AllianceWarMapNode mapNode = WorldEntityManager.instance.getEntity(AllianceWarMapNode.class, id);
        if (mapNode == null) {
            return null;
        } else {
            return mapNode.begin(readOnly);
        }
    }

    @Override
    protected AllianceWarMapNode get(long id) {
        return mapNodes.get(id);
    }

    @Override
    protected void add(AllianceWarMapNode node) {
        mapNodes.put(node.getNodeId(), node);
        node.onAdd();
    }

    private void syncNodeInfo(AllianceWarMapNode node) {
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            if (node.isDeleted()) {
                LoggerService.debug("remove nodeId:{}", node.getNodeId());
                // SyncService.instance.sendRemoveMessge(node);
            } else {
                // SyncService.instance.sendSyncNodeMessage(node);
            }

        }
    }

    @Override
    protected void update(AllianceWarMapNode node) {
        AllianceWarMapNode source = (AllianceWarMapNode) node.getSource();
        node.onUpdate(node, source);
        node.getSource().copyFrom(node);
    }

    @Override
    protected void delete(AllianceWarMapNode node) {
        mapNodes.remove(node.getNodeId());
        node.onDelete();
        syncNodeInfo(node);
        LoggerService.debug("deleteAlliaceNode nodeId:{},confIndex:{},mapindex:{}", node.getAllianceWarId(), node.getConfIndex(), node.getMapIndex());
    }

    public AllianceWarMapNode addNodeToBattle(AlliBattle war, AllianceWarNodeConf nodeConf, int mapIndex) {
        AllianceWarMapNode newNode = new AllianceWarMapNode(war.getId(), nodeConf.getIndex(), nodeConf.getBattleFieldNodeType(), mapIndex);
        long nodeId = newNode.getNodeId();
        AllianceWarMapNode oldNode = getMapNode(nodeId, true);
        if (oldNode != null) {
            LoggerService.error("addNodeToBattle-error battleId{},nodeIndex:{},type:{}", war.getId(), nodeConf.getIndex(), nodeConf.getBattleFieldNodeType());
            return oldNode;
        }

        newNode.create();
        return newNode;
    }

    public void lockNodes(Long... nodeIds) {
        Arrays.sort(nodeIds);
        for (long id : nodeIds) {
            lockNode(id);
        }
    }

    private void lockNode(long nodeId) {
        AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
    }

}
