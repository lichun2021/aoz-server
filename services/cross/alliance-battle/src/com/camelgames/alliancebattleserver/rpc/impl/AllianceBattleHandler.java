package com.camelgames.alliancebattleserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplay;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;
import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConfManager;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.messagepack.messages.rpc.RPCAlliBattleHeartBeat;
import com.camelgames.alliancebattleserver.messagepack.messages.rpc.RPCCrossServerHeartBeat;
import com.camelgames.alliancebattleserver.rank.CrossRankManager;
import com.camelgames.alliancebattleserver.rpc.RPCAnnotation;
import com.camelgames.alliancebattleserver.rpc.RPCMethodAnnotation;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.schedule.FinishTreatmentEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.service.AlliBattleHospitalManager;
import com.camelgames.alliancebattleserver.service.AlliBattleSnapService;
import com.camelgames.alliancebattleserver.service.AllianceTroopService;
import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.service.AllianceWarDeclareService;
import com.camelgames.alliancebattleserver.service.AllianceWarDeclareTimeService2;
import com.camelgames.alliancebattleserver.service.AllianceWarSearchService;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.service.CacheService;
import com.camelgames.alliancebattleserver.service.ItemRecordService;
import com.camelgames.alliancebattleserver.service.ViewService;
import com.camelgames.alliancebattleserver.service.battle.AllianceWarBattleResultService;
import com.camelgames.alliancebattleserver.service.nodeoperator.NodeOperator;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.alliancebattleserver.world.AlliBattleUserLockManager;
import com.camelgames.alliancebattleserver.world.AllianceWarBattleWatcher;
import com.camelgames.alliancebattleserver.world.AllianceWarBattleWatcherManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMarch;
import com.camelgames.alliancebattleserver.world.AllianceWarMarchManager;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.alliancebattleserver.world.WorldNodeBattleManager;
import com.camelgames.alliancebattleserver.world.WorldServerManager;
import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattle;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattleManager;
import com.camelgames.doomsdayserver.ExpeditionStarManager;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReport;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.cross.bean.CrossUserWar;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBarrageAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCancelMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarDeclareInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarEnemyAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarRefreshAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarScoreRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarSearchAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarShareReprotInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarTruce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGSCrossWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetAlliBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetKillEnemyRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCHealAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCJoinAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCQuitAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpyAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCTestOpenAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUnWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCAlliBattleReloadWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleShareReportSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossWarReportSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ReportAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleReplayLevelInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.doomsdayserver.raid.AlliBattleScoreManager;
import com.camelgames.doomsdayserver.raid.KillEnemyRanking;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@RPCAnnotation
public class AllianceBattleHandler {
    @RPCMethodAnnotation(auth = false)
    public RPCJoinAlliBattle.Response joinWar(RequestContext context, RPCJoinAlliBattle.Request request) {
        CrossUser user = context.getUser();

         Assertion
                .isTrue(request.cityLevel >= GlobalConf.instance.getAlliBattleMinCityLevel(), RPCErrorType.ErrorAllianceBattleCityLevelLimit, "user %d city level %d", user.getId(), request.cityLevel);

        long currentWarId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
        Assertion.isTrue(currentWarId > 0, RPCErrorType.ErrorAllianceWarInvalid, "allianceId:%s,userId:%s no valid alliancewar", user.getAllianceId(), user.getId());

        CrossUserArmy userArmy = BattleUserService.instance.getUserArmy(user.getId());
        if (userArmy == null) {
            userArmy = BattleUserService.instance.createUserArmy(user.getId(), request.soldiers, request.techs, currentWarId, user.getServerId(),
                    user.getAllianceId(),request.titanBattleInfo,request.armamentBattleInfo,request.titanSkinBattleInfo, request.fighterTech, request.fighterBattleInfo, request.fighterAdvanceLevels, request.fighterSkinGid);
        } else {
            if (userArmy.getJoinedWarId() == currentWarId) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "current war:%s,userWar:%s", currentWarId, userArmy.getJoinedWarId());
            } else {
                WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(userArmy.getJoinedWarId());
                Assertion.isTrue(war == null, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,allianceId:%s,warId:%s has more than one allianceWar", user.getId(), user.getAllianceId(), currentWarId);
                userArmy.setSoldiers(request.soldiers);
                userArmy.setTechs(request.techs);
                userArmy.setTitanBattleInfo(request.titanBattleInfo);
                userArmy.setTitanSkinBattleInfo(request.titanSkinBattleInfo);
                userArmy.setCurrentJoinWarId(currentWarId);
                userArmy.setServerId(user.getServerId());
                userArmy.setAllianceId(user.getAllianceId());
                userArmy.setBackHome(0);
                userArmy.clear();
                userArmy.setArmamentBattleInfo(request.armamentBattleInfo);
                userArmy.setFighterTech(request.fighterTech);
                userArmy.setFighterBattleInfo(request.fighterBattleInfo);
                userArmy.setFighterAdvanceLevel(request.fighterAdvanceLevels);
                userArmy.setFighterSkinGid(request.fighterSkinGid);
                BattleUserService.instance.updateUserArmy(userArmy);
            }
        }
        ScheduleEventManager.instance.cancelFuture(FinishTreatmentEvent.getEventId(user.getId()));

