package com.camelgames.doomsdayserver.raid;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.AllianceHospitalManager;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveBattleReport;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidFlagUser;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplay;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplayRecord;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplayScene;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.AllianceRaidConfManager;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.BattleFieldNodeConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCancelMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportInfo.Request;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCEnterAlliBattle;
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
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCTransferAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUnWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ReportAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleReplayLevelInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleService;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveMarchingService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidProtectManager;
import com.camelgames.doomsdayserver.raid.schedule.FinishAllianceRaidHealEvent;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AlliBattleItemService;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

public class AllianceRaidHandlerHelper {

    public static void enterAlliBattle(RequestContext context, RPCEnterAlliBattle.Request request) {
        UserInfo user = context.getUser();
        WorldAllianceRaid war = checkRaidValid(user, request.warId);
        tryToLockRandomNode(war);

        AllianceWarMapConf mapConf = AllianceRaidConfManager.instance.getMapConf(war.getConfId(), war.getMapIndex());

        RPCEnterAlliBattle.Response response = new RPCEnterAlliBattle.Response();
        response.mapConf = mapConf;
        response.revert = false;

        UserInfoExt userExt = AccountExtService.instance.findUserInfoExt(user.getId());
        userExt.enterBattleFieldSyncType(AlliBattleSyncType.raid, war.getId());
        AccountExtService.instance.update(userExt);
        
        BattlePassService.instance.asynRecord(user, BattlePassTaskType.AllianceRaid, 1);
        send(response, context);
    }

    public static void syncAlliBattle(RequestContext context, RPCSyncAlliBattle.Request request) {
        // 有人进场
        // 向所有联盟成员广播
        UserInfo user = context.getUser();
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getAllianceCurrentWar(user.getAllianceId());

        Assertion.isTrue(war != null, RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is  null userId:%d,allianceId:%d", user.getId(), user.getAllianceId());
        if (request.warId != null && war.getId() != request.warId) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is expired userId:%d,allianceId:%d,currentWarId:%s,requestWarId:%s", user.getId(), user
                    .getAllianceId(), war.getId(), request.warId);
        }

        Assertion.isTrue(request.warId == null || request.warId == 0 || war.getId() == request.warId, RPCErrorType.ErrorAllianceWarInvalid, "userId:%d,allianceId:%d,requestWar:%s,serverwar:%s", user
                .getId(), user.getAllianceId(), request.warId, war.getId());

        checkRaidValid(user, request.warId);

        tryToLockRandomNode(war);

        RPCSyncAlliBattle.Response response = AlliancePveWarService.instance.createSyncAlliBattleResponse(user, war);
        UserInfoExt userExtra = AccountExtService.instance.findUserInfoExt(user.getId());
        userExtra.enterBattleFieldSyncType(AlliBattleSyncType.raid, war.getId());

