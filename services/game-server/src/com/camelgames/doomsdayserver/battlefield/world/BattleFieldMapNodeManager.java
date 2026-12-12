package com.camelgames.doomsdayserver.battlefield.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldEntity;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.tools.JsonUtils;

public abstract class BattleFieldMapNodeManager<T extends BattleFieldMapNode> extends WorldEntityProcessorProxy {
    public BattleFieldMapNodeManager(WorldEntityManager worldEntityManager) {
        super(worldEntityManager);
        // TODO Auto-generated constructor stub
    }

    ConcurrentHashMap<Long, BattleFieldMapNode> mapNodes = new ConcurrentHashMap<Long, BattleFieldMapNode>();

    // 这些方法中不能尝试更新db,因为的db transation在这个时候已经完成了
    protected abstract void onUpdateRemoveTroopFromNode(List<Long> removeUsers, BattleFieldMapNode node);

    protected abstract void onUpdateAddTroopToNode(List<Long> addUsers, BattleFieldMapNode node);

    protected abstract void syncNodeInfo(BattleFieldMapNode node);

    protected abstract void onDelete(long nodeId);

    protected abstract void onAdd(BattleFieldMapNode node);

    public abstract boolean isEnemy(BattleFieldMapNode node, long userId);
    
    public abstract void lockRelateNodes(long nodeId);

    public BattleFieldMapNode getWriteNode(long nodeId) {
        return getMapNode(nodeId, false);
    }

    public BattleFieldMapNode getReadNode(long nodeId) {
        return getMapNode(nodeId, true);
    }

    private BattleFieldMapNode getMapNode(long id, boolean readOnly) {
        BattleFieldMapNode mapNode = worldEntityManager.getEntity(BattleFieldMapNode.class, id);
        if (mapNode == null) {
            return null;
        } else {
            return mapNode.beginByTransmit(readOnly);
        }
    }

    @Override
    protected BattleFieldMapNode get(long id) {
        return mapNodes.get(id);
    }

    @Override
    protected void add(WorldEntity t) {
        BattleFieldMapNode node = (BattleFieldMapNode) t;
        mapNodes.put(node.getNodeId(), node);
        onAdd(node);
    }

    @Override
    protected void update(WorldEntity t) {
        BattleFieldMapNode node = (BattleFieldMapNode) t;
        BattleFieldMapNode source = node.getSourceFromProxy();
        onUpdate(node, source);
        source.copyFrom(node);

    }

    public void onUpdate(BattleFieldMapNode node, BattleFieldMapNode source) {
        // 比较改变内容
        List<Long> oldDefencers = source.getDefendTroopsId();
        List<Long> newDefencers = node.getDefendTroopsId();

        LoggerService.debug("updateAllianceWarNode battleNodeId:{},type:{},oldDefence:{},newDefence:{},warId:{}", node.getId(), node.getBattleFieldNodeType(),
                JsonUtils.toString(oldDefencers), JsonUtils.toString(newDefencers), node.getAllianceWarId());
        LoggerService.debug("updateAllianceWarNode battleNodeId:{},type:{},oldMarching:{},newMarching:{},warId:{}", node.getId(), node.getBattleFieldNodeType(),
                JsonUtils.toString(source.getMarchingTroops()), JsonUtils.toString(node.getMarchingTroops()), node.getAllianceWarId());

        List<Long> removeTroops = new ArrayList<Long>();
        List<Long> addTroops = new ArrayList<Long>();
        for (Long uid : oldDefencers) {
            if (newDefencers.contains(uid)) {
                continue;
            } else {
                removeTroops.add(uid);
            }
        }

        for (Long uid : newDefencers) {
            if (oldDefencers.contains(uid)) {
                continue;
            } else {
                addTroops.add(uid);
            }
        }

        onUpdateRemoveTroopFromNode(removeTroops, node);
        onUpdateAddTroopToNode(addTroops, node);
    }

    @Override
    protected void delete(WorldEntity t) {
        BattleFieldMapNode node = (BattleFieldMapNode) t;
        mapNodes.remove(node.getNodeId());
        onDelete(node.getId());
        syncNodeInfo(node);
        LoggerService.debug("deleteAlliaceNode nodeId:{},confIndex:{},mapindex:{}", node.getAllianceWarId(), node.getConfIndex(), node.getMapIndex());
    }

    public BattleFieldMapNode addNodeToBattle(long warId, AllianceWarNodeConf nodeConf, int mapIndex) {
        BattleFieldMapNode newNode = new BattleFieldMapNode(warId, nodeConf.getIndex(), nodeConf.getBattleFieldNodeType(), mapIndex);
        long nodeId = newNode.getNodeId();
        BattleFieldMapNode oldNode = getMapNode(nodeId, true);
        if (oldNode != null) {
            LoggerService.error("addNodeToBattle-error battleId{},nodeIndex:{},type:{},nodeId:{}", warId, nodeConf.getIndex(), nodeConf.getBattleFieldNodeType(), nodeId);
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
        getWriteNode(nodeId);
    }

}
