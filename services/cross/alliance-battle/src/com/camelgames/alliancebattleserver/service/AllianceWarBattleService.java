package com.camelgames.alliancebattleserver.service;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.schedule.AllianceNodeBattleFinishEvent;
import com.camelgames.alliancebattleserver.schedule.RetreatBattleFightEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.service.battle.AllianceWarBattleResultService;
import com.camelgames.alliancebattleserver.service.battle.BattleResult;
import com.camelgames.alliancebattleserver.service.nodeoperator.NodeOperator;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.alliancebattleserver.world.AlliBattleUserLockManager;
import com.camelgames.alliancebattleserver.world.AllianceWarBattleWatcher;
import com.camelgames.alliancebattleserver.world.AllianceWarBattleWatcherManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.alliancebattleserver.world.WorldNodeBattleManager;
import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.doomsdayserver.BattleSeedGenerator;
import com.camelgames.doomsdayserver.GameEnums.BattleType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode.BattleFieldNodeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReportResult;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCreateCrossWarResultMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattleQuickFightResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleEngineWrapper;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AllianceWarBattleService {
    public static AllianceWarBattleService instance = new AllianceWarBattleService();
    BattleEngineWrapper engineWrapper = new BattleEngineWrapper();
    
    public void onBootstrap() {
        long time = Time.nowLong();
        engineWrapper.initLuaStates();
        JavaBattleEngineWrapper.init(ConfigManager.getInstance().getConf());
        LoggerService.info("init lua states completed, used " + (Time.nowLong() - time) + " ms.");
    }

    public BattleData createInitBattleData(AllianceWarMapNode mapNode, NodeBattle battle) {
        BattleData data = new BattleData();
        data.snapData.timeNotCounted = 0;
        data.snapData.itemId = 0;
        data.snapData.frameCount = 0;
        data.snapData.startTime = battle.getStartTime();
        data.snapData.randomSeed = battle.getBattleSeed();
        data.id = battle.getId();
        data.maxWarriorInBattle = ConstantConfig.max_warrior_in_battle;
        return data;
    }

    public NodeBattle startBattle(AllianceWarMapNode node, BattleType battleType) {
        long startTime = Time.nowLong();
        NodeBattle battle = node.createBattle();
        battle.setStartTime(startTime);
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600) + battle.hashCode()));
        battle.setBattleSeed(BattleSeedGenerator.createRandomSeed());
        battle.setCurrentBattleData(AllianceWarBattleService.instance.createInitBattleData(node, battle));
        battle.setFirstDefenderId(node.getFirstDefencer());
        battle.setType(battleType);
        battle.create();
        node.setInBattle(true);
        node.update();

        AllianceWarBattleWatcher watcher = new AllianceWarBattleWatcher(battle.getId());
        watcher.create();

        //
        ViewAlliBattleUpdataData data = ViewService.instance.createAlliBattleData(node.getId(), battle);
        AllianceWarReplayService.instance.createMessage(data, node.getAllianceWarId());

        for (long userId : node.getDefendTroops().keySet()) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            troopInfo.setTroopStatus(TroopStatus.battle);
            AllianceTroopService.instance.update(troopInfo);
        }

        LoggerService.debug("battle {} started", battle.getId());
        return battle;
    }

    public void joinBattle(AllianceWarMapNode node, List<TroopInfo> troopList) {
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(node.getBattleId());
        boolean joinNewTroop = false;
        for (TroopInfo troopInfo : troopList) {
            boolean canJoinBattle = battle.isFirstFight() || (troopInfo.getEndMarchTime() < battle.getFinishTime());
            if (battle.isQuickFight() && battle.getFinishCounter() > 0) {
                LoggerService.debug("join battle in quick fight battle :{},user:{}", battle.getId(), troopInfo.getUserId());
                canJoinBattle = false;
            }

            if (!canJoinBattle) {
                node.addWaitingAttackTroop(troopInfo);
                node.update();
            } else {
                if (battle.getCurrentJoinedTroopIds().isEmpty() && troopInfo.getEndMarchTime() > battle.getStartTime()) { // 修正到达时间有误差导致快速战斗无法获取进攻方部队的问题
                    LoggerService.info("troop {} end march time < battle start time", troopInfo.getUserId());
                    troopInfo.setEndMarchTime(battle.getStartTime());
                    AllianceTroopService.instance.update(troopInfo);
                }

                if (NodeOperator.isEnemy(node, troopInfo.getUserId())) {
                    if (battle.getFirstAttackerId() == UserInfo.NO_USER) {
                        battle.setFirstAttackerId(troopInfo.getUserId());
                        battle.setFirstAttackerTroopId(troopInfo.getUserId());
                    }

                    // 将troopInfo添加到attacking队列
                    node.addAttackingTroop(troopInfo.getUserId());
                    node.update();
                } else {
                    boolean addNew = node.addDefendTroop(troopInfo.getUserId(), troopInfo.getUserId());
                    if (addNew) {
                        AllianceWarReplayService.instance.createMessage(ViewService.instance.createAddTroopUpdateData(node.getConfIndex(), troopInfo), troopInfo.getWarId());
                    }
                    node.update();
                    node.needSync();
                }
                node.removeWaitingAttack(troopInfo.getUserId());
                node.update();

                if (battle.getCurrentJoinedTroopIds().contains(troopInfo.getUserId())) {
                    LoggerService.debug("ignore joined troop in joinBattle {} user {} node {}", troopInfo.getUserId(), troopInfo.getUserId(), node.getId());
                } else {
                    joinNewTroop = true;
                }
            }

        }

        if (joinNewTroop) {
            battle.update();
            AllianceWarBattleService.instance.fight(battle);
        }
    }

    public void joinBattle(AllianceWarMapNode node, TroopInfo troopInfo) {
        joinBattle(node, Lists.newArrayList(troopInfo));
    }

    public RPCBattleFight.Response testFight(String name) {
        try {
            RPCBattleFight.Request request = GameUtility.getMessageBase(name, RPCBattleFight.Request.class);
            RPCBattleFight.Response response = this.engineWrapper.processFightRequest(request);
            LoggerService.debug("response-allibattle " + response.toString());
            return response;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void fight(NodeBattle battle) {
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getWriteNode(battle.getNodeId());
        if (!mapNode.isInBattle()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        List<BattleTroopData> joinedTroopData = battle.getCurrentJoinedTroopDataList();
        NodeOperator nodeOpt = NodeOperator.getOperatorByType(mapNode.getBattleFieldNodeType());
        List<BattleTroopData> marchingTroopData = nodeOpt.getArmyDataList(mapNode);
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        troopDataList.addAll(joinedTroopData);
        troopDataList.addAll(marchingTroopData);
        BattleData battleData = createInitBattleData(mapNode, battle);
        battleData.marchingTroops = troopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        
        if (GlobalConf.instance.getPvpDamageRate() != 0) {
            battleData.pvpDamageRate = GlobalConf.instance.getPvpDamageRate();
        }

        boolean firstFight = battle.getFinalBattleData() == null;
        boolean quickFight = false;

        if (firstFight) {
            battle.setQuickFight(quickFight);
            if (quickFight) {
                for (int i = troopDataList.size() - 1; i >= 0; i--) {
                    BattleTroopData troopDataItem = troopDataList.get(i);
                    if (troopDataItem.arriveTime > battle.getStartTime()) {
                        troopDataList.remove(i);
                    }
                }
            }
        }

        battleData.marchingTroops = troopDataList;
        for(BattleTroopData battleTroopData : battleData.marchingTroops) {
        	if(battleTroopData.userView != null ) {
        		boolean containsTitan = false;
                boolean containsFighter = false;
        		for(BattleTroopWarriorData warrior : battleTroopData.warriors) {
        			if(warrior.soldiers != null) {
        				for(Integer gid : warrior.soldiers.keySet()) {
        					if(GlobalType.isTitan(gid)) {
        						containsTitan = true;
        					}
                            if(GlobalType.isFighter(gid)) {
                                containsFighter = true;
                            }
        				}
        			}
        		}
        		if(containsTitan && (battleTroopData.userView.titanBattleInfo == null || battleTroopData.userView.titanBattleInfo.size() == 0)) {
        			battleTroopData.userView.titanBattleInfo = GameUtility.convertStringToList("20,100925442,0,-100,21,100925446,0", Integer.class);
            		LoggerService.debug("alliBattleFight titanInfo is null,userId :{}",battleTroopData.userId);
        		}
        		if(containsFighter) {
                    if ((battleTroopData.userView.fighterBattleInfo == null || battleTroopData.userView.fighterBattleInfo.size() == 0)) {
                        battleTroopData.userView.fighterBattleInfo = Lists.newArrayList();
                        LoggerService.debug("alliBattleFight fighterInfo is null, userId:{}", battleTroopData.userId);
                    }
                }
        	}
        }
        battleData.setArmySourceId();
        int fightTime = (int) (Time.nowLong() - battle.getStartTime());
        RPCBattleFight.Response response = fight(battleData, fightTime);
        battle.setTotalTime((response.totalTime));
        battle.setCurrentBattleData(response.battleData);
        battle.setFinalBattleData(response.finalBattleData);
        battle.update();

        for (long troopUserId : battle.getCurrentJoinedUserIds()) {
            TroopInfo joinedTroop = AllianceTroopService.instance.getTroopInfoByUserId(troopUserId);
            if (joinedTroop == null) {
                LoggerService.debug("fight error troopId:{} is null ,nodeId:{},battleId:{}", troopUserId, battle.getId(), mapNode.getId());
                continue;
            }
            if (joinedTroop.getStatus() != TroopStatus.battle) {
                joinedTroop.setTroopStatus(TroopStatus.battle);
            }
            AllianceTroopService.instance.update(joinedTroop);
        }
        AllianceNodeBattleFinishEvent event = null;
        if (firstFight && quickFight) {
            event = AllianceNodeBattleFinishEvent.createQuicklyBattle(battle);
            ScheduleEventManager.instance.submit(event);
        } else {
            event = new AllianceNodeBattleFinishEvent(battle, battle.getFinishTime());
            ScheduleEventManager.instance.submit(event);
        }
    }

    // 节点战斗出现异常
    public void failedBattle(long nodeId, long battleId) {
        // 找到进攻者,将进攻者的队伍飞回主城
        AllianceWarMapNodeManager.instance.lockNodes(nodeId);
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
        if (mapNode == null || !mapNode.isInBattle()) {
            // 盟战结束
            return;
        }
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(mapNode.getBattleId());
        if (battle != null) {
            WorldNodeBattleManager.instance.submitDeleteBattle(battle);
        } else {
            LoggerService.debug("failedBattle check battle is null battleId:{},nodeId:{}", battleId, nodeId);
            mapNode.setInBattle(false);
            mapNode.update();
            return;
        }
        NodeOperator operator = NodeOperator.getOperatorByType(mapNode.getBattleFieldNodeType());
        mapNode.setInBattle(false);
        mapNode.update();

        List<Long> allFightingUser = new ArrayList<Long>();
        allFightingUser.addAll(mapNode.getDefendTroops().values());
        allFightingUser.addAll(mapNode.getAttackTroops());

        Map<Long, Long> troops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long userId : troops.keySet()) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            AllianceTroopService.instance.goHome(troopInfo.getUserId());
        }

        LoggerService.debug("failedBattle node:{},battleId:{},attackingTroops:{},marchings:{},defencers:{}", nodeId, battleId, JsonUtils.toString(mapNode.getAttackTroops()), JsonUtils
                .toString(mapNode.getMarchingTroops()), JsonUtils.toString(mapNode.getDefendTroops()));
        List<Long> attackingUsers = new ArrayList<Long>(mapNode.getAttackTroops());
        List<TroopInfo> loses = new ArrayList<TroopInfo>();
        for (long userId : attackingUsers) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            AllianceTroopService.instance.goHome(troopInfo.getUserId());
            loses.add(troopInfo);
        }

        troops = new HashMap<Long, Long>(mapNode.getDefendTroops());
        List<TroopInfo> wins = new ArrayList<TroopInfo>();
        for (long userId : troops.keySet()) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            try {
                operator.enterNode(mapNode, troopInfo);
                wins.add(troopInfo);
            } catch (Exception e2) {
                AllianceTroopService.instance.goHome(troopInfo.getUserId());
                LoggerService.error("enter node failed after battle finished failed, troop id " + troopInfo.getUserId() + ", user " + troopInfo.getUserId(), e2);
            }
        }

        mapNode.clearAttackingTroops();
        mapNode.update();

        ViewAlliBattleUpdataData data = ViewService.instance.createEndBattleData(battle.getNodeId(), battle, wins, loses, allFightingUser, false);
        WorldMessageManager.instance.sendUpdateData(data, mapNode.getAllianceWarId());
        AllianceWarReplayService.instance.createMessage(data, mapNode.getAllianceWarId());
    }

    public BattleResult finishBattle(NodeBattle battle) {
        // 如果当前allianceWar已经超过时间那么不做结算
        long warId = AllianceWarMapNode.toWarId(battle.getNodeId());
        AlliBattle alliWar = AllianceWarService.instance.getDeclare(warId);
        if (Time.nowLong() >= alliWar.getFinishTime()) {
            LoggerService.debug("war is finish can not finish battle warId:{},battleId:{},nodeId:{}", warId, battle.getId(), battle.getNodeId());
            return null;
        }

        if (alliWar.isEnd()) {
            LoggerService.debug("war is end warId:{},battleId:{},nodeId:{}", warId, battle.getId(), battle.getNodeId());
            return null;
        }

        long finishStartTime = Time.nowLong();
        BattleResult battleResult = AllianceWarBattleResultService.instance.processBattle(battle);
        LoggerService.debug("processBattle-battleResult battle:{},useTime:{}", battle.getId(), Time.nowLong() - finishStartTime);
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getWriteNode(battle.getNodeId());
        if (mapNode == null) {
            LoggerService.debug("finishBattle error mapNode  is null nodeId:{} ", battle.getNodeId());
            return null;
        }

        WorldAllianceWar worldWar = WorldAllianceWarManager.instance.getWarWrite(warId);
        if (worldWar == null || !AllianceWarService.instance.isFightingWar(worldWar)) {
            LoggerService.debug("finishBattle error worldWar is invalid warId:{} ", warId);
            return null;
        }

        // 之前的一个finishBattle完成了战斗
        if (worldWar.isWaitingFinish()) {
            LoggerService.debug("finishBattle worldWar is waiting to finish warId:{} ", warId);
            return null;
        }

        long startTime = Time.nowLong();
        // 防守方先处理，确定中立节点所属关系
        List<TroopInfo> troops = new ArrayList<TroopInfo>();
        List<Long> userIdList = new ArrayList<Long>();
        for (TroopInfo troopInfo : battleResult.troops) {
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
                userIdList.add(troopInfo.getUserId());
            }
        }
        for (TroopInfo troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
                troops.add(troopInfo);
                userIdList.add(troopInfo.getUserId());
            }
        }
        // 锁定所有的用户
        AlliBattleUserLockManager.instance.lockUsers(userIdList.toArray(new Long[0]));
        LoggerService.debug("processBattle-lockUser battle:{},useTime:{}", battle.getId(), Time.nowLong() - startTime);

        NodeOperator operator = NodeOperator.getOperatorByType(mapNode.getBattleFieldNodeType());
        operator.finishBattle(mapNode, battleResult);
        boolean isFinish = false;
        if (mapNode.getBattleFieldNodeType() == BattleFieldNodeType.AlliWarHeadquarters) {
            isFinish = battleResult.isAttackerWin;
        }

        List<TroopInfo> winTroops = new ArrayList<TroopInfo>();
        List<TroopInfo> loseTroops = new ArrayList<TroopInfo>();
        if (!isFinish) {
            List<Long> allUsers = new ArrayList<Long>();
            for (TroopInfo troopInfo : troops) {
                allUsers.add(troopInfo.getUserId());
                troopInfo.setRetreat(false);
                AllianceTroopService.instance.update(troopInfo);
                if (battleResult.retreatUserIds.contains(troopInfo.getUserId())) {
                    AllianceTroopService.instance.withdraw(troopInfo.getUserId());
                } else {
                    boolean isDefencer = battleResult.defenders.contains(troopInfo.getUserId());
                    boolean isLoser = (battleResult.isAttackerWin && isDefencer) || (!battleResult.isAttackerWin && !isDefencer);
                    if (isLoser || troopInfo.getSoldiers().isEmpty()) {
                        AllianceTroopService.instance.loseTroop(troopInfo, mapNode.getId());
                        if (isLoser) {
                            loseTroops.add(troopInfo);
                        }
                    } else {
                        operator.enterNode(mapNode, troopInfo);
                        winTroops.add(troopInfo);
                    }
                }
            }
            LoggerService.debug("processBattle-update troop and army battle:{},useTime:{}", battle.getId(), Time.nowLong() - startTime);

            if (battle.isQuickFight()) {
                RPCSendAlliBattleQuickFightResult.Response resultRes = ViewService.instance.createSendQuickFightBattleResult(battle.getFirstAttackerId(), battleResult.isAttackerWin, mapNode
                        .getNodeId());
                WorldMessageManager.instance.sendResponseMessage(resultRes, mapNode.getAllianceWarId());
            }

            ViewAlliBattleUpdataData data = ViewService.instance.createEndBattleData(battle.getNodeId(), battle, winTroops, loseTroops, allUsers, battleResult.isAttackerWin);
            WorldMessageManager.instance.sendUpdateData(data, mapNode.getAllianceWarId());
            AllianceWarReplayService.instance.createMessage(data, mapNode.getAllianceWarId());
            // 通知gameServer发邮件
            sendReportResultMessage(battleResult.getBattleResultId(), mapNode.getAllianceWarId());
        }

        // 清空attackingTroops
        mapNode.clearAttackingTroops();
        mapNode.update();

        LoggerService.debug("processBattle-finish alliBattle battleId:{},useTime:{}", battle.getId(), (Time.nowLong() - finishStartTime));

        if (!isFinish) {
            // TODO 如果有等待军队,则执行下一场战斗
            startWaitingAttack(mapNode);
        }

        return battleResult;
    }

    public void startWaitingAttack(AllianceWarMapNode mapNode) {
        while (!mapNode.getWaitingAttackMap().isEmpty()) {
            LoggerService.debug("process startWaitingAttack nodeId:{},troops:{},thread:{}", mapNode.getId(), JsonUtils.toString(mapNode.getWaitingAttackMap()), Thread.currentThread().getName());
            Map<Long, Long> troopMap = mapNode.getWaitingAttackMap();
            long troopUser = troopMap.values().iterator().next();
            TroopInfo firstTroopInfo = AllianceTroopService.instance.getTroopInfoByUserId(troopUser);
            if (NodeOperator.isEnemy(mapNode, firstTroopInfo.getUserId())) {
                List<TroopInfo> attackTroops = new ArrayList<TroopInfo>();
                Set<Long> attackTroopUsers = new HashSet<Long>();
                attackTroops.add(firstTroopInfo);
                for (long troopId : troopMap.keySet()) {
                    long userId = troopMap.get(troopId);
                    TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
                    if (NodeOperator.isEnemy(mapNode, troopInfo.getUserId()) && !attackTroopUsers.contains(troopInfo.getUserId())) {
                        attackTroops.add(troopInfo);
                        attackTroopUsers.add(troopInfo.getUserId());
                    }
                }
                startBattle(mapNode, BattleType.allianceWar);
                joinBattle(mapNode, attackTroops);
                LoggerService.debug("process startWaitingAttack-after nodeId:{},troops:{},attackTroops:{}", mapNode.getId(), JsonUtils.toString(mapNode.getWaitingAttackMap()), attackTroops.size());

                break;
            } else {
                AllianceTroopService.instance.arriveNode(firstTroopInfo);
            }
        }
    }

    // reportResultIds的对应serverId,List<ResultId>
    private void sendReportResultMessage(long resultId, long warId) {
        AlliBattleReportResult result = AllianceWarBattleResultService.instance.getAlliBattleReportResult(resultId);
        Map<Integer, List<Long>> serverUserMap = result.getServerUserMap();

        String attackerMapStr = null;
        String defenderMapStr = null;

        List<Integer> serverIds = result.getServerIds();
        for (Integer serverId : serverIds) {
            RPCCreateCrossWarResultMail.Response response = new RPCCreateCrossWarResultMail.Response();
            response.idList = Lists.newArrayList(resultId);

            response.idServerMap.put(result.getId(), new ArrayList<Integer>(serverIds));
            response.idUserMap = new HashMap<Integer, List<Long>>(serverUserMap);

            response.success = true;
            response.playBackId = result.getPlayBackId();
            response.attack = result.isAttack();
            response.nodeId = result.getNodeId();
            response.win = result.isWin();
            response.endTime = result.getEndTime();

            if (StringUtil.isNullOrTrimEmpty(attackerMapStr)) {
                attackerMapStr = result.getAttackerMapStr();
            }
            if (StringUtil.isNullOrTrimEmpty(defenderMapStr)) {
                defenderMapStr = result.getDefenderMapStr();
            }
            response.attackerMapStr = attackerMapStr;
            response.defenderMapStr = defenderMapStr;
            response.quickFight = result.isQuickFight();

            WorldMessage message = new WorldMessage(response, warId);
            message.setServerId(serverId);
            WorldMessageManager.instance.send(message);
        }
    }

    public RPCBattleFight.Response fight(BattleData battleData, int fightTime) {
        try {
            RPCBattleFight.Request request = new RPCBattleFight.Request();
            request.battleData = battleData;
            request.fightTime = fightTime;
            String fileName = "battle_request/battle" + battleData.id + "." + Time.nowLong() + ".request";
            GameUtility.saveMessageBase(request, fileName);
            long time = Time.nowLong();
            RPCBattleFight.Response response = AllianceWarSystemConfigService.instance.isOpenJavaBattleEngine()
                    ? JavaBattleEngineWrapper.processFightRequest(request) : engineWrapper.processFightRequest(request);
            LoggerService.debug("fight request duration: {},battleId:{} ,battleRequestFile:{}", (Time.nowLong() - time), battleData.id, fileName);
            RequestContext.addBattleCost(Time.nowLong() - time);
            return response;
        } catch (Throwable e) {
            RuntimeException exception = new RuntimeException(e);
            throw exception;
        }
    }

    private boolean checkQuickFight(NodeBattle battle, List<BattleTroopData> troopDataList) {
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getReadNode(battle.getNodeId());
        long attackerPower = 0;
        long defencerPower = 0;
        int attackerCount = 0;
        int defencerCount = 0;
        for (BattleTroopData troopData : troopDataList) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(troopData.userId);
            if (troopData.arriveTime <= battle.getStartTime()) {
                int power = WarriorConfManager.getInstance().getWarriorPower(troopInfo.getSoldiers());
                if (NodeOperator.isEnemy(mapNode, troopInfo.getUserId())) {
                    attackerCount++;
                    attackerPower += power;
                } else {
                    defencerCount++;
                    defencerPower += power;
                }
            }
        }
        boolean quicklyFight = attackerPower > defencerPower * ConstantConfig.quick_fight_power_rate || defencerPower > attackerPower * ConstantConfig.quick_fight_power_rate;
        if (quicklyFight) {
            LoggerService.debug("quickly battle:{} attackPower:{},defencePower:{},attackerCount:{},defencerCount:{}", battle.getId(), attackerPower, defencerPower, attackerCount, defencerCount);
        }
        return quicklyFight;
    }

    public RPCWatchAlliBattle.Response watchBattle(CrossUser user, AllianceWarMapNode mapNode) {
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(mapNode.getBattleId());
        if (battle == null) {
            if (mapNode.isInBattle()) {
                mapNode = AllianceWarMapNodeManager.instance.getWriteNode(mapNode.getId());
                if (mapNode.isInBattle()) {
                    mapNode.setInBattle(false);
                    mapNode.update();
                }
            }
            return null;
        }

        AllianceWarBattleWatcher watcher = AllianceWarBattleWatcherManager.instance.getBattleWatcherWrite(battle.getId());
        if (watcher == null) {
            LoggerService.debug("watchBattle error no watchers nodeId:{},battleId{}", mapNode.getId(), mapNode.getBattleId());
            return null;
        }
        watcher.addWatcher(user.getId());
        watcher.update();

        NodeOperator nodeOpt = NodeOperator.getOperatorByType(mapNode.getBattleFieldNodeType());
        RPCWatchAlliBattle.Response ret = WorldNodeBattleManager.instance.getWatchBattleCache(battle.getId());
        if (ret == null || Time.nowInt() - ret.createTime > 2) {
            ret = new RPCWatchAlliBattle.Response();
            ret.battleData = battle.getCurrentBattleData().copy();
            ret.battleData.marchingTroops = nodeOpt.getArmyDataList(mapNode);
            ret.battleData.retreatUsers = new ArrayList<BattleRetreatUser>();
            for (BattleRetreatUser retreatedUser : battle.getRetreatUsers()) {
                if (!ret.battleData.retreatedUserSoldiers.containsKey(retreatedUser.userId)) {
                    ret.battleData.retreatUsers.add(retreatedUser);
                }
            }

            ret.battleData.users = nodeOpt.getBattleUserList(mapNode, battle);
            ret.battleData.skipFrame = (int) (((Time.nowLong() - battle.getStartTime()) / ConstantConfig.battle_frame_time) - battle.getCurrentBattleData().snapData.frameCount);

            List<BattleTroopData> allTroopData = new ArrayList<BattleTroopData>();
            allTroopData.addAll(ret.battleData.joinedTroopDataList);
            allTroopData.addAll(ret.battleData.marchingTroops);
            
            ret.battleData.attacker = battle.getFirstAttackerId();
            ret.battleData.defender = battle.getFirstDefenderId();
            TroopInfo firstAttackTroop = AllianceTroopService.instance.getTroopInfoByUserId(battle.getFirstAttackerId());
            if (firstAttackTroop != null) {
                ret.battleData.alliBattleFirstAttackNodeId = firstAttackTroop.getFromConfNodeIndex();
            }
            ret.createTime = Time.nowInt();
            
            ret.battleData.marchingTroops = allTroopData;
            try {
                ret.setCacheBytes(MyMessagePack.getInstance().write(ret));
            } catch (Exception e) {
                e.printStackTrace();
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            WorldNodeBattleManager.instance.setWatchBattleCache(battle.getId(), ret);
        } else {
            LoggerService.debug("reuse watchbattle cache {} {} cachedTime:{}", battle.getId(), user.getId(), ret.createTime);
        }

        return ret;
    }

    public RPCWithdrawAlliBattle.Response startRetreatBattle(NodeBattle battle, long userId) {
        for (BattleRetreatUser retreatUser : battle.getRetreatUsers()) {
            if (retreatUser.userId == userId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }

        WorldWarUser warUser = CacheService.instance.getUser(userId);
        BattleRetreatUser retreatUser = new BattleRetreatUser();
        retreatUser.time = Time.nowLong() + ConstantConfig.battle_retreat_time * Time.Second;
        retreatUser.frame = (int) ((retreatUser.time - battle.getStartTime()) / ConstantConfig.battle_frame_time);
        retreatUser.userId = userId;
        retreatUser.armySourceId = warUser.getAllianceId();
        battle.addRetreatUser(retreatUser);
        battle.update();
        LoggerService.debug("battleRetreat battleId:{},user:{},frame:{},time:{}", battle.getId(), userId, retreatUser.frame, retreatUser.time);
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getReadNode(battle.getNodeId());
        ScheduleEventManager.instance.submit(new RetreatBattleFightEvent(battle.getId(), mapNode.getId(), retreatUser.time));

        RPCWithdrawAlliBattle.Response response = ViewService.instance.createWithdrawAlliBattle(retreatUser, mapNode);

        AllianceWarBattleWatcher watcher = AllianceWarBattleWatcherManager.instance.getBattleWatcherWrite(battle.getId());
        List<Long> watchers = new ArrayList<Long>();
        if (watcher != null) {
            watchers = new ArrayList<Long>(watcher.getWatcherIds());
        }
        watchers.remove(userId);
        WorldMessage message = new WorldMessage(response, mapNode.getAllianceWarId());
        message.setWatchers(watchers);
        LoggerService.debug("retreat battleId:{},response:{}", battle.getId(), response);
        WorldMessageManager.instance.send(message);
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
        troop.setRetreat(true);
        AllianceTroopService.instance.update(troop);

        return response;
    }

    // 如果玩家处于battle状态,返回战斗id
    public long getCurrentBattleId(long userId) {
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
        if (troop != null && troop.getStatus() == TroopStatus.battle) {
            // nodeId正确性 确认
            long nodeId = troop.getToNodeId();
            AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getReadNode(nodeId);
            if (mapNode.isInBattle() && mapNode.hasTroopUser(userId)) {
                return mapNode.getBattleId();
            }
        }
        return 0;
    }

    public void checkFailedBattle(long battleId, long nodeId, int finishCounter) {
        AllianceWarMapNodeManager.instance.lockNodes(nodeId);
        // 如果战斗没有在failedBattle中处理
        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getReadNode(nodeId);
        long now = Time.nowLong();
        if (node == null) {
            return;
        }

        if (node.isInBattle() && node.getBattleId() == battleId) {
            NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(battleId);
            if (battle != null && (now - battle.getFinishTime()) >= 25 * Time.Second) {
                if (battle.getFinishCounter() == finishCounter) {
                    forceFailedBattle(nodeId, battleId);
                }
            }

        }
    }

    // 出现异常的最后一次机会
    private void forceFailedBattle(long nodeId, long battleId) {
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(battleId);
        if (battle != null) {
            WorldNodeBattleManager.instance.submitDeleteBattle(battle);
            LoggerService.debug("forceFailedBattle trigger nodeId:{},battleId:{},finishTime:{}", nodeId, battleId, battle.getFinishTime());
        } else {
            LoggerService.debug("forceFailedBattle trigger nodeId:{},battleId:{} battle is null", nodeId, battleId);
        }

        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getWriteNode(nodeId);
        // 找到节点的所有的军队,defence驻防,其余的都回家
        List<Long> allFightingUser = new ArrayList<Long>();
        allFightingUser.addAll(mapNode.getDefendTroops().values());
        allFightingUser.addAll(mapNode.getAttackTroops());
        allFightingUser.addAll(mapNode.getWaitingAttackMap().values());

        mapNode.setInBattle(false);
        mapNode.clearAttackingTroops();
        mapNode.clearDefenceTroops();
        mapNode.update();

        List<Long> lockNodeList = new ArrayList<Long>();
        Set<Long> allUsers = new HashSet<Long>();
        Map<Long, Long> troops = new HashMap<Long, Long>(mapNode.getMarchingTroops());
        for (long userId : troops.keySet()) {
            TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            long homeNodeId = AllianceTroopService.instance.getHeadQuarterNode(userId);
            long toNode = troop.getToNodeId();
            lockNodeList.add(homeNodeId);
            lockNodeList.add(toNode);
            allUsers.add(userId);
        }

        for (long userId : allFightingUser) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            long homeNodeId = AllianceTroopService.instance.getHeadQuarterNode(userId);
            lockNodeList.add(homeNodeId);
            lockNodeList.add(troopInfo.getToNodeId());
        }
        allUsers.addAll(allFightingUser);

        AllianceWarMapNodeManager.instance.lockNodes(lockNodeList.toArray(new Long[0]));
        LoggerService.debug("forceFailedBattle node:{},battleId:{},attackingTroops:{},marchings:{},defencers:{}", nodeId, battleId, JsonUtils.toString(mapNode.getAttackTroops()), JsonUtils
                .toString(mapNode.getMarchingTroops()), JsonUtils.toString(mapNode.getDefendTroops()));

        // 出现这种异常,将所有的玩家都飞回大本营
        for (Long userId : allUsers) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            long homeNodeId = AllianceTroopService.instance.getHeadQuarterNode(userId);
            long toNode = troopInfo.getToNodeId();

            AllianceWarMapNode currentToNode = AllianceWarMapNodeManager.instance.getWriteNode(toNode);
            NodeOperator.getOperatorByType(currentToNode.getBattleFieldNodeType()).withdraw(currentToNode, troopInfo);
            LoggerService.debug("user:{} force go home from:{}", userId, toNode);
            AllianceTroopService.instance.startMarch(troopInfo, toNode, homeNodeId, MarchType.goHome);
        }

        if (battle != null) {
            ViewAlliBattleUpdataData data = ViewService.instance.createEndBattleData(battle.getNodeId(), battle, new ArrayList<TroopInfo>(), new ArrayList<TroopInfo>(), allFightingUser, false);
            WorldMessageManager.instance.sendUpdateData(data, mapNode.getAllianceWarId());
            AllianceWarReplayService.instance.createMessage(data, mapNode.getAllianceWarId());
        }

    }
}
