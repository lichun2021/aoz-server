package com.camelgames.legendwarserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.LegendWarGoalConf;
import com.camelgames.doomsdayserver.configs.LegendWarGoalConfManger;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.legendwar.bean.LegendAlliInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagTask;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCAddLoginLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWAddSoldiers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWAddWallHp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWRewardTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncCitySkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUnSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarBuff;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.LegendCommonResponse;
import com.camelgames.legendwarserver.rpc.RPCAnnotation;
import com.camelgames.legendwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.schedule.LegendFinishTreatmentEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.service.LegendArmyService;
import com.camelgames.legendwarserver.service.LegendBuffService;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendHospitalManager;
import com.camelgames.legendwarserver.service.LegendRallyService;
import com.camelgames.legendwarserver.service.LegendRewardService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendSkillService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.legendwarserver.service.LegendWarFlagService;
import com.camelgames.legendwarserver.service.LegendWarTaskService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.service.items.SpeedUpMarchItemProcessor;
import com.camelgames.legendwarserver.world.LegendAllianceBattleManager;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendTowerManager;
import com.camelgames.legendwarserver.world.WorldLegendAlliance;
import com.camelgames.legendwarserver.world.WorldLegendAllianceManager;
import com.camelgames.legendwarserver.world.WorldLegendBattleManager;
import com.camelgames.legendwarserver.world.WorldLegendMapManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.legendwarserver.world.WorldServerManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RPCAnnotation
public class LegendMapHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCLWSyncMapData.Response lwSyncMapData(RequestContext context, RPCLWSyncMapData.Request request) {
        RPCLWSyncMapData.Response resp = new RPCLWSyncMapData.Response();
        int x = Math.max(Math.min(WorldLegendMapManager.instance.getMapWidth() - 1, request.x), 0);
        int y = Math.max(Math.min(WorldLegendMapManager.instance.getMapHeight() - 1, request.y), 0);
        long viewportNodeId = LegendMapNode.toId(x, y);

        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(request.userId);
        if (user != null) {
            ViewMapData mapData = LegendViewService.instance.createViewportMapData(viewportNodeId, user.getJoinWarId());
            resp.mapData = mapData;
            WorldLegendMapManager.instance.changeUserViewport(user.getId(), viewportNodeId, user.getJoinWarId());
            if (request.needCastle != null && request.needCastle) {
                LegendMapNode cityNode = LegendMapNodeManager.getInstance(user.getJoinWarId()).getMapNodeRead(user.getCityNodeId());
                ViewMapNode view = LegendViewService.instance.createMapNodeView(cityNode);
                if (view != null)
                    resp.mapData.getNodes().add(view);
            }
        }
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWSyncMapThumbnail.Response lwSyncMapThumbnail(RequestContext context, RPCLWSyncMapThumbnail.Request request) {
        RPCLWSyncMapThumbnail.Response resp = new RPCLWSyncMapThumbnail.Response();
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(request.userId);
        ViewMapData mapData = LegendViewService.instance.createViewportMapThumbnail(user, request.viewIndexes);
        resp.mapData = mapData;
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.getInstance().setOnline(request.fromServerId, context.getIoSession());
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

    @RPCMethodAnnotation
    public RPCTestAny.Response testAny(RequestContext context, RPCTestAny.Request request) {
        String methodName = request.v1;
        if (methodName.equalsIgnoreCase("legendwar")) {
            long warId = Long.parseLong(request.v2.trim());
            LegendWarStatus status = IdEnum.get(LegendWarStatus.class, Integer.parseInt(request.v3.trim()));

            int preview = 60;
            int startTime = 0;
            LegendWar war = LegendService.instance.findLegendWar(warId);
            war.setStatus(status);
            switch (status) {
            case Wait1: // 5分钟后进入战斗1
                startTime = Time.nowInt() + preview;
                break;
            case Fight1: // 5分钟后结束战斗1
                startTime = Time.nowInt() + preview - GlobalConf.instance.getLegendWarFightTime();
                break;
            case Wait2: // 5分钟后进入战斗2
                startTime = Time.nowInt() + preview - (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime());
                break;
            case Fight2:// 5分钟后结束战斗2
                startTime = Time.nowInt() + preview - (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()) - GlobalConf.instance.getLegendWarFightTime();
                break;
            case Wait3:// 5分钟后进入战斗3
                startTime = Time.nowInt() + preview - 2 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime());
                break;
            case Fight3:// 5分钟后结束战斗3
                startTime = Time.nowInt() + preview - 2 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()) - GlobalConf.instance.getLegendWarFightTime();
                break;
            case Wait4:// 5分钟后进入战斗4
                startTime = Time.nowInt() + preview - 3 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime());
                break;
            case Fight4:// 5分钟后结束战斗4
                startTime = Time.nowInt() + preview - 3 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()) - GlobalConf.instance.getLegendWarFightTime();
                break;
            case WaitFinish: // 5分钟后游戏结束
                startTime = Time.nowInt() + preview - 4 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime());
                break;
            case Finish:
            }
            war.setStartTime(startTime);
            war.setEndTime((int) (startTime + Time.Day / Time.Second));
            war.setFight1(startTime);
            war.setFight1End(war.getFight1() + GlobalConf.instance.getLegendWarFightTime());
            war.setFight2(startTime + (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()));
            war.setFight2End(war.getFight2() + GlobalConf.instance.getLegendWarFightTime());
            war.setFight3(startTime + 2 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()));
            war.setFight3End(war.getFight3() + GlobalConf.instance.getLegendWarFightTime());
            war.setFight4(startTime + 3 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()));
            war.setFight4End(war.getFight4() + GlobalConf.instance.getLegendWarFightTime());

            LegendService.instance.updateLegendWar(war);
        }
        return new RPCTestAny.Response();
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWJoin.Response lwJoin(RequestContext context, RPCLWJoin.Request request) {
        long userId = request.userId;
        LegendService.instance.updateAlliUserData(request.enterData);
        LegendWar war = LegendService.instance.findLegendWar(request.enterData.warId);
        LegendUserInfo user = LegendService.instance.findLegendUser(request.userId);
        LegendWarNodeCity city = LegendCityNodeService.instance.joinWar(request.enterData);
        LegendArmyService.instance.enterMap(request.enterData);
        LegendWarTaskService.instance.checkTask(war, user);
        LegendWarFlagService.instance.checkFlag(war, user.getId());
        LegendWarFlagService.instance.changeScore(user.getId(), 0);
        LegendWarFlagUser fu = LegendWarFlagService.instance.findFlagUser(userId, war.getId());
        Assertion.isTrue(fu.getJoinNum() <= 2, RPCErrorType.ErrorEWThreeTimes, "user %d join war %d three times", user.getId(), war.getId());

        RPCLWJoin.Response resp = new RPCLWJoin.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warId = war.getId();
        resp.x = LegendMapNode.idToX(city.getNodeId());
        resp.y = LegendMapNode.idToY(city.getNodeId());
        resp.userData = LegendArmyService.instance.createViewLWUserData(userId);
        resp.commonResponse.getCreate().allianceBattles = LegendAllianceBattleManager.getInstance(war.getId()).createAllianceBattleViewList(userId);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWLeave.Response lwLeave(RequestContext context, RPCLWLeave.Request request) {
        long userId = request.userId;
        Assertion.isTrue(LegendService.instance.hasNoTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has troop out city, not allowed to leave", userId);

        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        Assertion.notNull(city, RPCErrorType.ErrorDataError, "user %d has not join war", userId);
        WorldLegendMapManager.instance.clearUserViewPort(userId, city.getWarId());

        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        List<Long> troopIds = Lists.newArrayList();
        if (user.hasAlliance()) {
            troopIds = Lists.newArrayList(LegendAllianceBattleManager.getInstance(city.getWarId()).getAllianceBattle(user.getAllianceId()).getAllTroopIds().keySet());
        }
        List<Long> watcherIds = LegendTowerManager.instance.getWatchTroopsIdList(userId);
        WorldLegendMapManager.instance.dismissEnemyRally(userId, city.getWarId(), city.getNodeId());
        LegendCityNodeService.instance.leaveWar(userId);
        LegendTowerManager.instance.clear(userId);

        RPCLWLeave.Response resp = new RPCLWLeave.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.clearAlliBattleTroopIds = troopIds;
        resp.clearWatcherTroopIds = watcherIds;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWEnterWildMap.Response lwEnterWildMap(RequestContext context, RPCLWEnterWildMap.Request request) {
        long userId = request.userId;
        LegendService.instance.updateAlliUserData(request.enterData);
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        LegendCityNodeService.instance.processLogin(request.enterData);
        LegendTroopService.instance.processLogin(userId);
        WorldLegendMapManager.instance.processLogin(userId);
        LegendBuffService.instance.processLogin(userId);
        RPCLWEnterWildMap.Response resp = new RPCLWEnterWildMap.Response();
        resp.innerReq = request;
        resp.userData = LegendArmyService.instance.createViewLWUserData(userId);
        resp.userId = userId;
        resp.troops = LegendViewService.instance.createAllTroopView(userId, request.enterData.warId);
        resp.rallyTroops = LegendViewService.instance.createAllRallyTroopView(userId);
        resp.allianceBattles = LegendAllianceBattleManager.getInstance(user.getJoinWarId()).createAllianceBattleViewList(userId);
        resp.watcher = LegendTowerManager.instance.getWatchTroops(userId);
        long cityNode = LegendCityNodeService.instance.getCityNode(userId);
        if (cityNode != -1) {
            resp.x = LegendMapNode.idToX(cityNode);
            resp.y = LegendMapNode.idToY(cityNode);
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWStartMarch.Response lwStartMarch(RequestContext context, RPCLWStartMarch.Request request) {
        MarchType marchType = IdEnum.get(MarchType.class, request.cate);
        LegendUserInfo user = LegendService.instance.findLegendUser(request.userId);
        long destination = LegendMapNode.toId(request.toX, request.toY);
        LegendMapNode targetNode = LegendMapNodeManager.getInstance(request.warId).getMapNodeRead(destination);
        LegendMapNodeManager.getInstance(request.warId).lockUser(user.getId());
        List<Integer> list = request.soldiers;
        Long fighterId = request.fighterGameId;
        int maxSoliderNum = request.maxSoliderNum == null ? 0 : request.maxSoliderNum;
        LegendTroopService.instance.checkTroopSoldierCountLimit(user.getId(), list, request.maxSoliderNum);

        long targetUserId = -1;
        switch (marchType) {
        case attack:
        case spy:
        case rally: {
            LegendMapNode destNode = LegendMapNodeManager.getInstance(request.warId).getMapNodeRead(destination);
            targetUserId = destNode.getUserId();
        }
            break;
        case joinRally: {
            LegendWarTroop leaderTroop = LegendTroopService.instance.getTroopInfo(request.rallyLeaderTroopId);
            if (leaderTroop != null) {
                LegendMapNode destNode = LegendMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(leaderTroop.getRallyNodeId());
                targetUserId = destNode.getUserId();
            }
        }
            break;
        default:
            break;
        }
        if (targetUserId > 0) {
            LegendUserInfo targetUser = LegendService.instance.findLegendUser(targetUserId);
            Assertion.isTrue(targetUser.getServerId() != user.getServerId(), RPCErrorType.ErrorLegendWarSameRelam, "user %d target user %d is the same relam", user.getId(), targetUser.getId());
        }
        switch (marchType) {
        case attack:
            LegendTroopService.instance.startAttackMarch(user, list, fighterId, destination, request.marchSpeed, request.marchPveRate, request.power, maxSoliderNum);
            break;
        case reinforce:
            LegendTroopService.instance.startReinforceMartch(user, list, fighterId, destination, request.marchSpeed, request.marchPveRate, request.power, maxSoliderNum);
            break;
        case spy:
            LegendTroopService.instance.startSpyMartch(user, destination, request.marchSpeed, request.marchPveRate, request.power, maxSoliderNum);
            break;
        case rally:
            LegendRallyService.instance.startRally(user, list, fighterId, destination, request.rallyDuration, request.marchSpeed, request.marchPveRate, request.power, maxSoliderNum);
            break;
        case joinRally:
            LegendRallyService.instance.startJoinRallyMarch(user, list, fighterId, destination, request.rallyLeaderTroopId, request.marchSpeed, request.marchPveRate, request.power, maxSoliderNum);
            break;
        case npc:
            LegendTroopService.instance.startMonsterMarch(user, list, fighterId, destination, request.marchSpeed, request.marchPveRate, request.power, maxSoliderNum);
            break;
        case attackLegendMonster:
            LegendTroopService.instance.startAttackLegendMonsterMarch(user, list, fighterId, destination, request.marchSpeed, request.marchPveRate, request.power, maxSoliderNum);
            break;
        default:
            break;
        }

        RPCLWStartMarch.Response resp = new RPCLWStartMarch.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRetreatBattle.Response retreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(request.legendWarId).getMapNodeWrite(LegendMapNode.getMapNodeByBattleId(request.battleId));
        LegendBattle battle = WorldLegendBattleManager.getInstance(mapNode.getWarId()).getBattleRead(request.battleId);
        if (!mapNode.isInBattle() || battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (Time.nowLong() > battle.getFinishTime()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        Assertion.isTrue(Time.nowLong() - battle.getStartTime() >= GlobalConf.instance.getRetreatAbleTimeLong(), RPCErrorType.ErrorNotInRetreatAbleTime, "");
        RPCRetreatBattle.Response resp = LegendBattleService.instance.startRetreatBattle(battle, mapNode, request.userId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWatchBattle.Response watchBattle(RequestContext context, RPCWatchBattle.Request request) {
        long nodeId = LegendMapNode.toId(request.x, request.y);
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(request.legendWarId).getMapNodeRead(nodeId);
        LegendBattle battle = WorldLegendBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());

        Assertion.isTrue(mapNode.isInBattle() && battle != null, RPCErrorType.ErrorNodeBattleFinished, "node " + nodeId + " not in battle status");
        Assertion.isTrue(battle.getFinishTime() > Time.nowLong(), RPCErrorType.ErrorDataError, "battle " + mapNode.getBattleId() + " is finished");
        LegendBattleService.instance.watchBattle(request.userId, mapNode);

        RPCWatchBattle.Response resp = new RPCWatchBattle.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void unWatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        long nodeId = LegendMapNode.toId(request.x, request.y);
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(request.legendWarId).getMapNodeRead(nodeId);
        if (mapNode.isInBattle()) {
            LegendBattleService.instance.unwatchBattle(request.userId, mapNode.getBattleId());
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWSpeedUpHospital.Response lwSpeedUpHospital(RequestContext context, RPCLWSpeedUpHospital.Request request) {
        long userId = request.userId;
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isFalse(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        List<Reward> cost = Lists.newArrayList();
        int speedUpTime = LegendHospitalManager.calcHealSpeedupCost(request.currentMojo, request.currentCounts, army.getTimeLeft(), request.speedUpItems, request.useMojo, cost, userId);
        army.speedUp(speedUpTime * Time.Second);
        LegendArmyService.instance.update(army);

        if (army.getFinishTime() == 0) {
            new LegendFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            LegendScheduleEventManager.instance.submit(new LegendFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }

        RPCLWSpeedUpHospital.Response resp = new RPCLWSpeedUpHospital.Response();
        resp.innerReq = request;
        resp.userId = userId;
        resp.userData = LegendArmyService.instance.createViewLWUserData(userId);
        resp.realCosts = RewardUtil.toList(cost);
        resp.realmTaskSpeedUpTime = speedUpTime;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWHealHospital.Response lwHealHospital(RequestContext context, RPCLWHealHospital.Request request) {
        long userId = request.userId;
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);

        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isTrue(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        Assertion.isTrue(army.enoughWoundedSolider(treatment), RPCErrorType.ErrorDataError, "user %d wounded solider not enough", userId);
        army.removeWoundeds(treatment);
        army.setTreatmentMap(treatment);
        army.setFinishTime(request.directComplete ? 0L : request.finishTime * Time.Second);
        LegendArmyService.instance.update(army);

        if (request.directComplete) {
            if (request.costs != null && request.costs.size() > 0) {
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
            new LegendFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            LegendScheduleEventManager.instance.submit(new LegendFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }
        RPCLWHealHospital.Response resp = new RPCLWHealHospital.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.userData = LegendArmyService.instance.createViewLWUserData(userId);
        resp.realmTaskSpeedUpTime = request.directComplete ? request.finishTime : 0;
        resp.realmTaskHealSoldier = request.soldiers;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWAddWallHp.Response RPCLWAddWallHp(RequestContext context, RPCLWAddWallHp.Request request) {
        int increaseHp = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemWallHpRecoverCount.id(), 0).getEffectValue1() * request.count;
        LegendCityNodeService.instance.recoverHp(request.userId, increaseHp);

        LegendArmyService.instance.updateViewLWUserData(request.userId);
        RPCLWAddWallHp.Response resp = new RPCLWAddWallHp.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSendBackRally.Response sendBackRally(RequestContext context, RPCSendBackRally.Request request) {
        long userId = request.userId;
        long troopId = request.troopId;
        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoList(userId);
        for (LegendWarTroop troopInfo : troops) {
            if (troopInfo.isRallyLeader()) {
                LegendMapNode targetNode = LegendMapNodeManager.getInstance(request.legendWarId).getMapNodeRead(troopInfo.getRallyNodeId());
                if (targetNode.getRallyingTroops().containsKey(troopId)) {
                    LegendTroopService.instance.sendBackRally(LegendTroopService.instance.getTroopInfo(troopId));
                }
            }
        }
        RPCSendBackRally.Response resp = new RPCSendBackRally.Response();
        resp.userId = userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCUseSkill.Response useSkill(RequestContext context, RPCUseSkill.Request request) {
        LegendSkillService.instance.useRecallAllTroop(request.userId, request.legendWarId);

        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetKingdomWarDefendTroops.Response getDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
        long userId = request.userId;
        RPCGetKingdomWarDefendTroops.Response response = new RPCGetKingdomWarDefendTroops.Response();
        LegendMapNode node = LegendMapNodeManager.getInstance(request.legendWarId).getMapNodeRead(request.nodeId);
        if (node.getDefendTroops().size() > 0) {
            WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(node);
            if (alliance != null) {
                response.alliance = LegendViewService.instance.createAllianceSimplestView(alliance);
            }
            if (LegendBattleService.instance.isEnemy(userId, node)) {
                response.user = LegendViewService.instance.createSimplestUserInfoView(node.getFirstDefenceUser());
            } else {
                response.troops = new ArrayList<ViewTroop>();
                for (LegendWarTroop troop : LegendTroopService.instance.getDefendTroopList(node.getId(), request.legendWarId)) {
                    response.troops.add(LegendViewService.instance.createTroopView(troop));
                }
            }
        }

        if (node.getType() != GlobalType.mapAllianceStronghold && node.getType() != GlobalType.mapAlliancePortalGate && node.getType() != GlobalType.mapAlliancePortalTower && node
                .getType() != GlobalType.mapAlliAltar) {
            response.maxReinforceNum = LegendTroopService.instance.getReforcementSoliderMaxCount(node, null);
        }
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWRewardTask.Response lwRewardTask(RequestContext context, RPCLWRewardTask.Request request) {
        long userId = request.userId;
        long warId = request.legendWarId;
        LegendWarStatus warStatus = IdEnum.get(LegendWarStatus.class, request.legendWarStatus);
        LegendWarGoalConf conf = null;
        List<LegendWarFlagTask> tasks = LegendWarTaskService.instance.findTasks(warId, userId, warStatus);
        for (LegendWarFlagTask task : tasks) {
            if (task.getReward() == 0 && task.getCurrent() >= task.getMax()) {
                conf = LegendWarGoalConfManger.instance.getGoalConf(task.getCityLevel()).getGoals().get(task.getMax());
                LegendRewardService.instance.giveReward(userId, conf.getLegendResources());
                task.addReward();
                LegendWarTaskService.instance.updateTask(task);
                break;
            }
        }
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d reward task error", userId);
        RPCLWRewardTask.Response resp = new RPCLWRewardTask.Response();
        resp.innerReq = request;
        resp.userId = userId;
        if (conf != null) {
            resp.gs = RewardUtil.toList(conf.getResources());
            resp.ls = RewardUtil.toList(conf.getLegendResources());
        }
        resp.coupons = LegendWarFlagService.instance.getCoupons(warId, userId, warStatus);
        resp.taskNum = LegendWarTaskService.instance.getTaskNum(userId);
        resp.task = LegendWarTaskService.instance.createViewTask(warId, userId);
        resp.timeLeft = LegendWarTaskService.instance.getTaskTimeLeft(warId);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCUseItem.Response useItem(RequestContext context, RPCUseItem.Request request) {
        RPCUseItem.Response resp = new RPCUseItem.Response();
        long userId = request.userId;
        long warId = request.legendWarId;
        int gid = request.gid;
        int level = request.level;
        int count = request.count;

        LegendWar war = LegendService.instance.findLegendWar(warId);
        Assertion.isTrue(count <= 1000, RPCErrorType.ErrorDataError, "user %d buy item %d count over limit", userId, gid);
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorDataError, "user %d war is null or not in fight stage", userId);

        ItemLevelConf itemConf = ConfigManager.getInstance().getItemConfMap().get(gid).getLevelConf(level);
        int prices = itemConf.getLegendPrice() * count;
        if (prices > 0) {
            if (LegendBuffService.instance.getBattleBuffGidList().contains(gid)) {
                LegendWarBuff buff = LegendBuffService.instance.findBuff(warId, war.getStatus(), userId, gid, level);
                if (buff != null) {
                    prices += buff.getCount() * itemConf.getLegendAddPrice();
                }
            }
            LegendRewardService.instance.payReward(userId, GlobalType.lwCoupons.id(), 0, prices);
        }
        GlobalType gt = GlobalType.get(gid);
        switch (gt) {
        case itemMarchSpeepUp:
        case itemLWMarchSpeedUp: {
            long troopId = Long.parseLong(request.extData);
            SpeedUpMarchItemProcessor.speedUpMarch(warId, troopId, gid, level);
        }
            break;
        case itemRecall: {
            long troopId = Long.parseLong(request.extData);
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            if (troopInfo == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            LegendMapNode toNode = LegendMapNodeManager.getInstance(warId).getMapNodeWrite(troopInfo.getToNodeId());

            if (troopInfo.getStatus() == TroopStatus.stay) {
                Assertion.isFalse(toNode.isInBattle(), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is in battle", troopInfo.getUserId(), troopInfo.getId());
                resp.recallMarchTroopAndCostItemOrMojo = false;
            } else {
                resp.recallMarchTroopAndCostItemOrMojo = true;
            }
            LegendTroopService.instance.recallMarch(userId, troopId);
        }
            break;
        case itemMoveCityAdvance:
        case itemMoveCityRandom:
        case itemLWRandomMove: {
            Long moveTo = null;
            CityMoveType moveType = CityMoveType.RandomMove;
            if (request.extData != null && request.extData2 != null) {
                moveTo = LegendMapNode.toId(Integer.parseInt(request.extData), Integer.parseInt(request.extData2));
                moveType = CityMoveType.AdvanceMove;
            }
            WorldLegendMapManager.instance.moveTo(request.userId, moveType, moveTo, false);

            long nodeId = LegendCityNodeService.instance.getCityNode(userId);
            resp.legendPosX = LegendMapNode.idToX(nodeId);
            resp.legendPosY = LegendMapNode.idToY(nodeId);
        }
            break;
        case itemLWProtect:
            Assertion.isFalse(LegendCityNodeService.instance.hasAggressTroop(userId), RPCErrorType.ErrorLegendWarLimit, "user %d has battle troop, cannot open shield", userId);
            LegendBuffService.instance.useBuff(userId, gid, level, count);
            break;
        case itemLWAttackPlus:
        case itemLWHpPlus:
        case itemLWExpansionTeam:
        case itemLWFog: {
            LegendBuffService.instance.useBuff(userId, gid, level, count);
        }
            break;
        default:
            break;
        }
        resp.userId = userId;
        resp.innerReq = request;
        resp.uniqueId = UUID.randomUUID().toString();
        resp.legendCoupons = LegendWarFlagService.instance.getCoupons(war.getId(), userId, war.getStatus());
        resp.legendItemBuffs = LegendBuffService.instance.findTimeBuffs(war.getId(), userId);
        resp.legendAttackBuffs = LegendBuffService.instance.findAttackBuffs(war.getId(), userId);
        resp.legendCouponsPrice = prices;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetNpcInfo.Response getNpcInfo(RequestContext context, RPCGetNpcInfo.Request request) {
        RPCGetNpcInfo.Response resp = new RPCGetNpcInfo.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.npcInfo = new ViewNpcInfo();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetReinforceTroop.Response getReinforceTroop(RequestContext context, RPCGetReinforceTroop.Request request) {
        long userId = request.userId;
        long warId = request.legendWarId;
        long cityNodeId = LegendCityNodeService.instance.getCityNode(userId);

        RPCGetReinforceTroop.Response resp = new RPCGetReinforceTroop.Response();
        for (LegendWarTroop t : LegendTroopService.instance.getDefendTroopList(cityNodeId, warId)) {
            resp.troops.add(LegendViewService.instance.createTroopView(t));
        }
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetMarchTroopInfo.Response getMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
        RPCGetMarchTroopInfo.Response resp = new RPCGetMarchTroopInfo.Response();
        LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(request.troopId);
        Map<Integer, Integer> soldiers = troopInfo.getSoldiers();
        if (troopInfo.isRallyLeader()) {
            for (LegendWarTroop partnerTroop : LegendRallyService.instance.getPartnerTroops(troopInfo)) {
                soldiers = GameUtility.add(soldiers, partnerTroop.getSoldiers());
            }
        }
        resp.soldiers = GameUtility.convertMapToIntList(soldiers);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWSyncTroop.Response lwSyncTroop(RequestContext context, RPCLWSyncTroop.Request request) {
        if (request.troopIds != null) {
            for (long troopId : request.troopIds) {
                LegendWarTroop troop = LegendTroopService.instance.getTroopInfo(troopId);
                if (troop != null) {
                    if (troop.getUserId() != request.userId) {
                        continue;
                    }
                    LegendCommonResponse.addUpdateView(request.userId, LegendViewService.instance.createTroopView(troop));
                } else {
                    LegendCommonResponse.addDeleteView(request.userId, ViewTroop.class, troopId);
                }
            }
        }
        RPCLWSyncTroop.Response resp = new RPCLWSyncTroop.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLWUnSyncMapData.Response lwUnSyncMapData(RequestContext context, RPCLWUnSyncMapData.Request request) {
        WorldLegendMapManager.instance.clearUserViewPort(request.userId, request.legendWarId);

        RPCLWUnSyncMapData.Response resp = new RPCLWUnSyncMapData.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCDismissRally.Response dismissRally(RequestContext context, RPCDismissRally.Request request) {
        LegendRallyService.instance.dismissRally(request.userId, request.troopId);
        RPCDismissRally.Response resp = new RPCDismissRally.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetSmallMapData.Response getSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
        LegendUserInfo user = LegendService.instance.findLegendUser(request.userId);
        LegendAlliInfo alli = LegendService.instance.findLegendAlli(user.getAllianceId());

        List<Map> resultMap = LegendCityNodeService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getList(
                "select c.user_id as uid, c.node_id as nid, u.alliance_id as aid, u.alliance_rank as ar, u.server_id as sv from " + LegendWarNodeCity.EntryTableName + " c, "
                        + LegendUserInfo.EntryTableName + " u where c.war_id=" + request.legendWarId + " and c.user_id=u.id;", new Object[] {});
        List<Long> list = Lists.newArrayList();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("uid")).longValue();
            long nodeId = ((Number) resultItem.get("nid")).longValue();
            long allianceId = ((Number) resultItem.get("aid")).longValue();
            int allianceRank = ((Number) resultItem.get("ar")).intValue();
            int serverId = ((Number) resultItem.get("sv")).intValue();
            list.add(userId);
            list.add(nodeId);
            list.add(allianceId);
            list.add((long) allianceRank);
            list.add((long) serverId);
        }

        List<Integer> friendNodes = Lists.newArrayList();
        List<Integer> otherNodes = Lists.newArrayList();
        long chiefNodeId = -1;
        if (user.hasAlliance()) {
            for (int idx = 0; idx < list.size(); idx += 5) {
                long nodeId = list.get(idx + 1);
                long allianceId = list.get(idx + 2);
                long allianceRank = list.get(idx + 3);
                if (user.getAllianceId() == allianceId && allianceRank == ConstantConfig.alliance_member_rank5) {
                    chiefNodeId = nodeId;
                }
            }
        }
        if (chiefNodeId < 0) {
            friendNodes.add(-1);
            friendNodes.add(-1);
        } else {
            friendNodes.add(LegendMapNode.idToX(chiefNodeId));
            friendNodes.add(LegendMapNode.idToY(chiefNodeId));
        }

        for (int idx = 0; idx < list.size(); idx += 5) {
            long userId = list.get(idx);
            long nodeId = list.get(idx + 1);
            long allianceId = list.get(idx + 2);
            int serverId = list.get(idx + 4).intValue();
            if (chiefNodeId - nodeId == 0 || user.getServerId() != serverId) {
                continue;
            }
            if (allianceId == user.getAllianceId()) {
                if (userId != user.getId()) {
                    friendNodes.add(LegendMapNode.idToX(nodeId));
                    friendNodes.add(LegendMapNode.idToY(nodeId));
                }
            } else {
                otherNodes.add(LegendMapNode.idToX(nodeId));
                otherNodes.add(LegendMapNode.idToY(nodeId));
            }
        }

        List<Integer> enemyNodes = Lists.newArrayList();
        for (int idx = 0; idx < list.size(); idx += 5) {
            long nodeId = list.get(idx + 1);
            int serverId = list.get(idx + 4).intValue();
            if (user.getServerId() == serverId) {
                continue;
            }
            enemyNodes.add(LegendMapNode.idToX(nodeId));
            enemyNodes.add(LegendMapNode.idToY(nodeId));
        }

        // 固定点
        List<Integer> fixNodes = Lists.newArrayList();
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getLegendWarMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            if (conf.getGid() != GlobalType.mapNpc9.id())
                continue;
            MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(conf.getGid(), 0);
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                long nodeId = LegendMapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);
                fixNodes.add(conf.getGid());
                fixNodes.add(0);
                fixNodes.add(LegendMapNode.idToX(nodeId));
                fixNodes.add(LegendMapNode.idToY(nodeId));
            }
        }

        RPCGetSmallMapData.Response resp = new RPCGetSmallMapData.Response();
        resp.userData = friendNodes;
        resp.enemyData = enemyNodes;
        resp.otherData = otherNodes;
        resp.userId = request.userId;
        resp.serverId = ConstantConfig.server_id;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void lwAddSoldiers(RequestContext context, RPCLWAddSoldiers.Request request) {
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(request.userId);
        if (army == null || army.getWarId() != request.legendWarId)
            return;
        Map<Integer, Integer> map = GameUtility.convertIntListToMap(request.soldiers);
        army.addPuppets(map);
        army.addSoldiers(map);
        LegendArmyService.instance.update(army);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSendBackReinforce.Response useSkill(RequestContext context, RPCSendBackReinforce.Request request) {
        long userId = request.userId;
        long troopId = request.troopId;

        LegendTroopService.instance.sendBackMarch(userId, troopId, MarchTimeType.Calc);
        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();
        msg.reinforce = LegendCityNodeService.instance.getReinforceTroops(userId);
        return msg;
    }

    @RPCMethodAnnotation(auth = false)
    public void addLoginLog(RequestContext context, RPCAddLoginLog.Request request) {
        LoggerService.addLoginLog(request.userId, request.deviceId, request.deviceModel, request.ip, request.deviceTrust, request.idfa, request.fromServerId);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        response.gameServerId = ConstantConfig.server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void lwSyncCitySkin(RequestContext context, RPCLWSyncCitySkin.Request request) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(request.userId);
        if (city != null) {
            city.setCityEffect(request.cityEffect);
            city.setCityDecorationEffect(request.cityDecorationEffect);
            city.setMarchEffect(request.marchEffect);
            LegendCityNodeService.instance.updateCityOnly(city);
            LegendMapNodeManager.getInstance(city.getWarId()).syncCityNodeView(city.getUserId());
        }
    }

}
