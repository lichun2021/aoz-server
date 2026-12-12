package com.camelgames.survialwarserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalTaskStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMonsterConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeLevelConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWAirdropBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetDefenceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWHospitalHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryAlliRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWRewardStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSmallMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSpy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncBattleField;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUnsyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUseItemSyncChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNpcTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapNode;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAirdrop;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagTask;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarInspire;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWEnterData;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.bean.SurvivalWarFighter;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeMonster;
import com.camelgames.survialwarserver.bean.SurvivalWarTitan;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.rpc.SurvivalCommonResponse;
import com.camelgames.survialwarserver.schedule.SurvivalFinishTreatmentEvent;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEventManager;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalArmyService;
import com.camelgames.survialwarserver.service.SurvivalBuffService;
import com.camelgames.survialwarserver.service.SurvivalFighterService;
import com.camelgames.survialwarserver.service.SurvivalHospitalManager;
import com.camelgames.survialwarserver.service.SurvivalLadderService;
import com.camelgames.survialwarserver.service.SurvivalNodeService;
import com.camelgames.survialwarserver.service.SurvivalRewardService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalSkillService;
import com.camelgames.survialwarserver.service.SurvivalTitanService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.service.SurvivalWarFlagService;
import com.camelgames.survialwarserver.service.SurvivalWarMapService;
import com.camelgames.survialwarserver.service.SurvivalWarReplayService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.camelgames.survialwarserver.service.items.SpeedUpMarchItemProcessor;
import com.camelgames.survialwarserver.world.SurvivalAllianceBattleManager;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.SurvivalTowerManager;
import com.camelgames.survialwarserver.world.WorldServerManager;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalBattleManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMapManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RPCAnnotation
public class SurvivalMapHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        response.gameServerId = ConstantConfig.server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.getInstance().setOnline(request.fromServerId, context.getIoSession());
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWSmallMap.Response smallMap(RequestContext context, RPCSWSmallMap.Request request) {
        RPCSWSmallMap.Response resp = new RPCSWSmallMap.Response();
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(request.userId);
        resp.mapData = SurvivalViewService.instance.createSmallMapData(user.getId(), user.getJoinWarId());
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWSyncMapData.Response swSyncMapData(RequestContext context, RPCSWSyncMapData.Request request) {
        RPCSWSyncMapData.Response resp = new RPCSWSyncMapData.Response();
//        int x = Math.max(Math.min(WorldSurvivalMapManager.instance.getMapWidth() - 1, request.x), 0);
//        int y = Math.max(Math.min(WorldSurvivalMapManager.instance.getMapHeight() - 1, request.y), 0);

//        if (request.enterData != null) { // login操作处理
//            ViewSurvivalWarEnterData enterData = request.enterData;
//
//            long userId = enterData.userId;
//            SurvivalService.instance.updateAlliUserData(enterData.viewAlli, enterData.viewUser, enterData.viewChief, enterData.allianceMemberIdList);
//            SurvivalCityNodeService.instance.processLogin(enterData);
//            SurvivalTroopService.instance.processLogin(userId);
//            WorldSurvivalMapManager.instance.processLogin(userId);
//            SurvivalBuffService.instance.processLogin(userId);
//            resp.userData = SurvivalArmyService.instance.createViewSurvivalWarUserData(userId, true);
//            resp.userId = userId;
//            resp.troops = SurvivalViewService.instance.createAllTroopView(userId, enterData.warId);
//            resp.rallyTroops = SurvivalViewService.instance.createAllRallyTroopView(userId);
//            resp.battleOptimizeTip = SurvivalBatchBattleOptimizeEvent.getTip(userId);
//            resp.watcher = SurvivalTowerManager.instance.getWatchTroops(userId);
//            long cityNode = SurvivalCityNodeService.instance.getCityNode(userId);
//            if (cityNode != -1) {
//                resp.x = SurvivalMapNode.idToX(cityNode);
//                resp.y = SurvivalMapNode.idToY(cityNode);
//            }
//            resp.warId = enterData.warId;
//        }

        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(request.userId);
        int nodeId = request.nodeId;
        if (request.relogin != null && request.relogin == true) {
            if (user != null) {
                nodeId = (int) user.getViewportNodeId();
            }
        }
        ViewSWMapData mapData = SurvivalViewService.instance.createViewportMapData(user.getId(), nodeId, user.getJoinWarId());
        resp.mapData = mapData;
        if ((request.relogin != null && request.relogin) || (request.additive != null && request.additive)) {
            resp.mapData.additive = true;
        }

        if (user != null) {
            WorldSurvivalMapManager.instance.changeUserViewport(user.getId(), nodeId, user.getJoinWarId());
        }
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void rwUnSyncMapData(RequestContext context, RPCSWUnsyncMapData.Request request) {
        WorldSurvivalMapManager.instance.clearUserViewPort(request.userId, request.warId);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWJoin.Response survivalWarJoin(RequestContext context, RPCSWJoin.Request request) {
        long userId = request.userId;
        SurvivalService.instance.updateAlliUserData(request.enterData);
        SurvivalWar war = SurvivalService.instance.findSurvivalWar(request.enterData.warId);
        SurvivalWarFlagService.instance.checkFlag(war.getId(), userId, request.enterData.viewAlli,war.getActivityId());
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(request.userId);
        SurvivalArmyService.instance.joinWar(request.enterData, user);
        SurvivalWarFlagService.instance.checkFlagTask(war, user);
        SurvivalAct act = SurvivalService.instance.findSurvivalAct(war.getActivityId());

        //创建userLadder
        SurvivalWarUserLadder ladder = SurvivalLadderService.instance.findUserLadder(userId, war.getActivityId());
        if (ladder == null) {
            ladder = new SurvivalWarUserLadder();
            ladder.setUserId(userId);
            ladder.setActivityId(war.getActivityId());
            ladder.setAllianceId(user.getAllianceId());
            ladder.setServerId(user.getServerId());
            ladder.setSeasonIdx(act.getSeason());
            SurvivalLadderService.instance.createUserLadder(ladder);
        }
        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(war.getId());
        long alliNodeId = worldSurvivalWar.getAllianceBaseNodeId(user.getAllianceId());
        List<SurvivalWarAirdrop> survivalWarAirdrops = SurvivalService.instance.getAirdrops(userId, war.getId());
        if (survivalWarAirdrops.isEmpty()) {
            survivalWarAirdrops = SurvivalService.instance.initAirDrops(userId, war.getId(), request.enterData.battleEffects);
        }
        SurvivalWarReplayService.instance.logInitUser(war.getId(), userId);

        RPCSWJoin.Response resp = new RPCSWJoin.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warId = war.getId();
        resp.survivalAlliNodeId = alliNodeId;
        resp.userData = SurvivalArmyService.instance.createViewSWUserData(userId);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWEnterWildMap.Response survivalWarEnterWildMap(RequestContext context, RPCSWEnterWildMap.Request request) {
        return getSurvivalWarEnterWildMapResp(request.enterData);
    }

    private RPCSWEnterWildMap.Response getSurvivalWarEnterWildMapResp(ViewSWEnterData enterData) {
        long userId = enterData.userId;
        SurvivalService.instance.updateAlliUserData(enterData);
        SurvivalTroopService.instance.processLogin(userId);
        WorldSurvivalMapManager.instance.processLogin(userId);
        RPCSWEnterWildMap.Response resp = new RPCSWEnterWildMap.Response();
        resp.userData = SurvivalArmyService.instance.createViewSWUserData(userId);
        resp.userId = userId;
        resp.troops = SurvivalViewService.instance.createAllTroopView(userId, enterData.warId);
        resp.watcher = SurvivalTowerManager.instance.getWatchTroops(userId);
        resp.allianceBattles = SurvivalAllianceBattleManager.getInstance(enterData.warId).createAllianceBattleViewList(userId);
        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(enterData.warId);
        SurvivalUserInfo survivalWarUser = SurvivalService.instance.findSurvivalUser(userId);
        long alliNodeId = worldSurvivalWar.getAllianceBaseNodeId(survivalWarUser.getAllianceId());
        resp.alliNodeId = alliNodeId;
        resp.warId = enterData.warId;
        resp.startTime = worldSurvivalWar.getStartTime();
        resp.endTime = worldSurvivalWar.getEndTime();
        List<Long> allianceIds = worldSurvivalWar.getAlliIds();
        for (Long allianceId : allianceIds) {
            WorldSurvivalAlliance worldSurvivalAlliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(allianceId);
            ViewAlliance viewAlliance = SurvivalViewService.instance.createAllianceSimplestView(worldSurvivalAlliance);
            resp.alliances.add(viewAlliance);
            resp.allianceCityInfos.add(allianceId);
            resp.allianceCityInfos.add((long) worldSurvivalAlliance.getMainCityLevel());
            resp.allianceCityInfos.add((long) worldSurvivalAlliance.getCitySkinEffect());
            SurvivalWarFlagAlli flagAlli = SurvivalWarFlagService.instance.findFlagAlli(allianceId, enterData.warId);
            if (flagAlli != null) {
                resp.allianceTeeriScores.add(flagAlli.getAllianceId());
                resp.allianceTeeriScores.add(flagAlli.getTotalTerrScore());
            } else {
                LoggerService.error("flagAlli is null allianceId:{},warId:{}", allianceId, enterData.warId);
            }

        }
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        resp.mapData = SurvivalViewService.instance.createSmallMapData(user.getId(), user.getJoinWarId(), false);
        WorldSurvivalUserManager.getInstance().refreshUser(userId);
        resp.success = true;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWStartMarch.Response swStartMarch(RequestContext context, RPCSWStartMarch.Request request) {
        List<Integer> itemGids = request.itemGids;
        MarchType marchType = IdEnum.get(MarchType.class, request.cate);
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(request.userId);
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(request.userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d not join war", request.userId);
        long toNodeId = request.toNodeId;
        SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(request.userId, request.warId);
        SurvivalMapNodeManager.getInstance(request.warId).lockNode(user.getId());
        List<Integer> list = request.soldiers;
        Long fighterId = request.fighterId;
        int power = request.power;
        int troopPowerLimit = request.maxSoliderNum == null ? 0 : request.maxSoliderNum;
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(request.warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "SurvivalMapHandler worldSurvivalWar null warId {}", request.warId);
        SurvivalTroopService.instance.checkTroopSoldierCountLimit(user.getId(), list, troopPowerLimit);
        SurvivalTroopService.instance.checkTroopQueue(user);//判断队列数
        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(army.getWarId()).getMapNodeRead(toNodeId);
        SurvivalTroopService.instance.checkCanOccupy(toNode, user);
        SurvivalWar warInfo = SurvivalService.instance.findSurvivalWar(request.warId);
        Assertion.notNull(warInfo, RPCErrorType.ErrorDataError, "warInfo is null war: %d ", request.warId);
        int curStageOpenNodeLv = warInfo.getStageOpenNodelv();
        Assertion.isTrue(toNode.getLevel() <= curStageOpenNodeLv, RPCErrorType.ErrorDataError, "node not open war %d stage: %d nodelv %d", request.warId, curStageOpenNodeLv, toNode.getLevel());

        switch (marchType) {
            case attack:
                SurvivalTroopService.instance.startAttackMarch(user, list, fighterId, toNodeId, request.marchSpeed, request.marchPveRate, power, troopPowerLimit, itemGids);
                break;
            case reinforce:
                SurvivalTroopService.instance.startReinforceMartch(user, list, fighterId, toNodeId, request.marchSpeed, request.marchPveRate, power, troopPowerLimit, itemGids);
                break;
            default:
                break;
        }

        RPCSWStartMarch.Response resp = new RPCSWStartMarch.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWSpy.Response survivalWarSpy(RequestContext context, RPCSWSpy.Request request) {
        long userId = request.userId;
        long nodeId = request.nodeId;
        long warId = request.warId;
        long allianceId = request.alliId;

        RPCSWSpy.Response resp = new RPCSWSpy.Response();
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
        Assertion.notNull(node, RPCErrorType.ErrorDataError, "node is null war: %d ,node : %d", request.warId, request.nodeId);
        SurvivalWar war = SurvivalService.instance.findSurvivalWar(warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "war is null war: %d ", request.warId);
        int curStageOpenNodeLv = war.getStageOpenNodelv();
        Assertion.isTrue(node.getLevel() <= curStageOpenNodeLv, RPCErrorType.ErrorDataError, "node not open war %d stage: %d nodelv %d", warId, curStageOpenNodeLv, node.getLevel());

        long now = Time.nowLong();

        Assertion.isTrue(!node.isSpyActive(allianceId), RPCErrorType.ErrorDataError, "spy is active war %d allianceId: %d node %d", warId, allianceId, node.getId());

        SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        Map<Long, Long> spyAlliancesMap = node.getSpyAlliances();
        spyAlliancesMap.put(allianceId, now + constantConf.getInvestigateTime() * Time.Second);
        node.setSpyAlliances(spyAlliancesMap);
        node.update();
        node.unSync();
        ViewSWMapNode viewSWMapNode = SurvivalViewService.instance.createMapNodeView(userId, node);
        resp.node = viewSWMapNode;
        resp.innerReq = request;
        resp.userId = userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWAirdropBuy.Response swAirdropBuy(RequestContext context, RPCSWAirdropBuy.Request request) {
        long userId = request.userId;
        long warId = request.warId;
        int gid = request.gid;
        int level = request.level;
        int idx = request.idx;

        SurvivalWarAirdrop airdrop = SurvivalService.instance.getAirdrop(userId, warId, gid, level, idx);
        Assertion.notNull(airdrop, RPCErrorType.ErrorDataError, "swAirdropBuy airdrop is null user: %d,warId: %d,gid:%d,level:%d,idx:%d", userId, warId, gid, level, idx);
        Assertion.isTrue(airdrop.getStatus() == 0, RPCErrorType.ErrorDataError, "swAirdropBuy airdrop already buy user: %d,warId: %d,gid:%d,level:%d,idx:%d", userId, warId, gid, level, idx);

        List<Integer> effect = airdrop.getEffect();
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        army.addAllSoldiers(GameUtility.convertIntListToMap(effect));
        army.addSoldiers(GameUtility.convertIntListToMap(effect));
        airdrop.setStatus(1);
        SurvivalService.instance.updateAirdrop(airdrop);
        
        if(airdrop.getPrice() > 0) {
        	 SurvivalWarConstantConf conf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        	 SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(userId, warId);
        	 int score = conf.getAirdropPoints() * airdrop.getPrice();
             flagUser.addAirdropScore(score);
             SurvivalWarFlagService.instance.update(flagUser);
             WorldSurvivalWarManager.getInstance().refreshUserScore(flagUser);
             WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
             SurvivalWarFlagService.instance.changeTaskScore(userId, score, war);
        }

        SurvivalArmyService.instance.update(army);

        RPCSWAirdropBuy.Response response = new RPCSWAirdropBuy.Response();
        response.innerReq = request;
        response.airdrop = airdrop.toView();

        return response;
    }

    @RPCMethodAnnotation
    public RPCSWInspire.Response inspire(RequestContext context, RPCSWInspire.Request request) {
        RPCSWInspire.Response resp = new RPCSWInspire.Response();
        long userId = request.userId;
        long actId = request.actId;
        long allianceId = request.allianceId;
        long warId = request.warId;
        int coin = request.coin;
        SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(userId);
        SurvivalWarInspire inspire = SurvivalService.instance.findSurvivalWarInspire(warId, allianceId);
        Assertion.notNull(inspire, RPCErrorType.ErrorDataError, "inspire not init");
        int now = Time.nowInt();
        Assertion.isTrue(SurvivalWarConfManager.getInstance().canInspire(inspire.getInspireCount()), RPCErrorType.ErrorDataError, "inspire max count");
        int cost = SurvivalWarConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        int honor = SurvivalWarConfManager.getInstance().getInspireHonor(inspire.getInspireCount());
        Assertion.isTrue(coin >= cost, RPCErrorType.ErrorNotEnoughMojo, "actId %d allianceId %d userId %d honor %d cost %d", actId, allianceId, userId, coin, cost);
        inspire.setLastInspireTime(now);
        inspire.setInspireCount(inspire.getInspireCount() + 1);
        String logString = inspire.getUserInspireLog();
        logString += userInfo.getName() + ",";
        logString += cost + ",";
        inspire.setUserInspireLog(logString);
        SurvivalService.instance.update(inspire);

        SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(userId, warId);
        flagUser.addInspireScore(honor);
        SurvivalWarFlagService.instance.update(flagUser);
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
        SurvivalWarFlagService.instance.changeTaskScore(userId, honor, war);
        WorldSurvivalWarManager.getInstance().refreshUserScore(flagUser);
        List<SurvivalWarFlagUser> alliFlagUsers = SurvivalWarFlagService.instance.findAlliFlagUsers(warId, allianceId);
        for (SurvivalWarFlagUser member : alliFlagUsers) {
            WorldSurvivalUserManager.getInstance().refreshUser(member.getUserId());
        }
        resp.innerReq = request;
        resp.pay = cost;
        resp.honor = honor;
        resp.count = inspire.getInspireCount();
        resp.userInspireLog = inspire.getUserInspireLog();
        resp.addTroopLimit = SurvivalWarConfManager.getInstance().getInspireValue(inspire.getInspireCount(), TechEffectType.troopSoldierExtraLimit.id());
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWUseItem.Response useItem(RequestContext context, RPCSWUseItem.Request request) {
        RPCSWUseItem.Response resp = new RPCSWUseItem.Response();
        long userId = request.userId;
        long warId = request.survivalWarId;
        int gid = request.gid;
        int level = request.level;
        int count = request.count;
        SurvivalWar war = SurvivalService.instance.findSurvivalWar(warId);
        SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(request.userId, warId);
        Assertion.isTrue(count <= 1000, RPCErrorType.ErrorDataError, "user %d buy item %d count over limit", userId, gid);
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorDataError, "user %d war is null or not in fight stage", userId);
        SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
        GlobalType gt = GlobalType.get(gid);
        switch (gt) {
            case itemMarchSpeepUp: {
                long troopId = Long.parseLong(request.extData);
                SpeedUpMarchItemProcessor.speedUpMarch(warId, troopId, gid, level);
                break;
            }
            case itemRecall: {
                long troopId = Long.parseLong(request.extData);
                SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
                if (troopInfo == null) {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
                SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(troopInfo.getToNodeId());

                if (troopInfo.getStatus() == TroopStatus.stay) {
                    Assertion.isFalse(toNode.isInBattle(), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is in battle", troopInfo.getUserId(), troopInfo.getId());
                    resp.recallMarchTroopAndCostItemOrMojo = false;
                } else {
                    resp.recallMarchTroopAndCostItemOrMojo = true;
                }
                SurvivalTroopService.instance.recallMarch(userId, troopId);
                break;
            }
            case itemSurvivalTroopBack: {//瞬间回城
                Assertion.notNull(request.troopId, RPCErrorType.ErrorDataError, "user %d recall troop is null", userId);
                SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(request.troopId);
                Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "user %d troop %d is null", userId, request.troopId);
                Assertion.isTrue(troopInfo.getStatus() != TroopStatus.battle && troopInfo.getStatus() != TroopStatus.waitingAttack,RPCErrorType.ErrorRecallBattleTroop, "user %d recall troop %d in battle", userId, request.troopId);
                if (troopInfo.getStatus() == TroopStatus.marching || troopInfo.getStatus() == TroopStatus.stay) {
                    if (SurvivalTroopService.instance.isWithdraw(troopInfo)) {
                        SurvivalTroopService.instance.speedUpTroop(troopInfo, 2000, 2000);
                    } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.reinforce) {
                        SurvivalTroopService.instance.sendBackMarch(troopInfo.getUserId(), troopInfo.getId(), ServerEnums.MarchTimeType.Second_3);
                    } else {
                        SurvivalTroopService.instance.withdraw(troopInfo, ServerEnums.MarchTimeType.Now);
                    }
                    
        			flagUser.addItemScore(itemConf.getAddPoints());
                    SurvivalWarFlagService.instance.update(flagUser);
                    WorldSurvivalWarManager.getInstance().refreshUserScore(flagUser);
                    WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(warId);
                    SurvivalWarFlagService.instance.changeTaskScore(userId, itemConf.getAddPoints(), worldSurvivalWar);
                }
                LoggerService.debug("user {} use item quick return troop :{}", userId, request.troopId);
                break;
            }
            case itemSurvivalNodeStrengthen:
            {//地格强化
                Long nodeId = request.targetNodeId;
                SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
                int nodeBuffCount = SurvivalBuffService.instance.findNodeBuffCountByGid(nodeId, warId, gid);
                int limit = itemConf.getEffect().get(1);
                Assertion.isTrue(limit > nodeBuffCount, RPCErrorType.ErrorSWNodeItemUseLimit, "node %d use item limit",  nodeId);
                SurvivalBuffService.instance.useBuff(userId, flagUser.getAllianceId(), nodeId, gid, level);
                flagUser.addItemScore(itemConf.getAddPoints());
                SurvivalWarFlagService.instance.update(flagUser);
                WorldSurvivalWarManager.getInstance().refreshUserScore(flagUser);
                WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(warId);
                SurvivalWarFlagService.instance.changeTaskScore(userId, itemConf.getAddPoints(), worldSurvivalWar);
                node.needSync();
                node.update();
            }
            break;
            case itemSurvivalNodeWeak: {//地格弱化 要给被使用的联盟推送联盟聊天信息
                Long nodeId = request.targetNodeId;
                SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
                int nodeBuffCount = SurvivalBuffService.instance.findNodeBuffCountByGid(nodeId, warId, gid);
                int limit = itemConf.getEffect().get(1);
                Assertion.isTrue(limit > nodeBuffCount, RPCErrorType.ErrorSWNodeItemUseLimit, "node %d use item limit",  nodeId);
                SurvivalBuffService.instance.useBuff(userId, flagUser.getAllianceId(), nodeId, gid, level);
                flagUser.addItemScore(itemConf.getAddPoints());
                SurvivalWarFlagService.instance.update(flagUser);
                WorldSurvivalWarManager.getInstance().refreshUserScore(flagUser);
                WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(warId);
                SurvivalWarFlagService.instance.changeTaskScore(userId, itemConf.getAddPoints(), worldSurvivalWar);
                node.needSync();
                node.update();
                
                if(node.getAllianceId() > 0) {//被占领的地格
                	List<SurvivalWarFlagUser> flagUsers = SurvivalWarFlagService.instance.findAlliFlagUsers(warId, node.getAllianceId());
                	int sendServerId = 0;
                	if(flagUsers.size() > 0) {
                		sendServerId = flagUsers.get(0).getServerId();
                	}
                	if(sendServerId > 0) {
                		RPCSWUseItemSyncChat.Response chatResponse = new RPCSWUseItemSyncChat.Response();
                		chatResponse.allianceId = node.getAllianceId();
                		chatResponse.userId = UserInfo.ADMIN_USER;
                		SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(userId);//道具使用者
                		SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(flagUser.getAllianceId());
                		if(userInfo != null) {
                			chatResponse.fromUserName = userInfo.getName();
                		}
                		if(alliInfo != null) {
                			chatResponse.fromAllianceShortName = alliInfo.getShortName();
                		}
                		chatResponse.warId = String.valueOf(warId);
                		chatResponse.nodeId = String.valueOf(nodeId);
                		chatResponse.score = String.valueOf(itemConf.getAddPoints());
                		
                		SurvivalViewService.instance.fillResponseMessage(chatResponse);
                        WorldSurvivalMessage msg = new WorldSurvivalMessage(sendServerId, chatResponse);
                        WorldSurvivalMessageManager.instance.commitToSend(msg);
                	}
                }
            }
            break;
            default:
                break;
        }
        resp.userId = userId;
        resp.innerReq = request;
        resp.uniqueId = UUID.randomUUID().toString();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWHospitalHarvest.Response swHospitalHarvest(RequestContext context, RPCSWHospitalHarvest.Request request) {
        long userId = request.userId;
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        SurvivalMapNodeManager.getInstance(user.getJoinWarId()).lockNode(user.getId());
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        Assertion.isTrue(!army.isHospitalIdle() && army.getTimeLeft() == 0, RPCErrorType.ErrorDataError, "user %d hospital idle", userId);
        new SurvivalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        RPCSWHospitalHarvest.Response resp = new RPCSWHospitalHarvest.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.userData = SurvivalArmyService.instance.createViewSWUserData(userId);
        return resp;
    }

    private void checkTreatment(long userId, Map<Integer, Integer> treatment, SurvivalWarArmy army) {
        int treatNum = 0;
        treatNum += WarriorConfManager.getInstance().getWarriorPopulation(treatment);
        army.setTreatCur(army.getTreatCur() + treatNum);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWHealHospital.Response swHealHospital(RequestContext context, RPCSWHealHospital.Request request) {
        long userId = request.userId;
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);

        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isTrue(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        Assertion.isTrue(army.enoughWoundedSolider(treatment), RPCErrorType.ErrorDataError, "user %d wounded solider not enough", userId);

        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(army.getWarId());
        checkTreatment(userId, treatment, army);

        army.removeWoundeds(treatment);
        army.setTreatmentMap(treatment);
        army.setFinishTime(request.directComplete ? 0L : request.finishTime * Time.Second);
        SurvivalArmyService.instance.update(army);

        if (request.directComplete) {
            if (request.costs != null && !request.costs.isEmpty()) {
                int currentMojo = request.currentMojo;
                List<Reward> costs = RewardUtil.fromList(request.costs);
                int costMojo = 0;
                for (Reward cost : costs) {
                    if (cost.getId() == GlobalType.freeMojo.getId() || cost.getId() == GlobalType.mojo.getId()) {
                        costMojo += cost.getCount();
                    }
                }
                Assertion.isTrue(currentMojo >= costMojo, RPCErrorType.ErrorNotEnoughMojo, "user %d mojo not enough", userId);
            }
            new SurvivalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            SurvivalScheduleEventManager.instance.submit(new SurvivalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }
        RPCSWHealHospital.Response resp = new RPCSWHealHospital.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.userData = SurvivalArmyService.instance.createViewSWUserData(userId);
        resp.realmTaskSpeedUpTime = request.directComplete ? request.finishTime : 0;
        resp.realmTaskHealSoldier = request.soldiers;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWSpeedUpHospital.Response swSpeedUpHospital(RequestContext context, RPCSWSpeedUpHospital.Request request) {
        long userId = request.userId;
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isFalse(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        List<Reward> cost = Lists.newArrayList();
        int speedUpTime = SurvivalHospitalManager.calcHealSpeedupCost(request.currentMojo, request.currentCounts, army.getTimeLeft(), request.speedUpItems, request.useMojo, cost, userId);
        army.speedUp(speedUpTime * Time.Second);
        SurvivalArmyService.instance.update(army);

        if (army.getTimeLeft() == 0) {
            new SurvivalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            SurvivalScheduleEventManager.instance.submit(new SurvivalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }

        RPCSWSpeedUpHospital.Response resp = new RPCSWSpeedUpHospital.Response();
        resp.innerReq = request;
        resp.userId = userId;
        resp.userData = SurvivalArmyService.instance.createViewSWUserData(userId);
        resp.realCosts = RewardUtil.toList(cost);
        resp.realmTaskSpeedUpTime = speedUpTime;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWQueryAlliRank.Response queryAlliRank(RequestContext context, RPCSWQueryAlliRank.Request request) {
        long alliId = request.allianceId;
        long userId = request.userId;
        long warId = request.warId;
        // WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        // Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d WorldSurvivalUser is null", userId);
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "user %d WorldSurvivalWar is null, war id = ", userId, warId);
        RPCSWQueryAlliRank.Response response = new RPCSWQueryAlliRank.Response();
        response.innerReq = request;
        response.viewRankInfo = SurvivalService.instance.alliRank(war, alliId);
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWQueryUserRank.Response queryUserRank(RequestContext context, RPCSWQueryUserRank.Request request) {
        long userId = request.userId;
        long warId = request.warId;
        // WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        // Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d WorldSurvivalUser is null", userId);
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
        Assertion.notNull(war, RPCErrorType.ErrorActivityEnded, "user %d WorldSurvivalWar is null, war id = ", userId, warId);
        RPCSWQueryUserRank.Response response = new RPCSWQueryUserRank.Response();
        response.innerReq = request;
        response.viewRankInfo = SurvivalService.instance.userRank(war, userId);
        return response;
    }

    @RPCMethodAnnotation()
    public RPCSWRewardStage.Response RPCSurvivalWarRewardStage(RequestContext context, RPCSWRewardStage.Request request) {
        long targetGoal = request.goal;
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(request.userId);
        SurvivalWar war = SurvivalService.instance.findSurvivalWar(request.warId);
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorDataError, "user %d war is null or not in fight stage", user.getId());
        SurvivalWarFlagUser flag = SurvivalWarFlagService.instance.findFlagUser(user.getId(), war.getId());
        Assertion.notNull(flag, RPCErrorType.ErrorDataError, "user %d survival war %d flag error", user.getId(), war.getId());
        SurvivalWarFlagTask task = SurvivalWarFlagService.instance.findTasks(user.getId(), war.getId(), targetGoal);
        Assertion.notNull(task, RPCErrorType.ErrorDataError, "user %d survival war %d goal not exists", user.getId(), war.getId());
        Assertion.isTrue(task.getStatus() == SurvivalTaskStatus.Finish, RPCErrorType.ErrorDataError, "user %d survival war %d goal %d not finished", user.getId(), war.getId(), targetGoal);
        SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(flag.getAllianceId());
        SurvivalWarStageRewardConf conf = SurvivalWarConfManager.getStageRewardConfByScoreAndOpenTime(task.getMax(), alliInfo.getServerOpenTime());
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d survival war %d goal %d conf error", user.getId(), war.getId(), task.getMax());
        task.setStatus(SurvivalTaskStatus.Reward);
        SurvivalWarFlagService.instance.updateTask(task);
        SurvivalRewardService.instance.giveReward(user.getId(), conf.getRewards());
        request.goal = task.getMax();
        RPCSWRewardStage.Response resp = new RPCSWRewardStage.Response();
        resp.userData = SurvivalArmyService.instance.createViewSWUserData(user.getId());
        resp.innerReq = request;
        resp.userId = user.getId();
        resp.survivalCoupons = SurvivalWarFlagService.instance.getCoupons(war.getId(), user.getId());
        resp.taskNum = SurvivalWarFlagService.instance.getTaskNum(war.getId(), user.getId());
        resp.goal = task.getMax();
        resp.cityLvl = task.getCityLvl();
        resp.goals = SurvivalWarFlagService.instance.toViewSurvivalWarGoals(user.getId(), war.getId());
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCUseSkill.Response useSkill(RequestContext context, RPCUseSkill.Request request) {
        SurvivalSkillService.instance.useRecallAllTroop(request.userId, request.survivalWarId);
        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSendBackReinforce.Response useSkill(RequestContext context, RPCSendBackReinforce.Request request) {
        long userId = request.userId;
        long troopId = request.troopId;
        SurvivalTroopService.instance.sendBackMarch(userId, troopId, ServerEnums.MarchTimeType.Calc);
        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();
        msg.reinforce = SurvivalNodeService.instance.getReinforceTroops(userId);
        return msg;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWLeave.Response survialWarLeave(RequestContext context, RPCSWLeave.Request request) {
        long userId = request.userId;

        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d has not join war", userId);

        long warId = army.getWarId();
        army.setLeave(1);
        SurvivalArmyService.instance.update(army);

        Assertion.isTrue(SurvivalService.instance.hasNoTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has troop out city, not allowed to leave", userId);
        WorldSurvivalMapManager.instance.clearUserViewPort(userId, army.getWarId());

        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
//        List<Long> troopIds = Lists.newArrayList();
//        if (user.hasAlliance()) {
//            troopIds = Lists.newArrayList(SurvivalAllianceBattleManager.getInstance(army.getWarId()).getAllianceBattle(user.getAllianceId()).getAllTroopIds().keySet());
//        }
//        List<Long> watcherIds = SurvivalTowerManager.instance.getWatchTroopsIdList(userId);
        SurvivalTowerManager.instance.clear(userId);

        RPCSWLeave.Response resp = new RPCSWLeave.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWGetDefenceInfo.Response swGetDefenceInfo(RequestContext context, RPCSWGetDefenceInfo.Request request) {
        long userId = request.userId;
        long warId = request.warId;
        long nodeId = request.nodeId;
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        Assertion.isTrue(node.getAllianceId() == user.getAllianceId() || node.isSpyActive(user.getAllianceId()), RPCErrorType.ErrorDataError,
                "war %d user %d node %d alliance %d not spy", warId, userId, nodeId, user.getAllianceId());
        RPCSWGetDefenceInfo.Response resp = new RPCSWGetDefenceInfo.Response();
        if (SurvivalService.instance.isAllianceBaseNode(nodeId)) {//联盟基地
            List<SurvivalWarArmy> armies = SurvivalArmyService.instance.getArmyListByAllianceId(node.getAllianceId());
            resp.troops = new ArrayList<>();
            for (SurvivalWarArmy army : armies) {
            	if(army.getLeave() == 1) {
            		continue;
            	}
                ViewTroop view = new ViewTroop();
                view.fromUser = SurvivalViewService.instance.createSimplestUserInfoView(army.getUserId());
                Map<Integer, Integer> soldiers = new HashMap<>(army.getSoldierMap());
                List<SurvivalWarTitan> titans = SurvivalTitanService.instance.getTitans(army.getUserId());
                for (SurvivalWarTitan titan : titans) {
                    if (titan.isTitanIdle()) {
                        soldiers.put(titan.getGid(), 1);
                    }
                }
                List<SurvivalWarFighter> warplanes = SurvivalFighterService.instance.getFighters(army.getUserId());
                for (SurvivalWarFighter warplane : warplanes) {
                    if (warplane.isIdle()) {
                        soldiers.put(warplane.getGid(), soldiers.getOrDefault(warplane.getGid(), 0) + 1);
                    }
                }
                view.soldiers = GameUtility.convertMapToIntList(soldiers);
                resp.troops.add(view);
            }
        } else if (node.isSurvivalMonster()) {
            resp.npcTroops = new ArrayList<>();
            List<SurvivalWarNodeMonster> monsters = SurvivalWarMapService.instance.findMonsters(node.getWarId(), (int) node.getId());
            int idx = 0;
            for (SurvivalWarNodeMonster monster : monsters) {
                SurvivalWarMonsterConfig monsterConfig = ConfigManager.getInstance().getSurvivalWarMonsterConfigMap().get(monster.getGid());
                ViewNpcTroop view = new ViewNpcTroop();
                view.id = warId * 10000 + nodeId * 100 + idx;
                view.name = monsterConfig.getName();
                view.icon = monsterConfig.getIcon();
                view.titanGid = monsterConfig.getTitans();
                view.warplaneGid = monsterConfig.getWarplane();
                view.soldiers = GameUtility.convertMapToIntList(monster.getSoldierMap());
                resp.npcTroops.add(view);
                idx++;
            }
        } else {
            resp.troops = new ArrayList<>();
            Map<Long, Long> troops = new HashMap<Long, Long>(node.getDefendTroops());
            for (long troopId : troops.keySet()) {
                SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
                if (troopInfo != null) {
                    ViewTroop view = new ViewTroop();
                    view.fromUser = SurvivalViewService.instance.createSimplestUserInfoView(troopInfo.getUserId());
                    view.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
                    resp.troops.add(view);
                }
            }
            if (node.getAllianceId() == user.getAllianceId()) {
            	SurvivalWarNodeLevelConfig levelConfig = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(node.getLevel());
                resp.reinforcementLimit = levelConfig.getGarrison();
            }
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWatchBattle.Response watchBattle(RequestContext context, RPCWatchBattle.Request request) {
        long nodeId = request.survivalNodeId;
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(request.survivalWarId).getMapNodeRead(nodeId);
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());

        Assertion.isTrue(mapNode.isInBattle() && battle != null, RPCErrorType.ErrorNodeBattleFinished, "node " + nodeId + " not in battle status");
        Assertion.isTrue(battle.getFinishTime() > Time.nowLong(), RPCErrorType.ErrorDataError, "battle " + mapNode.getBattleId() + " is finished");
        SurvivalBattleService.instance.watchBattle(request.userId, mapNode);

        RPCWatchBattle.Response resp = new RPCWatchBattle.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void unWatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        long nodeId = request.survivalNodeId;
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(request.survivalWarId).getMapNodeRead(nodeId);
        if (mapNode.isInBattle()) {
            SurvivalBattleService.instance.unwatchBattle(request.userId, mapNode.getBattleId());
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSWSyncBattleField.Response syncBattleField(RequestContext context, RPCSWSyncBattleField.Request request) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(request.userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d not join war", request.userId);
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(request.warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "war is null, error war id %d", request.warId);
        ViewRankUserInfo userRank = SurvivalService.instance.userRank(war, request.userId);
        int rankIndex = 0;
        if (userRank != null) {
            rankIndex = userRank.info.commonRankIndex == null ? rankIndex : userRank.info.commonRankIndex;
        }
        ViewSWUpdateUserData userData = new ViewSWUpdateUserData();
        userData.rankIndex = rankIndex;
        RPCSWSyncBattleField.Response response = new RPCSWSyncBattleField.Response();
        response.userData = userData;
        response.innerReq = request;
        return response;
    }
    
    @RPCMethodAnnotation(auth = false)
    public RPCRetreatBattle.Response retreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
    	SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(request.userId, request.surviaWarId);
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(request.surviaWarId).getMapNodeWrite(SurvivalMapNode.getMapNodeByBattleId(request.battleId));
        SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(mapNode.getWarId()).getBattleRead(request.battleId);
        if (!mapNode.isInBattle() || battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (Time.nowLong() > battle.getFinishTime()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        Assertion.isTrue(Time.nowLong() - battle.getStartTime() >= GlobalConf.instance.getRetreatAbleTimeLong(), RPCErrorType.ErrorNotInRetreatAbleTime, "");
        RPCRetreatBattle.Response resp = SurvivalBattleService.instance.startRetreatBattle(battle, mapNode, request.userId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }
    
    @RPCMethodAnnotation(auth = false)
    public RPCSWSyncTroop.Response swSyncTroop(RequestContext context, RPCSWSyncTroop.Request request) {
        if (request.troopIds != null) {
            for (long troopId : request.troopIds) {
                SurvivalWarTroop troop = SurvivalTroopService.instance.getTroopInfo(troopId);
                if (troop != null) {
                    if (troop.getUserId() != request.userId) {
                        continue;
                    }
                    SurvivalCommonResponse.addUpdateView(request.userId, SurvivalViewService.instance.createTroopView(troop));
                } else {
                	SurvivalCommonResponse.addDeleteView(request.userId, ViewTroop.class, troopId);
                }
            }
        }
        RPCSWSyncTroop.Response resp = new RPCSWSyncTroop.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }
}
