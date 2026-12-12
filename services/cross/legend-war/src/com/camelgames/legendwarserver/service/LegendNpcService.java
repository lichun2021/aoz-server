package com.camelgames.legendwarserver.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarNodeAct;
import com.camelgames.legendwarserver.bean.LegendWarNodeNpc1;
import com.camelgames.legendwarserver.bean.LegendWarNodeNpc9;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.battle.LegendBattleResult;
import com.camelgames.legendwarserver.service.battle.LegendBattleResultService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendActNode;
import com.camelgames.legendwarserver.world.LegendAllianceBattleManager;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendNpc1Node;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.NPC1Reward;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.LegendWarKillConfManager;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class LegendNpcService {

    public static LegendNpcService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public LegendNpcService() {
        instance = this;
    }

    public LegendWarNodeNpc1 createNpc1(LegendWarNodeNpc1 nodeInfo) {
        this.storageManager.create(nodeInfo);
        return nodeInfo;
    }

    public void updateNpc1(LegendWarNodeNpc1 nodeInfo) {
        this.storageManager.update(nodeInfo);
    }

    public void deleteNpc1(LegendWarNodeNpc1 nodeInfo) {
        if (nodeInfo != null)
            this.storageManager.delete(nodeInfo);
    }

    public LegendWarNodeNpc1 createNpc1(long nodeId, long warId, int gid, int level) {
        LegendWarNodeNpc1 nodeInfo = new LegendWarNodeNpc1();
        nodeInfo.setNodeId(nodeId);
        nodeInfo.setWarId(warId);
        nodeInfo.setGid(gid);
        nodeInfo.setCreateTime(Time.nowInt());
        nodeInfo.setLevel(level);
        this.createNpc1(nodeInfo);
        return nodeInfo;
    }

    public LegendWarNodeAct createNpcAct(long nodeId, long warId, int gid, int level, double hp) {
        LegendWarNodeAct nodeInfo = new LegendWarNodeAct();
        nodeInfo.setNodeId(nodeId);
        nodeInfo.setWarId(warId);
        nodeInfo.setGid(gid);
        nodeInfo.setLevel(level);
        nodeInfo.setHp(hp);
        this.createNpcAct(nodeInfo);
        return nodeInfo;
    }

    public List<LegendWarNodeNpc1> getNpc1List(long warId) {
    	return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + LegendWarNodeNpc1.EntryTableName + " where war_id=" + warId, LegendWarNodeNpc1.class,
                new Object[] {});
    }

    public LegendWarNodeNpc1 getNpc1Node(long warId, long nodeId) {
        List<LegendWarNodeNpc1> list = this.getNpc1List(nodeId);
        for (LegendWarNodeNpc1 l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

    public LegendWarNodeNpc9 createNpc9(LegendWarNodeNpc9 nodeInfo) {
        storageManager.create(nodeInfo);
        return nodeInfo;
    }

    public void updateNpc9(LegendWarNodeNpc9 nodeInfo) {
        storageManager.update(nodeInfo);
    }

    public void deleteNpc9(LegendWarNodeNpc9 nodeInfo) {
        if (nodeInfo != null)
            storageManager.delete(nodeInfo);
    }

    public LegendWarNodeNpc9 createNpc9(long nodeId, long warId, int gid, int level, long shield) {
        LegendWarNodeNpc9 nodeInfo = new LegendWarNodeNpc9();
        nodeInfo.setNodeId(nodeId);
        nodeInfo.setWarId(warId);
        nodeInfo.setGid(gid);
        nodeInfo.setCreateTime(Time.nowInt());
        nodeInfo.setLevel(level);
        nodeInfo.setShield(shield);
        createNpc9(nodeInfo);
        return nodeInfo;
    }

    public List<LegendWarNodeNpc9> getNpc9List(long warId) {
        return storageManager.query(LegendWarNodeNpc9.class, warId);
    }

    public LegendWarNodeNpc9 getNpc9Node(long warId, long nodeId) {
        List<LegendWarNodeNpc9> list = getNpc9List(warId);
        for (LegendWarNodeNpc9 l : list) {
            if (l.getNodeId() == nodeId)
                return l;
        }
        return null;
    }

    public BattleTroopData getNpcTroopData(LegendMapNode npcNode, NpcConf conf) {
        TroopFormation formation = new TroopFormation(UserInfo.NPC_USER, conf.getSoldiers());
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = 0;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = 0L;
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = npcNode.getUserId();
        troopData.userView.name = conf.getGid() + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(conf.getSoldiers());
        troopData.userView.x = LegendMapNode.idToX(npcNode.getId());
        troopData.userView.y = LegendMapNode.idToY(npcNode.getId());
        formation.buildData(troopData, BattleFieldPosition.top);
        return troopData;
    }

    public void arriveNpc1(LegendWarTroop troopInfo, LegendNpc1Node node) {
        LegendBattle battle = LegendBattleService.instance.startBattle(node);
        battle.setFirstAttackerId(troopInfo.getUserId());
        List<BattleTroopData> troopDataList = Lists.newArrayList();
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(node.getGid(), node.getLevel());
        BattleTroopData npcTroopData = getNpcTroopData(node, conf);
        troopDataList.add(npcTroopData);
        BattleTroopData userTroopData = LegendBattleService.instance.buildBattleTroopData(battle, node, troopInfo);
        troopDataList.add(userTroopData);
        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;

        RPCBattleFight.Response response = LegendBattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        LegendBattleResult result = LegendBattleResultService.instance.processBattle(battle);
        processNpc1Result(result);
        LegendBattleResultService.instance.sendQuickFightResult(troopInfo.getId(), node, result.isAttackerWin);
        LegendTroopService.instance.withdraw(troopInfo);
        if (result.isAttackerWin) {
            node.delete();
            LegendWarNodeNpc1 nodeInfo = this.getNpc1Node(troopInfo.getWarId(), node.getId());
            deleteNpc1(nodeInfo);
        }
    }

    private void processNpc1Result(LegendBattleResult result) {
        LegendMapNode mapNode = result.mapNode;
        boolean isAttackerWin = result.isAttackerWin;
        List<LegendWarTroop> troops = result.troops;
        Map<Long, Integer> powerLoseMap = result.powerLoseMap;
        Map<Long, Integer> totalPowerMap = result.powerBeforeBattleMap;
        BattleReport battleReport = result.battleReport;

        Map<Long, Map<Integer, Integer>> survivedSoldierMap = result.survivedSoldierMap;
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = result.woundedSoliderMap;
        Map<Long, Map<Integer, Integer>> deathSoliderMap = result.deathSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderMap = result.killSoliderMap;
        Map<Long, NPC1Reward> rewardsMap = Maps.newHashMap();

        Map<Long, Integer> increasePetXpMap = Maps.newHashMap();
        LegendNpc1Node node = (LegendNpc1Node) mapNode;
        if (isAttackerWin) {
            for (LegendWarTroop troop : troops) {
                int score = LegendWarKillConfManager.getKillMonsterScore(node.getLevel());
                if (score > 0) {
                    List<Reward> normalReward = Lists.newArrayList();
                    normalReward.add(new Reward(GlobalType.lwScore.id(), 0, score));
                    List<Reward> extraRewards = Lists.newArrayList();
                    List<Reward> firstKillReward = Lists.newArrayList();
                    List<Reward> activityReward = Lists.newArrayList();
                    NPC1Reward reward = new NPC1Reward(normalReward, extraRewards, firstKillReward, false, activityReward);
                    rewardsMap.put(troop.getUserId(), reward);
                    LegendRewardService.instance.giveReward(troop.getUserId(), GlobalType.lwScore.id(), 0, score);
                }
            }
        }
        LegendMailService.instance.sendPveMail(node, isAttackerWin, troops, rewardsMap, powerLoseMap, totalPowerMap, battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap,
                killSoliderMap, result, increasePetXpMap);
    }

    public long getNpcTotalHp(int gid, int level) {
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(gid, level);
        int soldierGid = conf.getSoldierGid();
        WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(soldierGid);
        return wConf.getHp();
    }

    public List<BattleTroopData> getActivityMonsterTroopDataByNode(LegendMapNode mapNode) {
        LegendActNode node = (LegendActNode) mapNode;
        return getMonsterTroopDataByNode(node.getUserId(), node.getId(), node.getGid(), node.getLevel(), node.getHp());
    }

    private List<BattleTroopData> getMonsterTroopDataByNode(long userId, long nodeId, int gid, int level, double hp) {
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
        troopData.troopId = LegendWarTroop.NPC_TROOP_ID;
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
        troopData.userView.x = LegendMapNode.idToX(nodeId);
        troopData.userView.y = LegendMapNode.idToY(nodeId);
        formation.buildData(troopData, BattleFieldPosition.top);
        List<BattleTroopData> retList = new ArrayList<BattleTroopData>();
        retList.add(troopData);
        return retList;
    }

    public LegendWarNodeAct createNpcAct(LegendWarNodeAct nodeInfo) {
        this.storageManager.create(nodeInfo);
        return nodeInfo;
    }

    public void updateNpcAct(LegendWarNodeAct nodeInfo) {
        this.storageManager.update(nodeInfo);
    }

    public void deleteNpcAct(LegendWarNodeAct nodeInfo) {
        if (nodeInfo != null) {
            this.storageManager.delete(nodeInfo);
        }
    }

    public List<LegendWarNodeAct> getNpcActList(long warId) {
        return this.storageManager.query(LegendWarNodeAct.class, warId);
    }

    public LegendWarNodeAct getNpcActNode(long warId, long nodeId) {
        List<LegendWarNodeAct> list = this.getNpcActList(warId);
        for (LegendWarNodeAct l : list) {
            if (l.getNodeId() == nodeId) {
                return l;
            }
        }
        return null;
    }

    public void updateNpcAct(LegendActNode node, double hp) {
        LegendWarNodeAct info = this.getNpcActNode(node.getWarId(), node.getId());
        if (info == null) {
            info = LegendNpcService.instance.createNpcAct(node.getId(), node.getWarId(), node.getGid(), node.getLevel(), hp);
        } else {
            info.setLeftHp(hp);
            this.updateNpcAct(info);
        }
        node = (LegendActNode) LegendMapNodeManager.getInstance(node.getWarId()).getMapNodeWrite(node.getId());
        node.needSync();
        node.setLeftHp(hp);
        node.update();
    }

    public void deleteNpcAct(LegendActNode node) {
        LegendWarNodeAct info = this.getNpcActNode(node.getWarId(), node.getId());
        if (info != null) {
            this.deleteNpcAct(info);
        }
        List<LegendWarTroop> troops = LegendTroopService.instance.getMarchingTroopList(node.getId(), node.getWarId());
        node.delete();
        for (LegendWarTroop troop : troops) {
            LoggerService.debug("remove AllianceBattleManager warId:{} troop:{},userId:{}", node.getWarId(), troop.getId(), troop.getUserId());
            LegendAllianceBattleManager.getInstance(node.getWarId()).refreshOnRemoveAttackingTroop(troop);
        }
    }

}