        send(response, context);
    }

    public static void backHomeAlliBattle(RequestContext context, RPCBackHomeAlliBattle.Request request) {
        // UserInfo user = context.getUser();
        // checkRaidValid(user);
        //
        // AlliPveTroopInfo troop =
        // AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
        // Assertion.notNull(troop, RPCErrorType.ErrorDataError, "no troop
        // userId:%s", user.getId());
        // long homeNodeId =
        // AlliancePveWarService.instance.getHeadQuarterNode(user.getId(),
        // troop.getWarId());
        // AlliPveBattleLogic.instance.lockNodes(homeNodeId,
        // troop.getToNodeId(), troop.getFromNodeId());
        // BattleFieldMarch marchingTroop =
        // AlliPveBattleLogic.instance.getWriteTroop(troop.getBattleUnitId());
        // Assertion.isNull(marchingTroop, RPCErrorType.ErrorDataError,
        // "backhome error userId:%s has marchingTroop", user.getId());
        // Assertion.isTrue(troop.getTroopStatus() == TroopStatus.stay,
        // RPCErrorType.ErrorDataError, "backhome error userId:%s
        // troopStatus:%s", user.getId(), troop.getStatus());
        //
        // AlliPveMarchingService.instance.goHome(user.getId(), troop.getId());
        // send(new RPCBackHomeAlliBattle.Response(), context);
        send(new RPCBackHomeAlliBattle.Response(), context);
    }

    public static WorldAllianceRaid checkRaidValid(UserInfo user, Long warId) {
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getAllianceCurrentWar(user.getAllianceId());
        Assertion.isTrue(war != null, RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is  null userId:%d,allianceId:%d", user.getId(), user.getAllianceId());
        if (warId != null && warId > 0) {
            Assertion.isTrue(war.getId() == warId, RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is  null userId:%d,allianceId:%d", user.getId(), user.getAllianceId());
        }
        return war;
    }

    public static void cancelMoveAlliBattle(RequestContext context, RPCCancelMoveAlliBattle.Request request) {
        UserInfo user = context.getUser();
        checkRaidValid(user, context.getBattleFieldWarId());
        AlliPveMarchingService.instance.withdraw(user.getId());

        List<Reward> cost = AlliBattleItemService.instance.getCostItem(user, request.useMojo, request.gid, request.level, request.count);
        RewardService.getInstance().pay(user, cost);
        fillCostRequest(request, user, cost);

        RPCCancelMoveAlliBattle.Response response = new RPCCancelMoveAlliBattle.Response();
        send(response, context);
    }

    public static void healAlliBattle(RequestContext context, RPCHealAlliBattle.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);
        List<BuildingProduction> prods = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : treatment.entrySet()) {
            prods.add(new BuildingProduction(ent.getKey(), ent.getValue()));
        }

        AllianceRaidArmy army = AllianceRaidArmyService.instance.getRaidArmy(user.getId());
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d not join an alliance raid", user.getId());
        Assertion.isTrue(army.enoughWoundedSolider(treatment), RPCErrorType.ErrorDataError, "");
        Assertion.isTrue(army.isIdle(), RPCErrorType.ErrorDataError, "hospital produce time not finished");

        List<Reward> cost = Lists.newArrayList();
        long useTime = AllianceHospitalManager.calcHealCost(user, prods, request.directComplete, cost);
        RewardService.getInstance().pay(user, cost);
        fillCostRequest(request, user, cost);

        army.removeWounded(treatment);
        army.setTreatmentSoldier(treatment);
        army.setFinishTime(Time.nowLong() + useTime * Time.Second);

        FinishAllianceRaidHealEvent event = new FinishAllianceRaidHealEvent(army.getWarId(), army.getUserId(), army.getFinishTime());
        if (request.directComplete) {
            AllianceRaidArmyService.instance.updateOnly(army);
            event.exec();

            UserRealmTaskService.instance.recordLog(army.getUserId(), RealmTaskType.SpeedUp, (int) useTime / 60);
            AllianceBountyActivityManager.instance.recordBounty(army.getUserId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), (int) useTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(army.getUserId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, (int) useTime / 60);
            //黑五加速
            ConnectLineActivityService.instance.recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP.id(), (int) useTime / 60);
            BigHitActivityService.instance.recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP.id(), (int) useTime / 60);

            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP.id(), (int) useTime / 60);
            BuildActivityService.instance.recordTask(army.getUserId(), TaskTypeEnum.SPEED_UP, (int) useTime / 60);
            ActivityService.instance.recordAnniCakeTask(army.getUserId(), TaskTypeEnum.SPEED_UP, (int) useTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP, (int) useTime / 60);
            ExpeditionWarPrepareService.instance.recordPrepareTask(army.getUserId(), TaskTypeEnum.SPEED_UP, (int) useTime / 60);
        } else {
            AllianceRaidArmyService.instance.update(army);
            ScheduleEventManager.instance.submit(event);
        }

        RPCHealAlliBattle.Response resp = new RPCHealAlliBattle.Response();

        send(resp, context);
    }

    public static void joinAlliBattle(RequestContext context, RPCJoinAlliBattle.Request request) {
        UserInfo user = context.getUser();
        RPCJoinAlliBattle.Response response = joinBattle(user, context.getBattleFieldWarId());
        send(response, context);
    }

    public static RPCJoinAlliBattle.Response joinBattle(UserInfo user, Long warId) {
        AllianceRaidArmyService.instance.checkJoin(user.getAllianceId(), user.getId());

        WorldAllianceRaid raid = checkRaidValid(user, warId);
        tryToLockRandomNode(raid);

        Map<Integer, Integer> soliders = ArmyService.instance.getUserArmySoldiers(user.getId());
        Map<Integer, Integer> techs = GameUtility.convertIntListToMap(BattleService.instance.getBattleEffects(user.getId(), true));
        AllianceRaidArmy army = AllianceRaidArmyService.instance.getRaidArmy(user.getId());
        if (army == null) {
            army = new AllianceRaidArmy();
            army.setUserId(user.getId());
            army.setAllianceId(user.getAllianceId());
            army.setWarId(raid.getId());
            army.setGarrisonSoldier(soliders);
            army.setBattleTechs(techs);
            army.setTitanBattleInfo(TitanService.instance.getTitanBattleInfo(user.getId()));
            army.setFighterTech(FighterService.instance.getAllFighterSkillEffect(user.getId(), FighterSkillType.passive));
            army.setFighterBattleInfo(FighterService.instance.getAllFighterSkillEffect(user.getId(), FighterSkillType.active));
            AllianceRaidArmyService.instance.create(army);
        } else {
            if (raid.getId() != army.getWarId()) {
                army.reset();
                army.setUserId(user.getId());
                army.setAllianceId(user.getAllianceId());
                army.setWarId(raid.getId());
                army.setGarrisonSoldier(soliders);
                army.setBattleTechs(techs);
                army.setTitanBattleInfo(TitanService.instance.getTitanBattleInfo(user.getId()));
                army.setFighterTech(FighterService.instance.getAllFighterSkillEffect(user.getId(), FighterSkillType.passive));
                army.setFighterBattleInfo(FighterService.instance.getAllFighterSkillEffect(user.getId(), FighterSkillType.active));
                AllianceRaidArmyService.instance.update(army);
            }
        }
        AllianceRaidFlagService.instance.createUserFlag(army);

        AllianceRaid raidInfo = AllianceRaidService.instance.getRaidById(raid.getId());
        AllianceRaidProtectManager.protect(raidInfo, user.getId());

        AlliPveTroopInfo userTroop = AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
        if (userTroop != null) {
            WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getReadRaid(userTroop.getWarId());
            Assertion.isTrue(war == null, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,allianceId:%s,warId:%s has more than one allianceWar", user.getId(), user.getAllianceId(), userTroop
                    .getWarId());
            AlliPveTroopService.instance.deleteTroop(userTroop);
        }

        userTroop = AlliPveTroopService.instance.createTroop(user, raid.getId());

        TroopService.instance.addMarchLog(user.getId(), "join_raid", 0, 0);

        RPCJoinAlliBattle.Response response = new RPCJoinAlliBattle.Response();
        response.userData = ViewService.instance.createBattleUpdateUserData(army);
        response.joinUserId = user.getId();
        return response;
    }

    public static void moveAlliBattle(RequestContext context, RPCMoveAlliBattle.Request request) {
        int nodeIndex = request.toConfNodeIndex;
        UserInfo user = context.getUser();
        WorldAllianceRaid war = checkRaidValid(user, context.getBattleFieldWarId());

        doMove(nodeIndex, user, war, null, MarchType.move);
        send(new RPCMoveAlliBattle.Response(), context);
    }

    public static void doMove(int nodeIndex, UserInfo user, WorldAllianceRaid war, Set<Integer> transferNodes, MarchType marchType) {
        Assertion.isTrue(war.getStartTime() <= Time.nowLong(), RPCErrorType.ErrorAlliBattleNotStart, "userId:%d, warId:%d, not start, startTime:%d, currentTime:%d", user.getId(), war.getId(), war
                .getStartTime(), Time.nowLong());

        // 锁点,保证串行操作
        AlliPveTroopInfo userTroop = AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
        long toNode = BattleFieldMapNode.toId(war.getId(), nodeIndex, war.getMapIndex());
        long currentNodeId = userTroop.getToNodeId();
        AlliPveBattleLogic.instance.lockNodes(currentNodeId, toNode);
        BattleFieldMapNode fromNode = AlliPveBattleLogic.instance.getReadNode(currentNodeId);
        Assertion.notNull(fromNode, RPCErrorType.ErrorDataError, "war:%s is invalid ", war.getId());

        Assertion.isFalse(fromNode.isInBattle(), RPCErrorType.ErrorDataError, "error node in battle nodeId:%s,userId:%s", fromNode.getId(), user.getId());

        Assertion.isTrue(fromNode.inDefencingTroop(userTroop.getId()), RPCErrorType.ErrorDataError, "moveAlliBattle error user:%s not in node:%s defenceTroops", user.getId(), currentNodeId);
        Assertion.isTrue(userTroop.isValid(), RPCErrorType.ErrorDataError, "moveAlliBattle error warId:%s,userId:%s,troop is invalid", war.getId(), user.getId());

        Assertion.isFalse(BattleFieldMapNode.toNodeIndex(currentNodeId) == nodeIndex, RPCErrorType.ErrorDataError, "userId:%d,warId:%s,fromNode:%s,toNodeIndex:%s", user.getId(), war.getId(),
                currentNodeId, nodeIndex);

        if (transferNodes != null && transferNodes.size() > 0) {
            Assertion.isTrue(transferNodes.contains(nodeIndex), RPCErrorType.ErrorDataError, "transfer error userId:%s,nodeId:%s,troopId:%s,toNode:%s,validNodes:%s", user.getId(), currentNodeId,
                    userTroop.getId(), nodeIndex, JsonUtils.toString(transferNodes));
        } else {
            Assertion.isTrue(BattleFieldNodeConfManager.instance.isAdjacent(BattleFieldMapNode.toNodeIndex(currentNodeId), nodeIndex, war.getMapIndex()), RPCErrorType.ErrorDataError,
                    "userId:%s,warId:%s,fromNode:%s,toNodeIndex:%s", user.getId(), war.getId(), currentNodeId, nodeIndex);
        }

        AllianceWarNodeConf conf = BattleFieldNodeConfManager.instance.getConf(nodeIndex, war.getMapIndex());
        AlliPveBattleLogic.instance.startMarch(userTroop, userTroop.getToNodeId(), BattleFieldMapNode.toId(war.getId(), conf.getIndex(), war.getMapIndex()), marchType);
    }

    public static void sendAlliBattle(RequestContext context, RPCSendAlliBattle.Request request) {
        UserInfo user = context.getUser();
        sendAlliRaidBattle(request, user);

        send(new RPCSendAlliBattle.Response(), context);
    }

    public static void sendAlliRaidBattle(RPCSendAlliBattle.Request request, UserInfo user) {
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getAllianceCurrentWar(user.getAllianceId());
        Assertion.isTrue(war != null, RPCErrorType.ErrorAllianceWarInvalid, "userId:%s,allianceId:%s no valid alliancewar", user.getId(), user.getAllianceId());
        // 检查盟战是否开启
        Assertion.isTrue(war != null, RPCErrorType.ErrorDataError, "war is invalid warId:%s,startTime:%s", war, war == null ? "null" : war.getStartTime());

        // 向军队里加兵
        List<Integer> soldiers = request.soldiers;

        int soliderPop = 0;
        Map<Integer, Integer> temp = GameUtility.convertIntListToMap(soldiers);
        Map<Integer, Integer> newMap = new HashMap<Integer, Integer>();
        for (int k : temp.keySet()) {
            if (GlobalType.isTitan(k) || GlobalType.isFighter(k)) {
                newMap.put(k, 1);
            } else {
                if(!GlobalType.isZombieSolider(k)) {
                    soliderPop += WarriorConfManager.getInstance().getWarriorPopulation(temp.get(k))*temp.get(k);
                }
                newMap.put(k, temp.get(k));
            }
        }
        soldiers = GameUtility.convertMapToIntList(newMap);

        int troopSoldierLimit = TroopService.instance.getTroopSoliderCountLimit(user);

        Assertion.isTrue(soliderPop <= troopSoldierLimit, RPCErrorType.ErrorTroopSoliderLimit, "user %d troop count is %d greater than max limit %d", user.getId(), soliderPop, troopSoldierLimit);

        // 必须在大本营
        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
        boolean isBeforeValid = troop.isValid();
        long userHeadQuarter = AlliancePveWarService.instance.getHeadQuarterNode(user.getId(), troop.getWarId());

        if (troop.isValid()) {
            Assertion.isTrue(troop.getToNodeId() == userHeadQuarter, RPCErrorType.ErrorDataError, "userId:%s,allianceId:%s,currentHome:%s,head:%s", user.getId(), user.getAllianceId(), troop
                    .getToNodeId(), userHeadQuarter);
            Assertion.isTrue(troop.getTroopStatus() == TroopStatus.stay, RPCErrorType.ErrorDataError, "troop is in battle userId:%s,troopId:%s", user.getId(), troop.getId());
        }

        // 不会锁定两种资源,防止死锁
        AlliPveBattleLogic.instance.lockNodes(userHeadQuarter);
        BattleFieldMapNode mapNode = AlliPveBattleLogic.instance.getWriteNode(userHeadQuarter);
        Assertion.notNull(mapNode, RPCErrorType.ErrorDataError, "war:%s is invalid ", war.getId());
        if (mapNode.isInBattle()) {
            // 处理如果军队处于战斗状态中
            Assertion.isFalse(mapNode.hasTroopId(troop.getId()), RPCErrorType.ErrorDataError, "user in troop userId:%s,troopId:%s", user.getId(), troop.getId());
        }

        AllianceRaidArmy army = AllianceRaidArmyService.instance.getRaidArmy(user.getId());
        army.addGarrisonSoldier(troop.getSoldiers());
        Assertion.isTrue(army.hasSoldier(soldiers), RPCErrorType.ErrorDataError, "userId:%s,allianceId:%s,sldparam:%s,userSld:%s", user.getId(), user.getAllianceId(), JsonUtils.toString(soldiers),
                JsonUtils.toString(army.getGarrisonSoldier()));

        army.sendSoldier(soldiers);
        troop.setSoldiers(new HashMap<Integer, Integer>());
        troop.addSodier(soldiers);
        FighterService.instance.checkFighterCount(user, troop.getSoldiers(), request.fighterId);
        if (request.fighterId != null) {
            troop.setFighterId(request.fighterId);
            troop.setFighterAdvanceLevel(FighterService.instance.getFighterAdvanceLevel(user.getId(), request.fighterId));
            troop.setFighterSkinGid(FighterService.instance.getFighterSkinGid(user.getId(), request.fighterId));
        }
        AlliPveTroopService.instance.update(troop);
        AllianceRaidArmyService.instance.update(army);

        if (!isBeforeValid) {
            troop.setFromNodeId(userHeadQuarter);
            troop.setToNodeId(userHeadQuarter);
            troop.setValid(true);
            AlliPveTroopService.instance.update(troop);
            // 将军队加入node
            LoggerService.debug("sendAlliBattle arrive node troopId:{},nodeId:{}", troop.getId(), troop.getToNodeId());
            AlliPveMarchingService.instance.arriveNode(troop);
        } else {
            List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(war.getId());
            WorldMessageManager.instance.send(allPlayers, BattleFieldViewService.instance.createAddTroopUpdateData(BattleFieldMapNode.toNodeIndex(userHeadQuarter), troop));
        }
    }

    public static void speedUpAlliBattle(RequestContext context, RPCSpeedUpAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AlliPveTroopInfo troopInfo = AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
        WorldAllianceRaid war = checkRaidValid(user, context.getBattleFieldWarId());
        tryToLockRandomNode(war);

        List<Reward> cost = AlliBattleItemService.instance.getCostItem(user, request.useMojo, request.gid, request.level, request.count);
        RewardService.getInstance().pay(user, cost);

        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(request.gid, request.level);
        float value = (float) Math.pow(1 - conf.getEffectValue1() / 1000.0f, request.count);
        long timeLeft = (long) (troopInfo.getTimeLeft() * value);
        long marchTime = troopInfo.getMarchTime() - troopInfo.getTimeLeft() + timeLeft;

        AlliPveTroopService.instance.speedUpTroop(troopInfo, timeLeft, marchTime);

        RPCSpeedUpAlliBattle.Response response = new RPCSpeedUpAlliBattle.Response();

        BattleFieldMapNode node = AlliPveBattleLogic.instance.getReadNode(troopInfo.getToNodeId());
        AlliPveMarchingService.instance.sendAlliBattleAddTroopMessage(node, troopInfo);
        send(response, context);
    }

    // 方法只能用于只锁一个点的地方
    // 可能超过两个点的地方不能用这个方法
    private static void tryToLockRandomNode(WorldAllianceRaid war) {
        List<Long> allNodes = war.getAllNodeIds();
        long randNodeId = allNodes.get(MathUtils.randomInt(allNodes.size()));
        BattleFieldMapNode mapNode = AlliPveBattleLogic.instance.getWriteNode(randNodeId);
        Assertion.notNull(mapNode, RPCErrorType.ErrorDataError, "war:%s is invalid ", war.getId());
    }

    public static void spyAlliBattle(RequestContext context, RPCSpyAlliBattle.Request request) {

    }

    public static void unWatchAlliBattle(RequestContext context, RPCUnWatchAlliBattle.Request request) {
        UserInfo user = context.getUser();
        int confNodeIndex = request.confNodeIndex;
        WorldAllianceRaid war = checkRaidValid(user, context.getBattleFieldWarId());
        BattleFieldMapNode mapNode = AlliPveBattleLogic.instance.getReadNode(BattleFieldMapNode.toId(war.getId(), confNodeIndex, war.getMapIndex()));
        Assertion.isTrue(mapNode != null, RPCErrorType.ErrorDataError, "mapNode conf:%s is null,warId:%s ", confNodeIndex, war.getId());

        BattlefieldNodeBattle battle = AlliPveBattleLogic.instance.getBattleRead(mapNode.getBattleId());
        if (battle != null) {
            AlliPveBattleLogic.instance.removeNodeBattleWatcherUser(battle.getId(), user.getId());
        }
        RPCUnWatchAlliBattle.Response response = new RPCUnWatchAlliBattle.Response();
        send(response, context);
    }

    public static void updateAlliBattle(RequestContext context, RPCUpdateAlliBattle.Request request) {

    }

    public static void watchAlliBattle(RequestContext context, RPCWatchAlliBattle.Request request) {
        UserInfo user = context.getUser();
        int confNodeIndex = request.confNodeIndex;
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getAllianceCurrentWar(user.getAllianceId());
        Assertion.isTrue(war != null, RPCErrorType.ErrorAllianceBattleAlreadyEnd, "current warId is  null userId:%d,allianceId:%d", user.getId(), user.getAllianceId());

        BattleFieldMapNode mapNode = AlliPveBattleLogic.instance.getReadNode(BattleFieldMapNode.toId(war.getId(), confNodeIndex, war.getMapIndex()));
        Assertion.notNull(mapNode, RPCErrorType.ErrorDataError, "warId:%s,nodeConfInde:%s", war.getId(), confNodeIndex);

        BattlefieldNodeBattle battle = AlliPveBattleLogic.instance.getBattleRead(mapNode.getBattleId());
        Assertion.notNull(battle, RPCErrorType.ErrorDataError, "warId:%s,nodeConfInde:%s,battleId:%s", war.getId(), confNodeIndex, mapNode.getBattleId());
        send(AlliPveBattleLogic.instance.watchBattle(user.getId(), mapNode), context);

    }

    public static void quitAlliBattle(RequestContext context, RPCQuitAlliBattle.Request request) {
        UserInfo user = context.getUser();
        AllianceRaid raid = AllianceRaidService.instance.getCurrentRaid(user.getAllianceId());
        Assertion.isTrue(raid != null, RPCErrorType.ErrorDataError, "allianceRaid is null userId:%s,allianceId:%", user.getId(), user.getAllianceId());
        WorldAlliPveWatcherManager.getInstance().removeWatcherUser(raid.getId(), user.getId());

        UserInfoExt userExtra = AccountExtService.instance.findUserInfoExt(user.getId());
        userExtra.resetBattleField();
        AccountExtService.instance.update(userExtra);

        send(new RPCQuitAlliBattle.Resposne(), context);
    }

    public static void withdrawAlliBattle(RequestContext context, RPCWithdrawAlliBattle.Request request) {
        UserInfo user = context.getUser();
        BattlefieldNodeBattle battle = AlliPveBattleLogic.instance.getBattleRead(request.battleId);
        if (battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        WorldAllianceRaid war = checkRaidValid(user, context.getBattleFieldWarId());
        AlliPveBattleLogic.instance.lockNodes(battle.getNodeId());
        battle = AlliPveBattleLogic.instance.getBattleWrite(request.battleId);
        BattleFieldMapNode node = AlliPveBattleLogic.instance.getWriteNode(battle.getNodeId());
        Assertion.notNull(node, RPCErrorType.ErrorDataError, "war:%s is invalid", war.getId());
        Assertion.isTrue(node.isInBattle(), RPCErrorType.ErrorDataError, "withdraw battle error battleId:%s", request.battleId);

        Assertion.isTrue(Time.nowLong() - battle.getStartTime() >= GlobalConf.instance.getRetreatAbleTimeLong(), RPCErrorType.ErrorNotInRetreatAbleTime, "");

        List<Reward> cost = AlliBattleItemService.instance.getCostItem(user, request.useMojo, GlobalType.itemWithdrawalCard.id(), 0, 1);
        RewardService.getInstance().pay(user, cost);
        fillCostRequest(request, user, cost);

        RPCWithdrawAlliBattle.Response response = AlliPveBattleService.instance.startRetreatBattle(battle, user.getId());
        send(response, context);

    }

    public static void speedUpAlliHospital(RequestContext context, RPCSpeedUpAlliHospital.Request request) {
        UserInfo user = context.getUser();
        WorldAllianceRaid war = checkRaidValid(user, context.getBattleFieldWarId());
        tryToLockRandomNode(war);

        AllianceRaidArmy army = AllianceRaidArmyService.instance.getRaidArmy(user.getId());
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d hospital not extists", user.getId());
        Assertion.isFalse(army.isIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", user.getId());

        List<Reward> cost = Lists.newArrayList();
        int speedTime = AllianceHospitalManager.calcHealSpeedupCost(user, army.getTimeLeft(), request.gid, request.level, request.count, request.useMojo, cost);

        army.speedUp(speedTime * Time.Second);
        AllianceRaidArmyService.instance.update(army);
        RewardService.getInstance().pay(user, cost);
        fillCostRequest(request, user, cost);

        ScheduleEventManager.instance.submit(new FinishAllianceRaidHealEvent(army.getWarId(), army.getUserId(), army.getFinishTime()));

        UserRealmTaskService.instance.recordLog(army.getUserId(), RealmTaskType.SpeedUp, speedTime / 60);
        AllianceBountyActivityManager.instance.recordBounty(army.getUserId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), speedTime / 60);
        EmergencyTrainingActivityService.instance.recordTask(army.getUserId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, speedTime / 60);

        //黑五加速
        ConnectLineActivityService.instance.recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP.id(), speedTime / 60);
        BigHitActivityService.instance.recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP.id(), speedTime / 60);

        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP.id(), speedTime / 60);
        BuildActivityService.instance.recordTask(army.getUserId(), TaskTypeEnum.SPEED_UP, speedTime / 60);
        ActivityService.instance.recordAnniCakeTask(army.getUserId(), TaskTypeEnum.SPEED_UP, speedTime / 60);
        UraniumWishCardActivityService.instance.recordTask(army.getUserId(), TaskTypeEnum.SPEED_UP, speedTime / 60);
        SurpriseBoxService.getInstance().recordTaskProgress(army.getUserId(), TaskTypeEnum.SPEED_UP, speedTime / 60);
        ExpeditionWarPrepareService.instance.recordPrepareTask(army.getUserId(), TaskTypeEnum.SPEED_UP, speedTime / 60);

        RPCSpeedUpAlliHospital.Response response = new RPCSpeedUpAlliHospital.Response();
        response.innerReq = request;
        send(response, context);
    }

    public static void getAlliBattleReport(RequestContext context, RPCGetAlliBattleReport.Request request) {
        RPCGetAlliBattleReport.Response response = new RPCGetAlliBattleReport.Response();
        AlliPveBattleReport battleReport = AlliPveTroopService.instance.getBattleReport(request.id);
        Assertion.notNull(battleReport, RPCErrorType.ErrorBattleRecordExpired, "battle report %d expired", request.id);
        BattleData data = null;
        try {
            data = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
        } catch (IOException e) {
            throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
        }
        response.battleReport = data;
        send(response, context);
    }

    private static void send(AlliBattleResponseMessage resp, RequestContext context) {
        resp.sid = context.getCurrentRequest().commonRequest.sid;
        resp.success = true;
        WorldMessageManager.instance.send(context.getUser().getId(), resp);
    }

    private static void fillCostRequest(AlliBattleRequestMessage request, UserInfo user, List<Reward> cost) {
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getAllianceCurrentWar(user.getAllianceId());
        RequestContext.addRewardLogExtData("raid_name", "alli_raid");
        RequestContext.addRewardLogExtData("raid_id", "" + war.getId());
        LoggerService.debug("raid cost item , request:{} user:{} items:{}", request.getClass().getSimpleName(), user.getId(), RewardUtil.to(cost));
    }

    public static void transferAlliBattle(RequestContext context, RPCTransferAlliBattle.Request request) {
        UserInfo user = context.getUser();
        int toNodeConfIndex = request.toNodeConfIndex;
        WorldAllianceRaid worldRaid = checkRaidValid(user, context.getBattleFieldWarId());
        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
        long currentNode = troop.getToNodeId();
        Assertion.isTrue(troop.hasBuffByType(BattleFieldBuffType.Tranfer), RPCErrorType.ErrorDataError, "no transfer buff userId:%s,nodeId:%s,troopId:%s", user.getId(), currentNode, troop.getId());

        int currentNodeConfIndex = BattleFieldMapNode.toNodeIndex(currentNode);
        int tranferStep = troop.getTransferBuffValue();
        Assertion.isTrue(tranferStep >= 0, RPCErrorType.ErrorDataError, "transfer error userId:%s,nodeId:%s,troopId:%s,step:%s", user.getId(), currentNode, troop.getId(), tranferStep);
        Set<Integer> canTansferNodes = new LinkedHashSet<Integer>();
        canTansferNodes.add(currentNodeConfIndex);
        Set<Integer> checkedNodeSet = new HashSet<Integer>();
        if (tranferStep > 0) {
            for (int i = 0; i < tranferStep; i++) {
                Set<Integer> newTransNodes = new LinkedHashSet<Integer>(canTansferNodes);
                for (Integer nIndex : canTansferNodes) {
                    if (!checkedNodeSet.contains(nIndex)) {
                        newTransNodes.addAll(BattleFieldNodeConfManager.instance.getAllAjacentNodes(worldRaid.getMapIndex(), nIndex));
                        checkedNodeSet.add(nIndex);
                    }
                }
                canTansferNodes = newTransNodes;
            }
            Assertion.isTrue(canTansferNodes.contains(toNodeConfIndex), RPCErrorType.ErrorDataError, "transfer error userId:%s,nodeId:%s,troopId:%s,toNode:%s,validNodes:%s", user.getId(),
                    currentNode, troop.getId(), toNodeConfIndex, JsonUtils.toString(canTansferNodes));
        } else {
            long toNodeId = BattleFieldMapNode.toId(worldRaid.getWarId(), toNodeConfIndex, worldRaid.getMapIndex());
            BattleFieldMapNode toNode = AlliPveBattleLogic.instance.getReadNode(toNodeId);
            Assertion.notNull(toNode, RPCErrorType.ErrorDataError, "toNode error confIndex:%s", toNodeConfIndex);
            canTansferNodes.add(toNodeConfIndex);
        }

        AlliPveBattleLogic.instance.lockNodes(currentNode, BattleFieldMapNode.toId(worldRaid.getWarId(), toNodeConfIndex, worldRaid.getMapIndex()));

        BattleFieldMapNode toNode = AlliPveBattleLogic.instance.getWriteNode(BattleFieldMapNode.toId(worldRaid.getWarId(), toNodeConfIndex, worldRaid.getMapIndex()));
        if (toNode.hasValidBuffByType(BattleFieldBuffType.Tranfer)) {
            // 如果下一个节点还有传送门buff,要先发送一个remove操作,这里需要保证操作的时序
            LoggerService.debug("transfer node user:{},from:{},to:{}", user.getId(), currentNode, toNode.getId());
            List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(toNode.getAllianceWarId());
            AlliPveTroopInfo userTroop = AlliPveTroopService.instance.getAlliPveTroopByUser(user.getId());
            WorldMessageManager.instance.send(allPlayers, BattleFieldViewService.instance.createRemoveTroopMessage(currentNodeConfIndex, userTroop.getId()));
        }

        doMove(toNodeConfIndex, user, worldRaid, canTansferNodes, MarchType.battle_field_transport);
        RPCTransferAlliBattle.Response response = new RPCTransferAlliBattle.Response();
        send(response, context);
    }

    public static void getAlliPveReplay(RequestContext context, Request request) {
        long warId = request.reportId;
        long allianceId = context.getUser().getAllianceId();
        long userId = context.getUser().getId();

        BattleFieldReplay replay = AlliancePveReplayService.instance.getWarReplay(warId);
        long replayAlli = replay.getAttackAlliance().id;
        Assertion.isTrue(replayAlli == allianceId, RPCErrorType.ErrorDataError, "allianceId:%s,warId:%s,warAlliance:%s", allianceId, warId, replayAlli);
        Assertion.notNull(replay, RPCErrorType.ErrorAllianceBattleNoReplay, "replay:%s is null", warId);

        ViewAlliance selfAlli = replay.getAttackAlliance();
        ViewAlliance enemyAlli = replay.getDefenceAlliance();

        Map<Long, ViewUserSimple> users = AlliancePveReplayService.instance.createUserSimples(replay);

        Map<Integer, List<ViewAlliBattleUpdateDataReplayRecord>> updates = new TreeMap<Integer, List<ViewAlliBattleUpdateDataReplayRecord>>();
        List<BattleFieldReplayRecord> recordList = AlliancePveReplayService.instance.getReplayRecordByWarId(replay.getWarId());
        for (BattleFieldReplayRecord record : recordList) {
            List<ViewAlliBattleUpdateDataReplayRecord> cList = updates.get(record.getMapOffset());
            if (cList == null) {
                cList = new ArrayList<ViewAlliBattleUpdateDataReplayRecord>();
                updates.put(record.getMapOffset(), cList);
            }
            cList.add(record.getRecord());
        }

        List<ViewAlliBattleReplayLevelInfo> levelList = new ArrayList<ViewAlliBattleReplayLevelInfo>();
        Map<Integer, BattleFieldReplayScene> replayLevelScene = AlliancePveReplayService.instance.getAllReplayLevelsMap(replay.getWarId());
        for (Integer key : updates.keySet()) {
            ViewAlliBattleReplayLevelInfo levelInfo = new ViewAlliBattleReplayLevelInfo();
            BattleFieldReplayScene levelScene = replayLevelScene.get(key);
            levelInfo.configs = levelScene.getConf();
            levelInfo.initialData = levelScene.getNodeContainer();
            levelInfo.initialData.allianceId = selfAlli.id;
            levelInfo.initialData.warId = warId;
            levelInfo.initialData.userId = userId;
            levelInfo.initialData.currentStage = key + 1;
            levelInfo.initialData.totalStage = replay.getTotalStage();
            levelInfo.initialData.warType = AlliBattleSyncType.raid.id();
            levelInfo.upates = updates.get(key);
            levelInfo.revert = false;
            levelList.add(levelInfo);
        }

        RPCCrossWarReportInfo.Response response = new RPCCrossWarReportInfo.Response();
        response.info = new ReportAllianceInfo();
        response.info.selfAlli = selfAlli;
        response.info.enemyAlli = enemyAlli;
        response.users = users;
        response.totalTime = (int) ((replay.getFinishTime() - replay.getStartTime()) / 1000);
        response.levels = levelList;
        response.frameTime = ConstantConfig.replay_frame_time;
        response.warType = AlliBattleSyncType.raid.id();

        send(response, context);
    }

    public static void getKillEnemyRankBoard(RequestContext context, RPCGetKillEnemyRankBoard.Request request) {
        RPCGetKillEnemyRankBoard.Response response = new RPCGetKillEnemyRankBoard.Response();

        UserInfo user = context.getUser();
        List<AllianceRaidFlagUser> wars = AllianceRaidFlagService.instance.findFlags(request.warId);
        Map<Long, Integer> scoreMap = Maps.newHashMap();
        scoreMap.put(user.getId(), 0);
        for (AllianceRaidFlagUser war : wars) {
            int score = AlliBattleScoreManager.calcKillScore(war.getKillMap());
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
        int index = 0;
        for (RankUnit unit : units) {
            ViewUserSimple vus = ViewService.instance.createUserInfoView(unit.getId());
            vus.commnRankScore = unit.getScore();
            vus.commonRankIndex = index;
            if (unit.getId() == user.getId()) {
                response.selfRank = vus;
            }
            response.ranks.add(vus);
            index++;
        }
        send(response, context);
    }

}