        AlliBattle declare = AllianceWarService.instance.getDeclare(currentWarId);
        if (Time.nowLong() < declare.getDeclareTime() && declare.getDeclareTime() - Time.nowLong() >= Time.Minute * GlobalConf.instance.getJoinAlliBattleTime()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        Assertion.notNull(war, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,allianceId:%s,warId:%s has more than one allianceWar", user.getId(), user.getAllianceId(), currentWarId);
        long userHeadQuarter = AllianceWarService.instance.getUserHeaderQuarter(war, user.getAllianceId());
        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getWriteNode(userHeadQuarter);
        Assertion.notNull(node, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,allianceId:%s,warId:%s has more than one allianceWar", user.getId(), user.getAllianceId(), currentWarId);
        // 创建用户lock
        AlliBattleUserLockManager.instance.tryTocreateUserLock(user.getId());

        // 更新用户军队信息
        TroopInfo userTroop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
        if (userTroop != null) {
            AllianceTroopService.instance.deleteOldTroop(userTroop);
        }
        AllianceWarService.instance.addFighterToWar(currentWarId, user.getAllianceId(), user.getId());
        userTroop = AllianceTroopService.instance.createTroop(user, currentWarId);
        CacheService.instance.refreshUserTech(user.getId());
        // 通知本联盟的玩家有盟友进场
        RPCJoinAlliBattle.Response resp = new RPCJoinAlliBattle.Response();
        resp.joinUserId = user.getId();
        resp.warId = currentWarId;
        resp.allianceId = userArmy.getAllianceId();

        resp.userData = new ViewAlliBattleUpdataUserData();
        resp.userData.army = userArmy.getGarrisonSoldier();
        resp.userData.wounded = GameUtility.convertMapToIntList(userArmy.getWoundedSoldier());
        resp.userData.treatment = GameUtility.convertMapToIntList(userArmy.getTreatmentSoldier());
        resp.userData.treatmentTime = userArmy.getTimeLeft();
        resp.userData.backHomeMojo = userArmy.backHomeMojo();

        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSyncAlliBattle.Response syncAlliBattle(RequestContext context, RPCSyncAlliBattle.Request request) {
        // 有人进场
        // 向所有联盟成员广播
        CrossUser user = context.getUser();
        long currentWarId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
        Assertion
                .isTrue(currentWarId > 0, RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is  null userId:%d,allianceId:%d,currentWar:%s", user.getId(), user.getAllianceId(), currentWarId);
        if (request.warId != null && currentWarId != request.warId) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is expired userId:%d,allianceId:%d,currentWarId:%s,requestWarId:%s", user.getId(), user
                    .getAllianceId(), currentWarId, request.warId);
        }
        Assertion.isTrue(request.warId == null || request.warId == 0 || currentWarId == request.warId, RPCErrorType.ErrorAllianceWarInvalid, "userId:%d,allianceId:%d,requestWar:%s,serverwar:%s", user
                .getId(), user.getAllianceId(), request.warId, currentWarId);
        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        if (war == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceWarInvalid);
        }
        CacheService.instance.getUser(user.getId());
        RPCSyncAlliBattle.Response response = AllianceWarService.instance.syncAlliBattleByUser(user, war);
        response.innerReq = request;

        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSpeedUpAlliBattle.Response speedUpAlliBattle(RequestContext context, RPCSpeedUpAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(request.gid, request.level);
        float value = (float) Math.pow(1 - conf.getEffectValue1() / 1000.0f, request.count);
        TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(context.getUserId());
        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "speedUpAlliBattle-error troopId:%s is null", context.getUserId());

        long timeLeft = (long) (troopInfo.getTimeLeft() * value);
        long marchTime = troopInfo.getMarchTime() - troopInfo.getTimeLeft() + timeLeft;

        AllianceTroopService.instance.speedUpTroop(troopInfo, timeLeft, marchTime);
        // 记录使用日志
        ItemRecordService.instance.addRecord(context.getUserId(), troopInfo.getWarId(), request.gid, request.count, request.level);
        ItemRecordService.instance.addSuccessRecord(context.getCurrentWarId(), request);

        RPCSpeedUpAlliBattle.Response response = new RPCSpeedUpAlliBattle.Response();
        response.innerReq = request;

        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getReadNode(troopInfo.getToNodeId());
        AllianceTroopService.instance.sendAlliBattleAddTroopMessage(node, troopInfo);
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSpyAlliBattle.Response spyAlliBattle(RequestContext context, RPCSpyAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());

        // 不能侦察本方节点
        long confNodeIndex = request.confNodeIndex;
        CrossUser user = context.getUser();
        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());

        AlliBattle battle = AllianceWarService.instance.getDeclare(war.getId());
        Assertion.isTrue(battle.getDeclareTime() <= Time.nowLong(), RPCErrorType.ErrorAlliBattleNotStart, "war %d not start , can not spy", war.getId());
        long battleNodeId = AllianceWarMapNode.toId(war.getWarId(), (int) (confNodeIndex));
        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getReadNode(battleNodeId);
        long firstDefencerId = node.getFirstDefencer();
        Assertion.isTrue(firstDefencerId > 0, RPCErrorType.ErrorDataError, "userId:%s,allianceId:%s is hold by userAlliance", user.getId(), user.getAllianceId());
        WorldWarUser defencer = CacheService.instance.getUser(firstDefencerId);

        Assertion.isFalse(defencer.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorDataError, "userId:%s,allianceId:%s is hold by userAlliance", user.getId(), user.getAllianceId());

        Map<Long, Long> defencing = node.getDefendTroops();

        List<ViewAlliBattleTroop> defencingViews = new ArrayList<ViewAlliBattleTroop>();
        for (Long userId : defencing.keySet()) {
            TroopInfo troopInfo = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            defencingViews.add(ViewService.instance.createViewTroop(troopInfo));
        }

        ItemRecordService.instance.addSuccessRecord(battle.getId(), request);

        RPCSpyAlliBattle.Response response = new RPCSpyAlliBattle.Response();
        response.enemyTroops = defencingViews;
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSendAlliBattle.Response sendAlliBattle(RequestContext context, RPCSendAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        // 检查盟战是否开启
        CrossUser user = context.getUser();
        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "war is invalid userId:%s", user.getId());

        // 向军队里加兵
        List<Integer> soldiers = request.soldiers;
        Integer fighterNumber = request.fighterNumber;
        CrossUserArmy army = BattleUserService.instance.getUserArmy(user.getId());
        int soliderPop = 0;
        Map<Integer, Integer> temp = GameUtility.convertIntListToMap(soldiers);
        Map<Integer, Integer> newMap = new HashMap<Integer, Integer>();
        for (int k : temp.keySet()) {
            if (GlobalType.isTitan(k) || GlobalType.isFighter(k)) {
                newMap.put(k, 1);
            } else {
                if(!GlobalType.isZombieSolider(k)) {
                    soliderPop += WarriorConfManager.getInstance().getWarriorPopulation(k) * temp.get(k);
                }
                newMap.put(k, temp.get(k));
            }
        }
        soldiers = GameUtility.convertMapToIntList(newMap);
        int troopSoliderLimit = (int) Math.ceil(request.troopSoliderLimit * 1.2d); // 增加20%阈值
        Assertion.isTrue(soliderPop <= troopSoliderLimit, RPCErrorType.ErrorTroopSoliderLimit, "user %d troop count is %d greater than max limit %d", user.getId(), soliderPop,
                request.troopSoliderLimit);

        // 必须在大本营
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
        Assertion.notNull(troop, RPCErrorType.ErrorDataError, "sendAlliBattle error userId:%s troop is null", user.getId());

        boolean isBeforeValid = troop.isValid();
        long currentHome = troop.getCurrentHomeNode();
        long userHeadQuarter = AllianceWarService.instance.getUserHeaderQuarter(war, user.getAllianceId());

        // 这个不锁点可以挡住一部分非法请求
        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getReadNode(userHeadQuarter);
        Assertion.isFalse(node.isInBattle(), RPCErrorType.ErrorBaseInBattle, "node in battle userId:%s,allianceId:%s,nodeId:%s ", user.getId(), user.getAllianceId(), node.getId());

        if (troop.isValid()) {
            Assertion.isTrue(currentHome == userHeadQuarter, RPCErrorType.ErrorDataError, "userId:%s,allianceId:%s,currentHome:%s,head:%s", user.getId(), user.getAllianceId(), currentHome,
                    userHeadQuarter);
        }

        Assertion.isTrue(troop.getTroopStatus() == TroopStatus.stay, RPCErrorType.ErrorDataError, "troop is not stay home userId:%s,troopStatus:%s,CurrentHomeNodeId:%s", user.getId(),troop.getTroopStatus().id(),troop.getCurrentHomeNode());

        // 串行操作
        AllianceWarMapNodeManager.instance.lockNodes(userHeadQuarter);
        Assertion.isFalse(node.isInBattle(), RPCErrorType.ErrorDataError, "node in battle userId:%s,allianceId:%s,nodeId:%s ", user.getId(), user.getAllianceId(), node.getId());

        army.addGarrisonSoldier(troop.getSoldiers());
        Assertion.isTrue(army.hasSoldier(soldiers), RPCErrorType.ErrorDataError, "userId:%s,allianceId:%s,sldparam:%s,userSld:%s", user.getId(), user.getAllianceId(), JsonUtils.toString(soldiers),
                JsonUtils.toString(army.getGarrisonSoldier()));

        army.sendSoldier(soldiers);
        troop.setSoldier(new HashMap<Integer, Integer>());
        troop.addSodier(soldiers);
        troop.setFighterNumber(fighterNumber);

        AllianceTroopService.instance.update(troop);
        BattleUserService.instance.updateUserArmy(army);

        if (!isBeforeValid) {
            troop.setFromNodeId(currentHome);
            troop.setToNodeId(currentHome);
            troop.setValid(true);
            AllianceTroopService.instance.update(troop);

            // 将军队加入node
            AllianceTroopService.instance.arriveNode(troop);
        } else {
            ViewAlliBattleUpdataData updateData = ViewService.instance.createAddTroopUpdateData(AllianceWarMapNode.toNodeIndex(currentHome), user.getId());
            WorldMessageManager.instance.sendUpdateData(updateData, troop.getWarId());
        }

        return new RPCSendAlliBattle.Response();
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCancelMoveAlliBattle.Response cancelMoveAlliBattle(RequestContext context, RPCCancelMoveAlliBattle.Request request) {
        final long userId = context.getUserId();
        final long warId = context.getCurrentWarId();
        return cancelMove(request, userId, warId);
    }

    public RPCCancelMoveAlliBattle.Response cancelMove(RPCCancelMoveAlliBattle.Request request, final long userId, final long warId) {
        Assertion.isTrue(warId > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", userId, warId);
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
        Assertion.notNull(troop, RPCErrorType.ErrorDataError, "troop is null user:%s", userId);
        AllianceWarMapNodeManager.instance.lockNodes(troop.getFromNodeId(), troop.getToNodeId());
        if (troop.isWithdraw()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "troop is withdraw userId:%s,toNode:%s", userId, troop.getToNodeId());
        }
        Assertion.isTrue(AllianceTroopService.instance.canStartMarch(userId, troop.getToNodeId(), troop.getFromNodeId()), RPCErrorType.ErrorDataError, "userId:%s can not go node :%s from node:%s",
                userId, troop.getFromNodeId(), troop.getToNodeId());

        AllianceWarMapNode toNode = AllianceWarMapNodeManager.instance.getWriteNode(troop.getToNodeId());
        NodeOperator operatorByType = NodeOperator.getOperatorByType(toNode.getBattleFieldNodeType());
        final RPCCancelMoveAlliBattle.Request fianlRequest = request;

        if (!operatorByType.isTroopInBattle(toNode, troop)) {
            AllianceTroopService.instance.withdraw(userId);
            ItemRecordService.instance.addSuccessRecord(warId, fianlRequest);
        } else {
            final long fromNodeId = troop.getFromNodeId();
            final long toNodeId = troop.getToNodeId();
            ScheduleEvent event = new ScheduleEvent() {
                @Override
                public void exec() {
                    LoggerService.debug("trigger cancelMoveAlliBattle async node:{},user:{},warId:{},threadName:{}", fromNodeId, userId, warId, Thread.currentThread().getName());
                    AllianceWarMapNodeManager.instance.lockNodes(fromNodeId, toNodeId);
                    TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
                    if (troop == null) {
                        return;
                    }

                    if (!AllianceTroopService.instance.canStartMarch(userId, troop.getToNodeId(), troop.getFromNodeId())) {
                        return;
                    }
                    AllianceTroopService.instance.withdraw(userId);
                    ItemRecordService.instance.addSuccessRecord(warId, fianlRequest);
                }
            };
            // 使用异步线程完成
            LoggerService.debug("cancelMoveAlliBattle async node:{},user:{},warId:{}", toNode.getId(), userId, warId);
            ScheduleEventManager.instance.submit(event);
        }

        RPCCancelMoveAlliBattle.Response response = new RPCCancelMoveAlliBattle.Response();
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWithdrawAlliBattle.Response withdraw(RequestContext context, RPCWithdrawAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        CrossUser user = context.getUser();
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(request.battleId);
        if (battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        AllianceWarMapNodeManager.instance.lockNodes(battle.getNodeId());
        AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getWriteNode(battle.getNodeId());
        Assertion.notNull(node, RPCErrorType.ErrorDataError, "node is null");
        Assertion.isTrue(node.isInBattle(), RPCErrorType.ErrorDataError, "withdraw battle error battleId:%s", request.battleId);

        Assertion.isTrue(Time.nowLong() - battle.getStartTime() >= GlobalConf.instance.getRetreatAbleTimeLong(), RPCErrorType.ErrorNotInRetreatAbleTime, "");

        ItemRecordService.instance.addSuccessRecord(context.getCurrentWarId(), request);

        RPCWithdrawAlliBattle.Response response = AllianceWarBattleService.instance.startRetreatBattle(battle, user.getId());
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCMoveAlliBattle.Response moveAlliBattle(RequestContext context, RPCMoveAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        int nodeIndex = request.toConfNodeIndex;
        CrossUser user = context.getUser();

        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "moveAlliBattle-error war is null userId:%s", user.getId());

        Assertion.isTrue(war.getStartTime() <= Time.nowLong(), RPCErrorType.ErrorAlliBattleNotStart, "userId:%d, warId:%d, not start, startTime:%d, currentTime:%d", user.getId(), war.getId(), war
                .getStartTime(), Time.nowLong());

        // 锁点,保证串行操作
        TroopInfo userTroop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
        Assertion.notNull(userTroop, RPCErrorType.ErrorDataError, "moveAlliBattle-error troop is null userId:%s", user.getId());

        long toNode = AllianceWarMapNode.toId(war.getId(), nodeIndex);
        long fromNodeId = userTroop.getCurrentHomeNode();
        AllianceWarMapNodeManager.instance.lockNodes(fromNodeId, toNode);

        AllianceWarMapNode fromNode = AllianceWarMapNodeManager.instance.getReadNode(userTroop.getCurrentHomeNode());
        Assertion.isFalse(fromNode == null, RPCErrorType.ErrorDataError, "error node in battle nodeId:%s,userId:%s", userTroop.getCurrentHomeNode(), user.getId());

        Assertion.isTrue(AllianceTroopService.instance.canStartMarch(user.getId(), fromNodeId, toNode), RPCErrorType.ErrorDataError, "moveAlliBattle userId:%s, can not move fromNode:%s,toNode:%s",
                user.getId(), fromNodeId, toNode);

        long currentNodeId = userTroop.getCurrentHomeNode();
        Assertion.isTrue(fromNode.inDefencingTroop(user.getId()), RPCErrorType.ErrorDataError, "moveAlliBattle error user:%s not in node:%s defenceTroops", user.getId(), currentNodeId);

        Assertion.isTrue(userTroop.isValid(), RPCErrorType.ErrorDataError, "moveAlliBattle error warId:%s,userId:%s,troop is invalid", war.getId(), user.getId());

        Assertion.isFalse(AllianceWarMapNode.toNodeIndex(currentNodeId) == nodeIndex, RPCErrorType.ErrorDataError, "userId:%d,warId:%s,fromNode:%s,toNodeIndex:%s", user.getId(), war.getId(),
                currentNodeId, nodeIndex);

        Assertion.isTrue(AllianceWarConfManager.instance.isAdjacent(AllianceWarMapNode.toNodeIndex(currentNodeId), nodeIndex, war.getMapIndex()), RPCErrorType.ErrorDataError,
                "userId:%s,warId:%s,fromNode:%s,toNodeIndex:%s", user.getId(), war.getId(), currentNodeId, nodeIndex);

        AllianceWarNodeConf conf = AllianceWarConfManager.instance.getConf(nodeIndex, war.getMapIndex());
        userTroop = AllianceTroopService.instance.startMarch(userTroop, userTroop.getCurrentHomeNode(), AllianceWarMapNode.toId(war.getId(), conf.getIndex()), MarchType.move);
        return new RPCMoveAlliBattle.Response();
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWatchAlliBattle.Response watchAlliBattle(RequestContext context, RPCWatchAlliBattle.Request request) {
        long time = Time.nowLong();
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        int confNodeIndex = request.confNodeIndex;
        CrossUser user = context.getUser();
        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getReadMapNode(war.getId(), confNodeIndex);
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleRead(mapNode.getBattleId());
        Assertion.isTrue(mapNode.isInBattle() && battle != null, RPCErrorType.ErrorNodeBattleFinished, "node not in battle status");

        RPCWatchAlliBattle.Response response = AllianceWarBattleService.instance.watchBattle(user, mapNode);
        LoggerService.trace("watchAllianceBattle use time : {}", Time.nowLong() - time);
        Assertion.notNull(response, RPCErrorType.ErrorNodeBattleFinished, "mapNode:%s no battle", mapNode.getId());

        RPCWatchAlliBattle.Response newResponse = new RPCWatchAlliBattle.Response();
        newResponse.cacheBytes = response.getCacheBytes();
        return newResponse;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCUnWatchAlliBattle.Response unWatchAlliBattle(RequestContext context, RPCUnWatchAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        int confNodeIndex = request.confNodeIndex;
        CrossUser user = context.getUser();
        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getReadMapNode(war.getId(), confNodeIndex);
        NodeBattle battle = WorldNodeBattleManager.instance.getBattleWrite(mapNode.getBattleId());
        if (mapNode.isInBattle() && battle != null) {
            long battleId = mapNode.getBattleId();
            AllianceWarBattleWatcher watcher = AllianceWarBattleWatcherManager.instance.getBattleWatcherWrite(battleId);
            if (watcher != null) {
                watcher.removeWatcher(user.getId());
                watcher.update();
            }
        }
        RPCUnWatchAlliBattle.Response response = new RPCUnWatchAlliBattle.Response();
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCBackHomeAlliBattle.Response backhome(RequestContext context, RPCBackHomeAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        CrossUser user = context.getUser();
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
        Assertion.notNull(troop, RPCErrorType.ErrorDataError, "no troop userId:%s", user.getId());
        WorldAllianceWar allianceWar = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        Assertion.notNull(allianceWar, RPCErrorType.ErrorDataError, "user:%s war is null", user.getId());

        long homeNodeId = AllianceTroopService.instance.getHeadQuarterNode(user.getId());
        AllianceWarMapNodeManager.instance.lockNodes(homeNodeId, troop.getToNodeId(), troop.getFromNodeId());
        AllianceWarMarch marchingTroop = AllianceWarMarchManager.instance.getWriteTroop(troop.getUserId());
        Assertion.isNull(marchingTroop, RPCErrorType.ErrorDataError, "backhome error userId:%s has marchingTroop", user.getId());
        Assertion.isTrue(troop.getTroopStatus() == TroopStatus.stay, RPCErrorType.ErrorDataError, "backhome error userId:%s troopStatus:%s", user.getId(), troop.getStatus());

        CrossUserArmy userArmy = BattleUserService.instance.getUserArmy(user.getId());
        int backHomeMojo = userArmy.backHomeMojo();
        userArmy.backHome();
        BattleUserService.instance.updateUserArmy(userArmy);

        AllianceTroopService.instance.goHome(user.getId());
        RPCBackHomeAlliBattle.Response response = new RPCBackHomeAlliBattle.Response();
        response.backHomeMojo = backHomeMojo;
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCTestOpenAlliBattle.Response testAny(RequestContext context, RPCTestOpenAlliBattle.Request request) {
        long declareTime = Time.nowLong() + 5 * Time.Minute;

        JdbcDBTool dbTool = BattleUserService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();

        CrossAlliance atk = dbTool.findUniqueBy(CrossAlliance.class, "short_name", request.v2);
        CrossAlliance def = dbTool.findUniqueBy(CrossAlliance.class, "short_name", request.v3);

        Set<Long> alliances = Sets.newHashSet();
        alliances.add(atk.getId());
        alliances.add(def.getId());
        List<AlliBattle> list = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id in (" + GameUtility.convertListToString(alliances)
                + ") or defend_alliance_id in (" + GameUtility.convertListToString(alliances) + ")", AlliBattle.class, new Object[] {});
        for (final AlliBattle declare : list) {
            List<Long> temp = Lists.newArrayList(declare.getAttackAllianceId(), declare.getDefendAllianceId());
            if (declare.getStatus() == CrossWarStatus.fight) {
                if (temp.contains(atk.getId()) || temp.contains(def.getId())) {
                    LoggerService.debug("alliance has more than on war warId:{},attackAlli:{},defAlli:{}", declare.getId(), declare.getAttackAllianceId(), declare.getDefendAllianceId());
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
            }

            if (declare.getStatus() == CrossWarStatus.fight) {
                if (temp.contains(atk.getId()) || temp.contains(def.getId())) {
                    if (declare.getDeclareTime() <= declareTime && declare.getFinishTime() >= declareTime) {
                        LoggerService.debug("alliance has more than on war warId:{},attackAlli:{},defAlli:{}", declare.getId(), declare.getAttackAllianceId(), declare.getDefendAllianceId());
                        throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                    }
                }
            }
        }

        List<Long> userIds = Lists.newArrayList();
        if (alliances.size() > 0) {
            userIds = dbTool.getJdbcTemplate().queryForList("select id from " + CrossUser.EntryTableName + " where alliance_id in (" + GameUtility.convertListToString(alliances) + ")", Long.class);
        }
        for (long userId : userIds) {
            CrossUserArmy army = dbTool.findUniqueBy(CrossUserArmy.class, "user_id", userId);
            if (army != null)
                dbTool.delete(army);

            TroopInfo troop = dbTool.findUniqueBy(TroopInfo.class, "user_id", userId);
            if (troop != null)
                dbTool.delete(troop);
        }

        long finishTime = declareTime + GlobalConf.instance.getFinishAlliBattleTime() * Time.Minute;
        GlobalBattleFieldWar globalWar = AllianceWarService.instance.createBattleFieldWar(atk.getId(), def.getId(), AlliBattleSyncType.battle, atk.getServerId(), declareTime, finishTime);

        AlliBattle newDeclare = new AlliBattle();
        newDeclare.setId(globalWar.getId());
        newDeclare.setAttackAllianceId(atk.getId());
        newDeclare.setAttackServerId(atk.getServerId());
        newDeclare.setDefendAllianceId(def.getId());
        newDeclare.setDefendServerId(def.getServerId());
        newDeclare.setDeclareTime(declareTime);
        newDeclare.setWeekStart(Time.startOfWeek(Time.nowLong()));
        newDeclare.setAttackTimes(0);
        newDeclare.setDefendTimes(0);
        newDeclare.setAttackUniqueId(UUID.randomUUID().toString());
        newDeclare.setDefendUniqueId(UUID.randomUUID().toString());
        newDeclare.setStatus(CrossWarStatus.waiting);
        newDeclare.setMapIndex(AllianceWarDeclareService.instance.randomBattleMapIndex());
        newDeclare.setBattleServerId(AllianceWarConstantConfig.alli_battle_server_id);
        newDeclare.setFinishTime(finishTime);
        AllianceWarDeclareService.instance.createCrossWarDeclare(newDeclare);

        AllianceWarService.instance.startWar(newDeclare.getId());

        RPCGSCrossWarDeclare.Response msg = new RPCGSCrossWarDeclare.Response();
        msg.declareId = newDeclare.getId();
        msg.declareTime = newDeclare.getDeclareTime();
        msg.attackAllianceId = newDeclare.getAttackAllianceId();
        msg.attackServerId = (long) newDeclare.getAttackServerId();
        msg.defendAllianceId = newDeclare.getDefendAllianceId();
        msg.defendServerId = (long) newDeclare.getDefendServerId();

        WorldMessage msg1 = new WorldMessage(msg, newDeclare.getId());
        msg1.setServerId(atk.getServerId());
        WorldMessageManager.instance.send(msg1);

        if (newDeclare.getAttackServerId() != newDeclare.getDefendServerId()) {
            WorldMessage msg2 = new WorldMessage(msg, newDeclare.getId());
            msg2.setServerId(def.getServerId());
            WorldMessageManager.instance.send(msg2);
        }

        RPCTestOpenAlliBattle.Response response = new RPCTestOpenAlliBattle.Response();
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCHealAlliBattle.Response healAlliBattle(RequestContext context, RPCHealAlliBattle.Request request) {
        Assertion.isTrue(context.getCurrentWarId() > 0, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,warId:%s no valid alliancewar", context.getUserId(), context.getCurrentWarId());
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);

        CrossUser user = context.getUser();
        AlliBattleUserLockManager.instance.lockUsers(user.getId());

        CrossUserArmy army = BattleUserService.instance.getUserArmy(user.getId());
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", user.getId());
        Assertion.isTrue(army.isIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", user.getId());
        if (!request.directComplete) {
            // 溢出的话 request.finishTime 是个远小于now的int
            // 减去30的目的 是防止 request.finisTime是个正常值, 传输占用一定时间 这时候这个时间会小于now
            Assertion.isTrue(request.finishTime > (Time.nowInt() - 30), RPCErrorType.ErrorDataError, "user:%s heal time error finishTime:%s", user.getId(), request.finishTime);
        }

        Assertion.isTrue(army.enoughWoundedSolider(treatment), RPCErrorType.ErrorDataError, "user %d wounded solider not enough", user.getId());

        army.removeWounded(treatment);
        army.setTreatmentSoldier(treatment);
        army.setFinishTime(request.directComplete ? 0L : request.finishTime * Time.Second);
        BattleUserService.instance.updateUserArmy(army);

        ScheduleEventManager.instance.submit(new FinishTreatmentEvent(user.getId(), army.getFinishTime()));

        ItemRecordService.instance.addSuccessRecord(context.getCurrentWarId(), request);

        RPCHealAlliBattle.Response response = new RPCHealAlliBattle.Response();
        response.innerReq = request;
        response.realmTaskSpeedUpTime = request.directComplete ? request.finishTime : 0;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSpeedUpAlliHospital.Response speedUpAlliHospital(RequestContext context, RPCSpeedUpAlliHospital.Request request) {
        CrossUser user = context.getUser();
        AlliBattleUserLockManager.instance.lockUsers(user.getId());
        CrossUserArmy army = BattleUserService.instance.getUserArmy(user.getId());
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d hospital not extists", user.getId());
        Assertion.isFalse(army.isIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", user.getId());

        List<Reward> cost = Lists.newArrayList();
        int speedUpTime = AlliBattleHospitalManager
                .calcHealSpeedupCost(request.currentMojo, request.currentCount, army.getTimeLeft(), request.gid, request.level, request.count, request.useMojo, cost);

        army.speedUp(speedUpTime * Time.Second);
        BattleUserService.instance.updateUserArmy(army);

        request.costRecordId = 0L;
        request.costItems = RewardUtil.toList(cost);
        ItemRecordService.instance.addSuccessRecord(context.getCurrentWarId(), request);

        ScheduleEventManager.instance.submit(new FinishTreatmentEvent(user.getId(), army.getFinishTime()));

        RPCSpeedUpAlliHospital.Response response = new RPCSpeedUpAlliHospital.Response();
        response.innerReq = request;
        response.cost = RewardUtil.toList(cost);
        response.realmTaskSpeedUpTime = speedUpTime;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarDeclare.Response declareWar(RequestContext context, RPCCrossWarDeclare.Request request) {
        CrossUser user = context.getUser();

        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d not exists", user.getId());
        Assertion.isTrue(user.getAllianceId() > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        Assertion.isTrue(request.isAllianceLeader, RPCErrorType.ErrorDataError, "user %d not an alliance leader", user.getId());
        Assertion.isTrue(user.getAllianceId() != request.allianceId, RPCErrorType.ErrorDataError, "user %d not allowed to fight with himself", user.getId());

        Assertion.isTrue(request.declearTime * Time.Second >= Time.Hour * GlobalConf.instance.getAlliBattleDeclareTimeLimit() + Time.nowLong(), RPCErrorType.ErrorDeclareAlliBattleLimit1,
                "user %d not allowed to open alliancewar", user.getId());

        int attackRank = CrossRankManager.instance.getGlobalRank(user.getAllianceId());
        int defendRank = CrossRankManager.instance.getGlobalRank(request.allianceId);
        AllianceWarDeclareService.instance.declare(user.getId(), user.getAllianceId(), request.allianceId, request.declearTime * Time.Second, attackRank, defendRank);

        RPCCrossWarDeclare.Response response = new RPCCrossWarDeclare.Response();
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarShareReprotInfo.Response shareReportInfo(RequestContext context, RPCCrossWarShareReprotInfo.Request request) {
        AllianceWarReplay replay = AllianceWarReplayService.instance.getWarReplay(request.reportId);
        RPCCrossWarReportInfo.Response response = new RPCCrossWarReportInfo.Response();
        response = createWarReprotInfoResponse(replay.getWarId(), request.allianceId);

        AlliBattle declare = AllianceWarService.instance.getDeclare(request.reportId);

        ViewAlliBattleShareReportSimple extData = new ViewAlliBattleShareReportSimple();
        CrossAlliance atkAlli = AllianceWarService.instance.getCrossAlliance(declare.getAttackAllianceId());
        CrossAlliance defAlli = AllianceWarService.instance.getCrossAlliance(declare.getDefendAllianceId());
        extData.atkStr = "#" + atkAlli.getServerId() + " (" + atkAlli.getShortName() + ")" + atkAlli.getName();
        extData.defStr = "#" + defAlli.getServerId() + " (" + defAlli.getShortName() + ")" + defAlli.getName();
        extData.reportId = declare.getId();
        extData.win = declare.isAttackWin();

        RPCCrossWarShareReprotInfo.Response ret = new RPCCrossWarShareReprotInfo.Response();
        ret.info = response.info;
        ret.users = response.users;
        ret.levels = response.levels;
        ret.frameTime = response.frameTime;
        ret.totalTime = response.totalTime;
        ret.warType = response.warType;
        ret.innerReq = request;
        ret.extData = extData;
        return ret;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarReportInfo.Response getReportInfo(RequestContext context, RPCCrossWarReportInfo.Request request) {
        long warId = request.reportId;
        long allianceId = request.allianceId;
        AllianceWarReplay replay = AllianceWarReplayService.instance.getWarReplay(warId);
        Assertion.notNull(replay, RPCErrorType.ErrorAllianceBattleNoReplay, "replay:%s is null", warId);
        RPCCrossWarReportInfo.Response response = new RPCCrossWarReportInfo.Response();
        response = createWarReprotInfoResponse(warId, allianceId);
        response.innerReq = request;
        return response;

    }

    private RPCCrossWarReportInfo.Response createWarReprotInfoResponse(long warId, long leftAllianceId) {
        AllianceWarReplay replay = AllianceWarReplayService.instance.getWarReplayFromReadDbTool(warId);
        ViewAlliance selfAlli = leftAllianceId == replay.getAttackAlliance().id ? replay.getAttackAlliance() : replay.getDefenceAlliance();
        ViewAlliance enemyAlli = leftAllianceId == replay.getAttackAlliance().id ? replay.getDefenceAlliance() : replay.getAttackAlliance();

        Map<Long, ViewUserSimple> users = AllianceWarService.instance.createUserSimples(replay);

        List<ViewAlliBattleUpdateDataReplayRecord> updates = new ArrayList<ViewAlliBattleUpdateDataReplayRecord>();
        List<AllianceWarReplayRecord> recordList = AllianceWarReplayService.instance.getReplayRecordByWarIdFromReadDbTool(replay.getWarId());
        for (AllianceWarReplayRecord record : recordList) {
            updates.add(record.getRecord());
        }

        RPCCrossWarReportInfo.Response response = new RPCCrossWarReportInfo.Response();
        response.info = new ReportAllianceInfo();
        response.info.selfAlli = selfAlli;
        response.info.enemyAlli = enemyAlli;
        response.users = users;

        response.frameTime = AllianceWarConstantConfig.replay_frame_time;
        response.totalTime = (int) ((replay.getFinishTime() - replay.getStartTime()) / 1000);

        List<ViewAlliBattleReplayLevelInfo> levels = new ArrayList<ViewAlliBattleReplayLevelInfo>();
        ViewAlliBattleReplayLevelInfo levelInfo = new ViewAlliBattleReplayLevelInfo();
        levelInfo.configs = replay.getConf();
        ViewAlliBattleNodeContainer nodeContainer = replay.getNodeContainer();
        if (nodeContainer != null) {
            levelInfo.initialData = nodeContainer;
        } else {
            levelInfo.initialData = new ViewAlliBattleNodeContainer();
        }
        levelInfo.initialData.allianceId = selfAlli.id;
        levelInfo.initialData.warId = warId;
        levelInfo.initialData.warType = AlliBattleSyncType.battle.id();
        levelInfo.initialData.currentStage = 1;
        levelInfo.initialData.totalStage = 1;
        levelInfo.upates = updates;
        levelInfo.revert = replay.getAttackAlliance().id != leftAllianceId;
        levels.add(levelInfo);
        response.levels = levels;
        response.warType = AlliBattleSyncType.battle.id();

        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void quitAlliBattle(RequestContext context, RPCQuitAlliBattle.Request request) {
        CrossUser user = context.getUser();
        long currentWarId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
        WorldAllianceWarManager.instance.removeWarWatcher(currentWarId, user.getId());
    }

    @RPCMethodAnnotation(auth = false)
    public RPCAlliBattleHeartBeat.Response checkHeal(RequestContext context, RPCAlliBattleHeartBeat.Request request) {
        RPCAlliBattleHeartBeat.Response response = new RPCAlliBattleHeartBeat.Response();
        response.alliBattleServerId = AllianceWarConstantConfig.alli_battle_server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartbeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = AllianceWarConstantConfig.alli_battle_server_id;
        response.connectorId = request.connectorId;
        if (request.fromServerId != null && context.getIoSession() != null) {
            WorldServerManager.instance.setOnline(request.fromServerId, context.getIoSession());
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void reloadWar(RequestContext context, RPCAlliBattleReloadWar.Request request) {
        try {

            final long warId = request.warId;
            ScheduleEvent rmWarEvent = new ScheduleEvent() {
                @Override
                public void exec() {
                    AllianceWarService.instance.removeWar(warId);

                }
            };
            Future f = ScheduleEventManager.instance.exeuteEvent(rmWarEvent);
            f.get();

            Assertion.isTrue(rmWarEvent.isSuccess(), "remove war error %s", warId);

            ScheduleEvent startWarEvent = new ScheduleEvent() {

                @Override
                public void exec() {
                    AllianceWarService.instance.startWar(warId);
                }
            };

            f = ScheduleEventManager.instance.exeuteEvent(startWarEvent);
            f.get();
            Assertion.isTrue(startWarEvent.isSuccess(), "start war error warId:%s", warId);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }

    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarInfo.Response crossWarInfo(RequestContext context, RPCCrossWarInfo.Request request) {
        long allianceId = request.allianceId;
        Assertion.isTrue(allianceId > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance", allianceId);

        RPCCrossWarInfo.Response response = new RPCCrossWarInfo.Response();

        CrossAllianceExt ext = AllianceWarDeclareService.instance.findCrossAllianceExt(allianceId);
        if (ext != null) {
            response.globalRank = CrossRankManager.instance.getGlobalRank(allianceId);
            response.serverRank = CrossRankManager.instance.getServerRank(request.fromServerId, allianceId);
            response.battleScore = ext.getScore();
            response.winCount = ext.getWinCount();
            response.loseCount = ext.getLoseCount();

            if (ext.getStartTruce() > 0)
                response.startTruce = ext.getStartTruce();

            CrossAlliance ca = AllianceWarService.instance.getCrossAlliance(allianceId);
            if (ca != null) {
                response.alliancePower = ca.getPower();
            } else {
                response.alliancePower = 0L;
            }

            int starId = ExpeditionStarManager.getStarId(request.fromServerId);
            int minSvr = ExpeditionStarManager.getStarMinServer(starId);
            int maxSvr = ExpeditionStarManager.getStarMaxServer(starId);
            response.starRank = AllianceWarDeclareService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from "
                    + CrossAlliance.EntryTableName + " ca, " + CrossAllianceExt.EntryTableName + " cae where ca.id=cae.id and ca.server_id>=" + minSvr + " and ca.server_id<=" + maxSvr + " and score>"
                    + ext.getScore()) + 1;
        } else {
            response.globalRank = -1;
            response.starRank = -1;
        }

        String timeStr = "2016-06-10 12:00:00";
        String[] arr = timeStr.split(" ");
        int[] dateArr = GameUtility.convertStringArrayToIntArray(arr[0].split("-"));
        int[] timeArr = GameUtility.convertStringArrayToIntArray(arr[1].split(":"));
        long timeUTC = Time.getTimeUTC(dateArr, timeArr);
        response.timeStr = timeStr;
        response.timeUTC = (int) (timeUTC / 1000);
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarRefreshAlliance.Response crossWarRefreshAlliance(RequestContext context, RPCCrossWarRefreshAlliance.Request request) {
        CrossUser user = context.getUser();
        Assertion.isTrue(user.getAllianceId() > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        AllianceWarService.instance.updateFighterCount(user.getAllianceId());
        RPCCrossWarRefreshAlliance.Response response = new RPCCrossWarRefreshAlliance.Response();
        response.allianceList = new AllianceWarDeclareTimeService2().refreshAlliance(request.fromServerId, user.getAllianceId(), request.startTime * Time.Second);
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarSearchAlliance.Response crossWarSearchAlliance(RequestContext context, RPCCrossWarSearchAlliance.Request request) {
        CrossUser user = context.getUser();
        Assertion.isTrue(user.getAllianceId() > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance ", user.getId());
        AllianceWarService.instance.updateFighterCount(user.getAllianceId());
        RPCCrossWarSearchAlliance.Response response = new RPCCrossWarSearchAlliance.Response();
        if (Strings.isNullOrEmpty(request.keyword)) {
            return response;
        }
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("readDbTool");
        List<CrossAlliance> alliances = dbTool.queryList("select * from " + CrossAlliance.EntryTableName + " where name like '%" + request.keyword + "%' or short_name like '%" + request.keyword
                + "%'", CrossAlliance.class, new Object[] {});

        List<Long> defAllianceIds = Lists.newArrayList();
        for (CrossAlliance ca : alliances) {
            if (ca.isDemolish() || ca.isDismiss() || ca.getId() == user.getAllianceId())
                continue;

            if (AllianceWarService.instance.isLessThan120Day(user.getServerId())) { // atk小于120天
                if (AllianceWarService.instance.isLessThan120Day(ca.getServerId())) {// def小于120天

                } else {// def大于120天
                    continue;
                }
            } else {
                if (AllianceWarService.instance.isLessThan120Day(ca.getServerId())) {
                    continue;
                } else {
                    if (CrossRankManager.instance.isRankValid(user.getAllianceId(), ca.getId())) {

                    } else {
                        continue;
                    }
                }
            }
            defAllianceIds.add(ca.getId());
        }
        
        response.allianceList.addAll(new AllianceWarSearchService().searchAlliance(user.getAllianceId(), alliances));
        

        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarEnemyAlliance.Response crossWarEnemyAlliance(RequestContext context, RPCCrossWarEnemyAlliance.Request request) {
        RPCCrossWarEnemyAlliance.Response response = new RPCCrossWarEnemyAlliance.Response();
        CrossUser user = context.getUser();
        Assertion.isTrue(user.getAllianceId() > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getAllianceId());
        AllianceWarService.instance.updateFighterCount(user.getAllianceId());

        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<AlliBattle> resultMap = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where defend_alliance_id=? and win_alliance!=? order by declare_time desc", AlliBattle.class,
                new Object[] { user.getAllianceId(), user.getAllianceId() });
        Set<Long> valids = Sets.newHashSet();
        for (AlliBattle war : resultMap) {
            CrossAlliance ca = AllianceWarService.instance.getCrossAlliance(war.getAttackAllianceId());
            if (ca == null)
                continue;
            if (valids.size() >= 20 || valids.contains(war.getAttackAllianceId()) || war.getAttackAllianceId() == user.getAllianceId())
                continue;

            if (AllianceWarService.instance.isLessThan120Day(user.getServerId())) {
                if (AllianceWarService.instance.isLessThan120Day(ca.getServerId())) {

                } else {
                    continue;
                }
            } else {
                if (AllianceWarService.instance.isLessThan120Day(ca.getServerId())) {
                    continue;
                } else {

                }
            }

            ViewAlliance view = new ViewAlliance();
            view.serverId = ca.getServerId();
            view.id = ca.getId();
            view.name = ca.getName();
            view.shortName = ca.getShortName();
            view.flag = ca.getAllianceCustomFlagStr();
            view.power = ca.getPower();
            view.memberCount = ca.getMemberCount();
            view.crossWarScore = CrossRankManager.instance.getGlobalScore(ca.getId());
            view.crossWarRank = CrossRankManager.instance.getGlobalRank(ca.getId());
            view.crossWarTime = war.getDeclareTimeInt();

            valids.add(ca.getId());
            response.allianceList.add(view);
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarTruce.Response crossWarTruce(RequestContext context, RPCCrossWarTruce.Request request) {
        CrossUser user = context.getUser();
        Assertion.isTrue(user.getAllianceId() > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());
        Assertion.isTrue(request.isAllianceLeader, RPCErrorType.ErrorDataError, "user %d not an alliance leader", user.getId());

        AllianceWarService.instance.setTruceTime(user.getAllianceId(), request.time);

        // 推送休战时间给联盟中其他玩家
        RPCCrossWarTruce.Response response = new RPCCrossWarTruce.Response();
        response.time = request.time;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarReportList.Response crossWarReportList(RequestContext context, RPCCrossWarReportList.Request request) {
        CrossUser user = context.getUser();

        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        RPCCrossWarReportList.Response response = new RPCCrossWarReportList.Response();
        List<AlliBattle> declares = dbTool.queryList("select * from " + AlliBattle.EntryTableName
                + " where (attack_alliance_id=? or defend_alliance_id=?) and win_alliance <> 0 and is_replay_delete = 0 order by declare_time desc", AlliBattle.class, new Object[] {
                user.getAllianceId(), user.getAllianceId() });
        for (AlliBattle declare : declares) {
            long enemyAlliance = declare.getAttackAllianceId() == user.getAllianceId() ? declare.getDefendAllianceId() : declare.getAttackAllianceId();
            CrossAlliance ca = AllianceWarService.instance.getCrossAlliance(enemyAlliance);
            if (ca != null) {
                ViewCrossWarReportSimple simple = new ViewCrossWarReportSimple();
                simple.reportId = declare.getId();
                simple.attack = user.getAllianceId() == declare.getAttackAllianceId();
                simple.win = user.getAllianceId() == declare.getWinAlliance();
                simple.score = declare.getAttackAllianceId() == user.getAllianceId() ? declare.getAttackChangeScore() : declare.getDefendChangeScore();
                simple.time = declare.getEndTimeInt();
                simple.serverId = ca.getServerId();
                simple.allianceId = ca.getId();
                simple.allianceName = ca.getName();
                simple.allianceShortName = ca.getShortName();

                response.reports.add(simple);
            }

        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarScoreRankBoard.Response crossWarScoreRankBoard(RequestContext context, RPCCrossWarScoreRankBoard.Request request) {
        CrossUser user = context.getUser();
        Assertion.isTrue(user.getAllianceId() > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        RPCCrossWarScoreRankBoard.Response response = new RPCCrossWarScoreRankBoard.Response();
        int rank = 1;
        List<Long> allianceList = Lists.newArrayList();
//        if (request.star != null && request.star == 1) {
//            int starId = ExpeditionStarManager.getStarId(request.fromServerId);
//            int minSvr = ExpeditionStarManager.getStarMinServer(starId);
//            int maxSvr = ExpeditionStarManager.getStarMaxServer(starId);
//            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
//            allianceList = dbTool.getJdbcTemplate().queryForList(
//                    "select id from " + CrossAlliance.EntryTableName + " ca, " + CrossAllianceExt.EntryTableName + " cae where ca.id=cae.id and ca.server_id>=" + minSvr + " and ca.server_id<="
//                            + maxSvr + " and ca.dismiss=0 order by cae.score desc limit 100", Long.class);
//        } else {
//            allianceList = CrossRankManager.instance.topN(100);
//        }
        allianceList = CrossRankManager.instance.topN(100);
        for (long allianceId : allianceList) {
            CrossAlliance ca = AllianceWarService.instance.getCrossAlliance(allianceId);
            if (ca != null) {
                ViewAlliance view = new ViewAlliance();
                view.id = ca.getId();
                view.shortName = ca.getShortName();
                view.name = ca.getName();
                view.flag = ca.getAllianceCustomFlagStr();
                view.serverId = ca.getServerId();
                view.crossWarRank = rank;
                view.crossWarScore = CrossRankManager.instance.getGlobalScore(allianceId);
                if (user.getAllianceId() == allianceId) {
                    response.selfRank = rank;
                }
                response.ranks.add(view);
                rank++;
            }
        }

        if (response.selfRank == null || response.selfRank == 0) {
            response.selfRank = CrossRankManager.instance.getGlobalRank(user.getAllianceId());
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetAlliBattleReport.Response getAlliBattleReport(RequestContext context, RPCGetAlliBattleReport.Request request) {
        RPCGetAlliBattleReport.Response response = new RPCGetAlliBattleReport.Response();
        AlliBattleReport battleReport = AllianceWarBattleResultService.instance.findById(request.id);
        Assertion.notNull(battleReport, RPCErrorType.ErrorBattleRecordExpired, "battle report %d expired", request.id);
        BattleData data = null;
        try {
            data = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
        } catch (IOException e) {
            throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
        }
        response.battleReport = data;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossWarDeclareInfo.Response crossWarDeclareInfo(RequestContext context, RPCCrossWarDeclareInfo.Request request) {
        CrossUser user = context.getUser();
        Assertion.isTrue(user.getAllianceId() > 0, RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        AlliBattle war = AllianceWarService.instance.getDeclare(request.declareId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "war %d not exists", request.declareId);

        long allianceId = war.getAttackAllianceId() != user.getAllianceId() ? war.getAttackAllianceId() : war.getDefendAllianceId();
        CrossAlliance ca = BattleUserService.instance.getAlliance(allianceId);
        Assertion.notNull(ca, RPCErrorType.ErrorDataError, "war %d not exists", request.declareId);

        ViewAlliance view = new ViewAlliance();
        view.id = ca.getId();
        view.serverId = ca.getServerId();
        view.shortName = ca.getShortName();
        view.name = ca.getName();
        view.crossWarRank = CrossRankManager.instance.getGlobalRank(ca.getId());
        view.crossWarScore = CrossRankManager.instance.getGlobalScore(ca.getId());
        view.memberCount = ca.getMemberCount();
        view.power = ca.getPower();
        view.crossWarTime = war.getDeclareTimeInt();

        RPCCrossWarDeclareInfo.Response response = new RPCCrossWarDeclareInfo.Response();
        response.war = view;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWatcherSyncAlliBattle.Response watcherSyncAlliBattle(RequestContext context, RPCWatcherSyncAlliBattle.Request request) {
        long warId = context.getCurrentWarId();
        Assertion.isTrue(warId > 0, RPCErrorType.ErrorDataError, "watcher:%s,warId:%s is null", request.userId, request.warId);
        WorldWatchingBattle watchBattle = WorldWatchingBattleManager.instance.getWatchingBattleWrite(warId);
        Assertion.notNull(watchBattle, RPCErrorType.ErrorAllianceWarInvalid, "watcher:%s,warId:%s is null", request.userId, request.warId);
        WorldWatchingBattleManager.instance.addWatchServer(warId, context.getWatchServer());
        watchBattle.update();
        RPCWatcherSyncAlliBattle.Response response = AlliBattleSnapService.instance.getCurrentReplayBattle(watchBattle);
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWatcherEnterAlliBattle.Response watcherEnterAlliBattle(RequestContext context, RPCWatcherEnterAlliBattle.Request request) {
        long warId = context.getCurrentWarId();
        Assertion.isTrue(warId > 0, RPCErrorType.ErrorDataError, "watcher:%s,warId:%s is null", request.userId, request.warId);

        WorldWatchingBattle watchBattle = WorldWatchingBattleManager.instance.getWatchingBattleWrite(warId);
        Assertion.notNull(watchBattle, RPCErrorType.ErrorDataError, "watcherBattle is null war:%s", warId);

        WorldWatchingBattleManager.instance.addWatchServer(warId, context.getWatchServer());

        AlliBattle battle = AllianceWarService.instance.getDeclare(watchBattle.getId());
        if (battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        AllianceWarMapConf mapConf = AllianceWarConfManager.instance.getMapConfByIndex(battle.getMapIndex());
        if (mapConf == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        RPCWatcherEnterAlliBattle.Response response = new RPCWatcherEnterAlliBattle.Response();
        response.mapConf = mapConf;
        // TODO 如果有支持的一方,那么就按照支持的一方算
        response.revert = false;
        response.innerReq = request;

        response.info = new ReportAllianceInfo();
        response.info.selfAlli = ViewService.instance.createViewAlliance(watchBattle.getAttackAllianceId());
        response.info.enemyAlli = ViewService.instance.createViewAlliance(watchBattle.getDefenceAllianceId());
        response.users = CacheService.instance.getAllianceWarUserMap(battle);
        return response;

    }

    @RPCMethodAnnotation(auth = false)
    public RPCEnterAlliBattle.Response enterAlliBattle(RequestContext context, RPCEnterAlliBattle.Request request) {
        CrossUser user = context.getUser();
        long currentWarId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
        Assertion
                .isTrue(currentWarId > 0, RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is  null userId:%d,allianceId:%d,currentWar:%s", user.getId(), user.getAllianceId(), currentWarId);
        if (request.warId != null && currentWarId != request.warId) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is expired userId:%d,allianceId:%d,currentWarId:%s,requestWarId:%s", user.getId(), user
                    .getAllianceId(), currentWarId, request.warId);
        }
        Assertion.isTrue(request.warId == null || request.warId == 0 || currentWarId == request.warId, RPCErrorType.ErrorAllianceWarInvalid, "userId:%d,allianceId:%d,requestWar:%s,serverwar:%s", user
                .getId(), user.getAllianceId(), request.warId, currentWarId);
        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        if (war == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceWarInvalid);
        }
        AllianceWarService.instance.addFighterToWar(currentWarId, user.getAllianceId(), user.getId());
        AlliBattle battle = AllianceWarService.instance.getDeclare(war.getId());
        if (battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        AllianceWarMapConf mapConf = AllianceWarConfManager.instance.getMapConfByIndex(battle.getMapIndex());
        if (mapConf == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        RPCEnterAlliBattle.Response response = new RPCEnterAlliBattle.Response();
        response.mapConf = mapConf;
        response.revert = war.getAttackAllianceId() != user.getAllianceId();
        response.innerReq = request;

        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetKillEnemyRankBoard.Response getKillEnemyRankBoard(RequestContext context, RPCGetKillEnemyRankBoard.Request request) {
        CrossUser user = context.getUser();

        return createKillEnemyRankBoard(user, request.warId);
    }

    static public RPCGetKillEnemyRankBoard.Response createKillEnemyRankBoard(CrossUser user, long warId) {
        RPCGetKillEnemyRankBoard.Response response = new RPCGetKillEnemyRankBoard.Response();
        Map<Long, Integer> scoreMap = Maps.newHashMap();
        List<CrossUserWar> wars = AllianceWarService.instance.getWarUserListFromReadDbTool(warId);
        scoreMap.put(user.getId(), 0);
        for (CrossUserWar war : wars) {
            int score = AlliBattleScoreManager.calcKillScore(war.getKilledLevelCount());
            if (scoreMap.containsKey(war.getUserId())) {
                scoreMap.put(war.getUserId(), scoreMap.get(war.getUserId()) + score);
            } else {
                scoreMap.put(war.getUserId(), score);
            }
        }
        KillEnemyRanking ranking = new KillEnemyRanking();
        for (Entry<Long, Integer> ent : scoreMap.entrySet()) {
            ranking.recordRanking(ent.getKey(), ent.getValue());
        }

        List<RankUnit> units = ranking.getAll();
        List<Long> allUser = new ArrayList<Long>();
        for (RankUnit unit : units) {
            allUser.add(unit.getId());

        }
        Map<Long, CrossUser> allUserMap = BattleUserService.instance.getUserMapByReadDbTool(allUser);

        Map<Long, CrossAlliance> allAlliMap = BattleUserService.instance.getCrossAllianceByReadDbTool(allUserMap);

        int index = 0;
        for (RankUnit unit : units) {
            CrossUser cu = allUserMap.get(unit.getId());
            if (cu == null)
                continue;

            CrossAlliance ca = allAlliMap.get(cu.getAllianceId());
            if (ca == null)
                continue;

            ViewUserSimple vus = new ViewUserSimple();
            vus.id = cu.getId();
            vus.name = cu.getName();
            vus.language = cu.getLanguage().id();
            vus.icon = cu.getSystemIcon();
            vus.customIcon = cu.getCustomIcon();
            vus.serverId = cu.getServerId();
            vus.allianceId = ca.getId();
            vus.allianceFullName = ca.getName();
            vus.allianceShortName = ca.getShortName();
            vus.allianceFlag = ca.getAllianceCustomFlagStr();

            vus.commonRankIndex = index;
            vus.commnRankScore = unit.getScore();
            if (unit.getId() == user.getId()) {
                response.selfRank = vus;
            }
            response.ranks.add(vus);
            index++;
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void barrageAlliBattle(RequestContext context, RPCBarrageAlliBattle.Request request) {
        WorldWatchingBattle watchBattle = WorldWatchingBattleManager.instance.getWatchingBattleRead(request.warId);
        Assertion.notNull(watchBattle, RPCErrorType.ErrorDataError, "barrage %d alli_battle error", request.warId);
        List<Integer> watchServers = watchBattle.getWatcherServers();
        for (int serverId : watchServers) {
            RPCBarrageAlliBattle.Response msg = new RPCBarrageAlliBattle.Response();
            msg.userId = request.userId;
            msg.texts.add(request.userId.toString());
            msg.texts.add(request.text);
            msg.warId = request.warId;
            msg.sid = request.commonRequest.sid;
            msg.success = true;
            WorldMessageManager.instance.sendServerMessage(msg, serverId);
        }
    }

}
