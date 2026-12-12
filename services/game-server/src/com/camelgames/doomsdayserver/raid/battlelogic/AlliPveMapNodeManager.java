package com.camelgames.doomsdayserver.raid.battlelogic;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNodeManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.configs.AllianceWarMapNodeConfManager;
import com.camelgames.doomsdayserver.raid.BattleFieldViewService;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class AlliPveMapNodeManager extends BattleFieldMapNodeManager<BattleFieldMapNode> {
    //

    public AlliPveMapNodeManager(WorldEntityManager worldEntityManager) {
        super(worldEntityManager);
        // TODO Auto-generated constructor stub
    }

    @Override
    protected void onUpdateRemoveTroopFromNode(List<Long> removeTroops, BattleFieldMapNode node) {
        long nodeId = node.getId();
        int confNodeIndex = node.getConfIndex();
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(node.getAllianceWarId());
        for (Long troopId : removeTroops) {
            LoggerService.debug("updateAllianceWarNode-remove trId:{},nid:{},warId:{}", troopId, nodeId, node.getAllianceWarId());
            WorldMessageManager.instance.send(allPlayers, BattleFieldViewService.instance.createRemoveTroopMessage(confNodeIndex, troopId));
        }
    }

    @Override
    protected void onUpdateAddTroopToNode(List<Long> addTroops, BattleFieldMapNode node) {
        long nodeId = node.getNodeId();
        int confIndex = node.getConfIndex();
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(node.getAllianceWarId());
        for (Long troopId : addTroops) {
            LoggerService.debug("updateAllianceWarNode-addNew trId:{},nid:{},warId:{}", troopId, nodeId, node.getAllianceWarId());
            AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroop(troopId);
            WorldMessageManager.instance.send(allPlayers, BattleFieldViewService.instance.createAddTroopUpdateData(confIndex, troop));
        }
    }

    @Override
    protected void syncNodeInfo(BattleFieldMapNode node) {
        LoggerService.debug("delete alliPvpMapNode nodeId:{},warId:{}", node.getNodeId(), node.getAllianceWarId());

    }

    @Override
    protected void onDelete(long nodeId) {

    }

    @Override
    protected void onAdd(BattleFieldMapNode node) {

    }

    @Override
    public boolean isEnemy(BattleFieldMapNode node, long userId) {
        long firstDefencer = node.getFirstDefencer();
        if (UserInfo.NPC_USER == userId) {
            if (AllianceWarMapNodeConfManager.instance.getMapConfByIndex(node.getMapIndex()).getLeftHeader().getIndex() == node.getConfIndex()) {
                return true;
            } else {
                return firstDefencer != UserInfo.NO_USER && firstDefencer != UserInfo.NPC_USER;
            }
        } else {
            if (AllianceWarMapNodeConfManager.instance.getMapConfByIndex(node.getMapIndex()).getRightHeader().getIndex() == node.getConfIndex()) {
                return true;
            } else {
                return firstDefencer != UserInfo.NO_USER && firstDefencer == UserInfo.NPC_USER;
            }
        }
    }

    @Override
    public void lockRelateNodes(long nodeId) {
        long startTime = Time.nowLong();
        BattleFieldMapNode node = getReadNode(nodeId);
        if (node == null) {
            LoggerService.debug("lockRelateNodes-error nodeId:{} is null", nodeId);
            return;
        }
        List<Long> allTroops = node.getAllTroops();
        Set<Long> lockNodes = new HashSet<Long>();
        lockNodes.add(nodeId);
        List<AlliPveTroopInfo> troops = AlliPveTroopService.instance.getReadTroopListByIds(allTroops);
        for (AlliPveTroopInfo troop : troops) {
            lockNodes.add(troop.getFromNodeId());
            lockNodes.add(troop.getToNodeId());
        }
        lockNodes(lockNodes.toArray(new Long[0]));
        LoggerService.debug("lock allipve relate node:{} use time:{},nodes:{}", nodeId, Time.nowLong() - startTime, JsonUtils.toString(lockNodes));

    }
}
