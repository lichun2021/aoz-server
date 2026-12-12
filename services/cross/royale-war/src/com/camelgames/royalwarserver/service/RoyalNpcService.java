package com.camelgames.royalwarserver.service;

import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalWarNodeAct;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.world.RoyalActNode;
import com.camelgames.royalwarserver.world.RoyalAllianceBattleManager;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoyalNpcService {
    public static RoyalNpcService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public RoyalNpcService() {
        instance = this;
    }

    public RoyalWarNodeAct createNpcAct(long nodeId, long warId, int battleField, int gid, int level, double hp, int expireTime, RoyalWarStatus status) {
        RoyalWarNodeAct nodeInfo = new RoyalWarNodeAct();
        nodeInfo.setNodeId(nodeId);
        nodeInfo.setWarId(warId);
        nodeInfo.setBattleField(battleField);
        nodeInfo.setGid(gid);
        nodeInfo.setLevel(level);
        nodeInfo.setHp(hp);
        nodeInfo.setExpireTime(expireTime);
        nodeInfo.setStatus(status);
        this.createNpcAct(nodeInfo);
        return nodeInfo;
    }

    public RoyalWarNodeAct createNpcAct(RoyalWarNodeAct nodeInfo) {
        this.storageManager.create(nodeInfo);
        return nodeInfo;
    }

    public void deleteNpcAct(RoyalWarNodeAct nodeInfo) {
        if (nodeInfo != null) {
            this.storageManager.delete(nodeInfo);
        }
    }
    
    public void updateNpcAct(RoyalWarNodeAct nodeInfo) {
        this.storageManager.update(nodeInfo);
    }

    public List<RoyalWarNodeAct> getNpcActList(long warId) {
        return this.storageManager.query(RoyalWarNodeAct.class, warId);
    }

    public RoyalWarNodeAct getNpcActNode(long warId, int battleField, long nodeId) {
        List<RoyalWarNodeAct> list = this.getNpcActList(warId);
        for (RoyalWarNodeAct l : list) {
            if (l.getBattleField() == battleField && l.getNodeId() == nodeId) {
                return l;
            }
        }
        return null;
    }
    
    public long getNpcTotalHp(int gid, int level) {
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(gid, level);
        int soldierGid = conf.getSoldierGid();
        WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(soldierGid);
        return wConf.getHp();
    }

    public void deleteNpcAct(RoyalActNode node) {
        RoyalWarNodeAct info = this.getNpcActNode(node.getWarId(), node.getBattleField(), node.getId());
        if (info != null) {
            this.deleteNpcAct(info);
        }
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getMarchingTroopList(node.getId(), node.getWarId(), node.getBattleField());
        node.delete();
        for (RoyalWarTroop troop : troops) {
            RoyalAllianceBattleManager.getInstance(node.getWarId()).refreshOnRemoveAttackingTroop(troop);
        }
    }
    
    public void updateNpcAct(RoyalActNode node, double hp) {
        RoyalWarNodeAct info = this.getNpcActNode(node.getWarId(), node.getBattleField(),node.getId());
        info.setLeftHp(hp);
        this.updateNpcAct(info);
        node = (RoyalActNode) RoyalMapNodeManager.getInstance(node.getWarId(),node.getBattleField()).getMapNodeWrite(node.getId());
        node.needSync();
        node.setLeftHp(hp);
        node.update();
    }
    
    public List<BattleTroopData> getActivityMonsterTroopDataByNode(RoyalMapNode mapNode) {
        RoyalActNode node = (RoyalActNode) mapNode;
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), node.getHp());
    }
    
    public List<BattleTroopData> getMonsterTroopDataByNode(long userId, long nodeId, int gid, int level, double hp) {
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(gid, level);

        TroopFormation formation = null;
        if (gid == GlobalType.mapNpc6_2.id()) {
            formation = new TroopFormation(UserInfo.NPC_USER, conf.getSoldiers());
        } else {
            Map<Integer, Double> monsterSoldier = new HashMap<Integer, Double>();
            monsterSoldier.put(conf.getSoldierGid(), hp);
            formation = TroopFormation.createFloatNpcFormation(UserInfo.NPC_USER, monsterSoldier);
        }

        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = RoyalWarTroop.NPC_TROOP_ID;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = 0L;
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = userId;
        troopData.userView.name = gid + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(conf.getSoldiers());
        troopData.userView.x = RoyalMapNode.idToX(nodeId);
        troopData.userView.y = RoyalMapNode.idToY(nodeId);
        formation.buildData(troopData, BattleFieldPosition.top);
        List<BattleTroopData> retList = new ArrayList<BattleTroopData>();
        retList.add(troopData);
        return retList;
    }
}
