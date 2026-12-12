package com.camelgames.royalwarserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarScoreType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarInspireConf;
import com.camelgames.doomsdayserver.configs.RoyalWarItemConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.GvgItem;
import com.camelgames.doomsdayserver.log.GvgItem.GvgWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRWUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWAddWallHp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWAirdropBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWDebugAddScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWExit;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWHospitalHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWQueryRankInMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncBattleField;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncCitySkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWUnSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalAlliInfo;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarAirdrop;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarUserWatch;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.rpc.RoyalCommonResponse;
import com.camelgames.royalwarserver.schedule.RoyalFinishTreatmentEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalArmyService;
import com.camelgames.royalwarserver.service.RoyalBuffService;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalHospitalManager;
import com.camelgames.royalwarserver.service.RoyalMoveCityFrequencyManager;
import com.camelgames.royalwarserver.service.RoyalOptimizeManager;
import com.camelgames.royalwarserver.service.RoyalRewardService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalSkillService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.service.RoyalWarFlagService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleResultService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.royalwarserver.service.items.SpeedUpMarchItemProcessor;
import com.camelgames.royalwarserver.world.RoyalAllianceBattleManager;
import com.camelgames.royalwarserver.world.RoyalBattle;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.RoyalTowerManager;
import com.camelgames.royalwarserver.world.WorldRoyalAlliance;
import com.camelgames.royalwarserver.world.WorldRoyalAllianceManager;
import com.camelgames.royalwarserver.world.WorldRoyalBattleManager;
import com.camelgames.royalwarserver.world.WorldRoyalMapManager;
import com.camelgames.royalwarserver.world.WorldRoyalMapRegionManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.camelgames.royalwarserver.world.WorldServerManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

@RPCAnnotation
public class RoyalMapHandler {
    @RPCMethodAnnotation(auth = false)
    public RPCRWJoin.Response rwJoin(RequestContext context, RPCRWJoin.Request request) {
        long userId = request.userId;
        RoyalService.instance.updateAlliUserData(request.enterData);
        RoyalWar war = RoyalService.instance.findRoyalWar(request.enterData.warId);
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(request.userId);

        RoyalWarFlagService.instance.checkFlag(war, user.getId());
        RoyalWarNodeCity city = RoyalCityNodeService.instance.joinWar(request.enterData, war);
        RPCRWJoin.Response resp = new RPCRWJoin.Response();
        if (city != null) {
            RoyalArmyService.instance.enterMap(userId, war.getId(), request.soldiers);
            RoyalWarFlagService.instance.changeScore(user.getId(), 0);

            WorldRoyalUser worldUser = WorldRoyalUserManager.getInstance().getUserRead(user.getId());
            LoggerService.logGvg(GvgItem.join_positive(GvgWar.royalWar, war.getId(), worldUser.getId(), worldUser.getAllianceId(), worldUser.getCityLevel(), 0.0f, worldUser
                    .getServerId()));
            resp.battleField = city.getBattleField();
            resp.x = RoyalMapNode.idToX(city.getNodeId());
            resp.y = RoyalMapNode.idToY(city.getNodeId());
        } else {
            RoyalWarUserWatch watch = RoyalService.instance.findUserWatch(user.getId(), war.getId());
            Assertion.isTrue(watch != null && !watch.isQuit(), RPCErrorType.ErrorRoyalWarCantWatch,
                    "user %d can not watch game war %d", user.getId(), war.getId());
            resp.battleField = watch.getBattleField();
            resp.x = WorldRoyalMapManager.instance.getMapWidth() / 2;
            resp.y = WorldRoyalMapManager.instance.getMapHeight() / 2;
        }

        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warId = war.getId();
        resp.userData = RoyalArmyService.instance.createViewRWUserData(userId);
        RoyalAllianceBattleManager allianceBattleManager = RoyalAllianceBattleManager.getInstance(war.getId());
        if(allianceBattleManager == null) {
        	LoggerService.debug("rwJoin error user:{},warId:{}",userId,request.enterData.warId);
        	resp.commonResponse.getCreate().allianceBattles = new ArrayList<>();
        }else {
        	resp.commonResponse.getCreate().allianceBattles = allianceBattleManager.createAllianceBattleViewList(userId);
		}
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWEnterWildMap.Response rwEnterWildMap(RequestContext context, RPCRWEnterWildMap.Request request) {
        long userId = request.userId;
        RoyalService.instance.updateAlliUserData(request.enterData);
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        WorldRoyalMapManager.instance.processLogin(userId);
        RoyalCityNodeService.instance.processLogin(request.enterData);
        RoyalTroopService.instance.processLogin(userId);
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(request.enterData.warId);
        RPCRWEnterWildMap.Response resp = new RPCRWEnterWildMap.Response();
        resp.innerReq = request;
        resp.userId = userId;
        LoggerService.debug("RoyalWar rwEnterWildMap user {} joinWarId {} {}", userId, user.getJoinWarId(), RoyalAllianceBattleManager.getInstance(user.getJoinWarId()) == null);
        resp.userBattleField = RoyalService.instance.createViewUserBattleField(userId, request.enterData.warId);
        RoyalWarNodeCity cityNode = RoyalCityNodeService.instance.getCity(userId);
        if (cityNode != null) {
            resp.x = RoyalMapNode.idToX(cityNode.getNodeId());
            resp.y = RoyalMapNode.idToY(cityNode.getNodeId());
            resp.battleField = cityNode.getBattleField();
            resp.isWatch = 0;
            RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, request.enterData.warId);
            resp.troops = RoyalViewService.instance.createAllTroopView(userId, request.enterData.warId,flagUser.getBattleField());
            resp.allianceBattles = RoyalAllianceBattleManager.getInstance(user.getJoinWarId()).createAllianceBattleViewList(userId);

            RoyalWarInspire inspire = RoyalService.instance.getOrCreateInspire(userId, request.enterData.warId);
            if (inspire != null) {
                RoyalService.instance.checkInspireCount(war, inspire);
            }

            List<RoyalWarAirdrop> royalWarAirdrops = Lists.newArrayList();
            if(war.getFightStage() > 0) {
                royalWarAirdrops = RoyalService.instance.getAirdrops(userId, war.getId(), war.getStatus().id());
                if(royalWarAirdrops.size() == 0) {
                    royalWarAirdrops = RoyalService.instance.initAirDrops(userId,war.getId(),war.getStatus().id(),request.enterData.battleEffects);
                }
            }
        } else {
            RoyalWarUserWatch watch = RoyalService.instance.findUserWatch(user.getId(), request.enterData.warId);
            Assertion.isTrue(watch != null && !watch.isQuit(), RPCErrorType.ErrorRoyalWarCantWatch,
                    "user %d can not watch game war %d", user.getId(), request.enterData.warId);
            resp.battleField = watch.getBattleField();
            resp.x = WorldRoyalMapManager.instance.getMapWidth() / 2;
            resp.y = WorldRoyalMapManager.instance.getMapHeight() / 2;
            resp.isWatch = watch.isQuit() ? 0 : 1;
        }
        resp.userData = RoyalArmyService.instance.createViewRWUserData(userId);
        resp.watcher = RoyalTowerManager.instance.getWatchTroops(userId);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWHospitalHarvest.Response rwHospitalHarvest(RequestContext context, RPCRWHospitalHarvest.Request request) {
        long userId = request.userId;
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        RoyalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField()).lockUser(user.getId());
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId);
        Assertion.isTrue(!army.isHospitalIdle() && army.getTimeLeft() == 0, RPCErrorType.ErrorDataError, "user %d hospital idle", userId);
        new RoyalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        RPCRWHospitalHarvest.Response resp = new RPCRWHospitalHarvest.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.userData = RoyalArmyService.instance.createViewRWUserData(userId);
        return resp;
    }

    private void checkTreatment(long userId, Map<Integer, Integer> treatment, RoyalWarArmy army) {
        int treatNum = 0;
        treatNum += WarriorConfManager.getInstance().getWarriorPopulation(treatment);
        Assertion.isTrue(treatNum + army.getTreatCur() <= ConfigManager.getInstance().getRoyalWarStageConfs().get(2).getCureLimit(), RPCErrorType.ErrorRoyalWarHealLimit,
                "user %d treat max", userId);
        army.setTreatCur(army.getTreatCur() + treatNum);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWHealHospital.Response rwHealHospital(RequestContext context, RPCRWHealHospital.Request request) {
        long userId = request.userId;
        boolean inS3Protection = false;
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);

        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isTrue(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        Assertion.isTrue(army.enoughWoundedSolider(treatment), RPCErrorType.ErrorDataError, "user %d wounded solider not enough", userId);

        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(army.getWarId());
        if (war.inS3()) {
            if (request.healType != null && request.healType == 1) {
                if (Time.nowLong() > war.getThirdStageTreatEndTime()) {
                    checkTreatment(userId, treatment, army);
                } else {
                    inS3Protection = true;
                }
//                Assertion.isTrue(Time.nowLong() < war.getThirdStageTreatEndTime(), RPCErrorType.ErrorRoyalWarHealProtectTimeEnd, "user {} specialTreat error nowTime {} ", userId, Time.nowLong());
            } else {
                checkTreatment(userId, treatment, army);
            }
        }

        army.removeWoundeds(treatment);
        army.setTreatmentMap(treatment);
        army.setFinishTime(request.directComplete ? 0L : request.finishTime * Time.Second);
        RoyalArmyService.instance.update(army);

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
            new RoyalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            RoyalScheduleEventManager.instance.submit(new RoyalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }
        RPCRWHealHospital.Response resp = new RPCRWHealHospital.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.userData = RoyalArmyService.instance.createViewRWUserData(userId);
        resp.realmTaskSpeedUpTime = request.directComplete ? request.finishTime : 0;
        resp.realmTaskHealSoldier = request.soldiers;
        resp.inS3Protection = inS3Protection;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWSpeedUpHospital.Response rwSpeedUpHospital(RequestContext context, RPCRWSpeedUpHospital.Request request) {
        long userId = request.userId;
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isFalse(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        List<Reward> cost = Lists.newArrayList();
        int speedUpTime = RoyalHospitalManager.calcHealSpeedupCost(request.currentMojo, request.currentCounts, army.getTimeLeft(), request.speedUpItems, request.useMojo, cost, userId);
        army.speedUp(speedUpTime * Time.Second);
        RoyalArmyService.instance.update(army);

        if (army.getTimeLeft() == 0) {
            new RoyalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            RoyalScheduleEventManager.instance.submit(new RoyalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }

        RPCRWSpeedUpHospital.Response resp = new RPCRWSpeedUpHospital.Response();
        resp.innerReq = request;
        resp.userId = userId;
        resp.userData = RoyalArmyService.instance.createViewRWUserData(userId);
        resp.realCosts = RewardUtil.toList(cost);
        resp.realmTaskSpeedUpTime = speedUpTime;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWStartMarch.Response rwStartMarch(RequestContext context, RPCRWStartMarch.Request request) {
    	List<Integer> itemGids = request.itemGids;
        MarchType marchType = IdEnum.get(MarchType.class, request.cate);
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(request.userId);
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(request.userId);
        Assertion.notNull(city, RPCErrorType.ErrorDataError, "user %d not join war", request.userId);
        long destination = RoyalMapNode.toId(request.toX, request.toY);
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(request.userId, request.warId);
        RoyalMapNodeManager.getInstance(request.warId,flagUser.getBattleField()).lockUser(user.getId());
        List<Integer> list = request.soldiers;
        Long fighterId = request.fighterGameId;
        int power = request.power;
        int troopPowerLimit = request.maxSoliderNum == null ? 0 : request.maxSoliderNum;
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(request.warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "RoyalMapHandler worldRoyalWar null warId {}", request.warId);
        if(itemGids == null || !itemGids.contains(GlobalType.itemRW5.id())) {
        	RoyalTroopService.instance.checkTroopSoldierCountLimit(user.getId(), list, request.maxSoliderNum);
        }

        List<Integer> stageChangeTimes = Lists.newArrayList(war.getFight1S2(), war.getFight1S3(), war.getFight2S2(), war.getFight2S3(), war.getFight3S2(), war.getFight3S3());
        for (int stageChangeTime : stageChangeTimes) {
            Assertion.isFalse(stageChangeTime * Time.Second <= Time.nowLong() && Time.nowLong() <= stageChangeTime * Time.Second + 5 * Time.Second, RPCErrorType.ErrorDataError,
                    "war {} is in clear troop stage, user {} cannot start march", war.getId(), user.getId());
        }

        long targetUserId = -1;
        switch (marchType) {
        case attack:
        case spy:
        case rally: {
            RoyalMapNode destNode = RoyalMapNodeManager.getInstance(request.warId,flagUser.getBattleField()).getMapNodeRead(destination);
            targetUserId = destNode.getUserId();
        }
            break;
        default:
            break;
        }

        if (targetUserId > 0) {
            // �������߱���̭���ڹ�ս״̬���ܱ�����
            WorldRoyalUser worldTargetUser = WorldRoyalUserManager.getInstance().getUserRead(targetUserId);
//            Assertion.isFalse(worldTargetUser.isOut(), RPCErrorType.ErrorDataError, "RoyalWarFlagUser {} isOut warId {} ", targetUserId, war.getId());
            if (war.inS1()) {
                Assertion.isTrue(worldTargetUser.getServerId() != user.getServerId(), RPCErrorType.ErrorLegendWarSameRelam, "user %d target user %d is the same relam", user.getId(), targetUserId);
            }
        }

//        WorldRoyalUser worldUser = WorldRoyalUserManager.getInstance().getUserRead(user.getId());
//        LoggerService.logGvg(GvgItem.start_march(GvgWar.royaleWar, request.warId, worldUser.getId(), worldUser.getAllianceId(), worldUser.getCityLevel(), worldUser.getPayAmount(), worldUser
//                .getServerId()));
//        Assertion.isFalse(worldUser.isOut(), RPCErrorType.ErrorDataError, "RoyalMapHandler userId {} isOut", user.getId());

        switch (marchType) {
        case attack:
            RoyalTroopService.instance.startAttackMarch(user, list, fighterId, destination, request.marchSpeed, request.marchPveRate,itemGids);
            break;
        case reinforce:
            Assertion.isFalse(war.inS3(), RPCErrorType.ErrorRoyalWarInS3, "user {} not allowed to do this op", user.getId());
            RoyalTroopService.instance.startReinforceMartch(user, list, fighterId, destination, request.marchSpeed, request.marchPveRate, power, troopPowerLimit);
            break;
        case spy:
            RoyalTroopService.instance.startSpyMartch(user, destination, request.marchSpeed, request.marchPveRate, power, troopPowerLimit);
            break;
        case attackRoyalMonster:
            RoyalTroopService.instance.startAttackRoyalMonsterMarch(user, list, fighterId, destination, request.marchSpeed, request.marchPveRate, power, troopPowerLimit);
            break;
        default:
            break;
        }

        RPCRWStartMarch.Response resp = new RPCRWStartMarch.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRetreatBattle.Response retreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
    	RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(request.userId, request.royalWarId);
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(request.royalWarId,flagUser.getBattleField()).getMapNodeWrite(RoyalMapNode.getMapNodeByBattleId(request.battleId));
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getBattleRead(request.battleId,mapNode.getBattleField());
        if (!mapNode.isInBattle() || battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (Time.nowLong() > battle.getFinishTime()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        Assertion.isTrue(Time.nowLong() - battle.getStartTime() >= GlobalConf.instance.getRetreatAbleTimeLong(), RPCErrorType.ErrorNotInRetreatAbleTime, "");
        RPCRetreatBattle.Response resp = RoyalBattleService.instance.startRetreatBattle(battle, mapNode, request.userId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWatchBattle.Response watchBattle(RequestContext context, RPCWatchBattle.Request request) {
        long nodeId = RoyalMapNode.toId(request.x, request.y);
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(request.userId, request.royalWarId);
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(request.royalWarId,flagUser.getBattleField()).getMapNodeRead(nodeId);
        RoyalBattle battle = WorldRoyalBattleManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getBattleRead(mapNode.getBattleId(),mapNode.getBattleField());

        Assertion.isTrue(mapNode.isInBattle() && battle != null, RPCErrorType.ErrorNodeBattleFinished, "node " + nodeId + " not in battle status");
        Assertion.isTrue(battle.getFinishTime() > Time.nowLong(), RPCErrorType.ErrorDataError, "battle " + mapNode.getBattleId() + " is finished");
        RoyalBattleService.instance.watchBattle(request.userId, mapNode);

        RPCWatchBattle.Response resp = new RPCWatchBattle.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void unWatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        long nodeId = RoyalMapNode.toId(request.x, request.y);
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(request.userId, request.royalWarId);
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(request.royalWarId,flagUser.getBattleField()).getMapNodeRead(nodeId);
        if (mapNode.isInBattle()) {
            RoyalBattleService.instance.unwatchBattle(request.userId, mapNode.getBattleId());
        }
    }



    @RPCMethodAnnotation(auth = false)
    public RPCRWAddWallHp.Response addWallHp(RequestContext context, RPCRWAddWallHp.Request request) {
        int increaseHp = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemWallHpRecoverCount.id(), 0).getEffectValue1() * request.count;
        RoyalCityNodeService.instance.recoverHp(request.userId, increaseHp);

        RoyalArmyService.instance.updateViewRWUserData(request.userId);
        RPCRWAddWallHp.Response resp = new RPCRWAddWallHp.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }


    @RPCMethodAnnotation(auth = false)
    public RPCUseSkill.Response useSkill(RequestContext context, RPCUseSkill.Request request) {
        RoyalSkillService.instance.useRecallAllTroop(request.userId, request.royalWarId);

        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetKingdomWarDefendTroops.Response getDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
        long userId = request.userId;
        RPCGetKingdomWarDefendTroops.Response response = new RPCGetKingdomWarDefendTroops.Response();
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(request.userId, request.royalWarId);
        RoyalMapNode node = RoyalMapNodeManager.getInstance(request.royalWarId,flagUser.getBattleField()).getMapNodeRead(request.nodeId);
        if (node.getDefendTroops().size() > 0) {
            WorldRoyalAlliance alliance = WorldRoyalAllianceManager.getInstance().getMapNodeAlliance(node);
            if (alliance != null) {
                response.alliance = RoyalViewService.instance.createAllianceSimplestView(alliance);
            }
            if (RoyalBattleService.instance.isEnemy(userId, node)) {
                response.user = RoyalViewService.instance.createSimplestUserInfoView(node.getFirstDefenceUser());
            } else {
                response.troops = new ArrayList<ViewTroop>();
                for (RoyalWarTroop troop : RoyalTroopService.instance.getDefendTroopList(node.getId(), request.royalWarId,flagUser.getBattleField())) {
                    response.troops.add(RoyalViewService.instance.createTroopView(troop));
                }
            }
        }

        if (node.getType() != GlobalType.mapAllianceStronghold && node.getType() != GlobalType.mapAlliancePortalGate && node.getType() != GlobalType.mapAlliancePortalTower && node
                .getType() != GlobalType.mapAlliAltar) {
            response.maxReinforceNum = RoyalTroopService.instance.getReforcementSoliderMaxCount(node, null);
        }
        response.innerReq = request;
        return response;
    }

//    @RPCMethodAnnotation(auth = false)
//    public RPCRWRewardTask.Response rwRewardTask(RequestContext context, RPCRWRewardTask.Request request) {
//        long userId = request.userId;
//        long warId = request.royaleWarId;
//        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
//        Assertion.notNull(war, RPCErrorType.ErrorDataError, "RoyalWar null warId {}", warId);
//        List<RoyalWarFlagTask> tasks = RoyalWarTaskService.instance.findTasks(warId, userId, war.getStatus(), war.getDiff());
//        RoyalWarGoalConf conf = null;
//        for (RoyalWarFlagTask task : tasks) {
//            if (task.getMax() == request.max && task.isComplete()) {
//                conf = RoyalConfManager.instance.getTaskGoalConf(IdEnum.get(RoyalWarStatus.class, request.royaleWarStatus), task.getMax(), task.getDiff());
//                if (conf == null) {
//                    continue;
//                }
//                RoyalRewardService.instance.giveReward(userId, conf.getRoayleRewards());
//                task.takeReward();
//                RoyalWarTaskService.instance.updateTask(task);
//                break;
//            }
//        }
//
//        RPCRWRewardTask.Response resp = new RPCRWRewardTask.Response();
//        if (conf != null) {
//            resp.gs = RewardUtil.toList(conf.getGameRewards());
//            resp.ls = RewardUtil.toList(conf.getRoayleRewards());
//        }
//
//        resp.innerReq = request;
//        resp.userId = userId;
//        resp.coupons = RoyalWarFlagService.instance.getCoupons(warId, userId, war.getStatus());
//        resp.taskNum = RoyalWarTaskService.instance.getCanRewardTaskNum(war.getId(), war.getStatus(), userId, war.getDiff());
//        resp.task = RoyalWarTaskService.instance.createViewTask(war, userId);
//        resp.curValue = RoyalWarTaskService.instance.getCurTaskCount(war.getId(), war.getStatus(), userId, war.getDiff());
//        resp.targetValue = RoyalWarTaskService.instance.getCurTaskTargetCount(war.getId(), war.getStatus(), userId, war.getDiff());
//        resp.timeLeft = war.getCurRWEndtime(war.getStatus());
//        return resp;
//    }

//    @RPCMethodAnnotation(auth = false)
//    public RPCUseItem.Response useItem(RequestContext context, RPCUseItem.Request request) {
//        RPCUseItem.Response resp = new RPCUseItem.Response();
//        long userId = request.userId;
//        long warId = request.legendWarId;
//        int gid = request.gid;
//        int level = request.level;
//        int count = request.count;
//
//        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
//        Assertion.isTrue(count <= 1000, RPCErrorType.ErrorDataError, "user %d buy item %d count over limit", userId, gid);
//        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorDataError, "user %d war is null or not in fight stage", userId);
//
//        ItemLevelConf itemConf = ConfigManager.getInstance().getItemConfMap().get(gid).getLevelConf(level);
//        int prices = itemConf.getRoyalPrice() * count;
//        if (prices > 0) {
//            if (RoyalBuffService.instance.getBattleBuffGidList().contains(gid)) {
//                RoyalWarBuff buff = RoyalBuffService.instance.findBuff(warId, war.getStatus(), userId, gid, level);
//                if (buff != null) {
//                    prices += buff.getCount() * itemConf.getRoyalAddPrice();
//                }
//            }
//            RoyalRewardService.instance.payReward(userId, GlobalType.lwCoupons.id(), 0, prices);
//        }
//        GlobalType gt = GlobalType.get(gid);
//        switch (gt) {
//        case itemMarchSpeepUp:
//        case itemLWMarchSpeedUp: {
//            long troopId = Long.parseLong(request.extData);
//            SpeedUpMarchItemProcessor.speedUpMarch(warId, troopId, gid, level);
//        }
//            break;
//        case itemRecall: {
//            long troopId = Long.parseLong(request.extData);
//            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
//            if (troopInfo == null) {
//                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
//            }
//            RoyalMapNode toNode = RoyalMapNodeManager.getInstance(warId).getMapNodeWrite(troopInfo.getToNodeId());
//
//            if (troopInfo.getStatus() == TroopStatus.stay) {
//                Assertion.isFalse(toNode.isInBattle(), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is in battle", troopInfo.getUserId(), troopInfo.getId());
//                resp.recallMarchTroopAndCostItemOrMojo = false;
//            } else {
//                resp.recallMarchTroopAndCostItemOrMojo = true;
//            }
//            RoyalTroopService.instance.recallMarch(userId, troopId);
//        }
//            break;
//        case itemMoveCityAdvance:
//        case itemMoveCityRandom:
//        case itemLWRandomMove: {
//            Long moveTo = null;
//            CityMoveType moveType = CityMoveType.RandomMove;
//            if (request.extData != null && request.extData2 != null) {
//                moveTo = RoyalMapNode.toId(Integer.parseInt(request.extData), Integer.parseInt(request.extData2));
//                moveType = CityMoveType.AdvanceMove;
//            }
//            WorldRoyalMapManager.instance.moveTo(request.userId, moveType, moveTo, false);
//
//            long nodeId = RoyalCityNodeService.instance.getCityNode(userId);
//            resp.legendPosX = RoyalMapNode.idToX(nodeId);
//            resp.legendPosY = RoyalMapNode.idToY(nodeId);
//        }
//            break;
//        case itemLWProtect:
//            Assertion.isFalse(RoyalCityNodeService.instance.hasAggressTroop(userId), RPCErrorType.ErrorRoyalWarLimit, "user %d has battle troop, cannot open shield", userId);
//            RoyalBuffService.instance.useBuff(userId, gid, level, count);
//            break;
//        case itemLWAttackPlus:
//        case itemLWHpPlus:
//        case itemLWExpansionTeam:
//        case itemLWFog: {
//            RoyalBuffService.instance.useBuff(userId, gid, level, count);
//        }
//            break;
//        default:
//            break;
//        }
//        resp.userId = userId;
//        resp.innerReq = request;
//        resp.uniqueId = UUID.randomUUID().toString();
//        resp.legendCoupons = RoyalWarFlagService.instance.getCoupons(war.getId(), userId, war.getStatus());
//        resp.legendItemBuffs = RoyalBuffService.instance.findTimeBuffs(war.getId(), userId);
//        resp.legendAttackBuffs = RoyalBuffService.instance.findAttackBuffs(war.getId(), userId);
//        resp.legendCouponsPrice = prices;
//        return resp;
//    }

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
        long warId = request.royalWarId;
        long cityNodeId = RoyalCityNodeService.instance.getCityNode(userId);

        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, warId);

        RPCGetReinforceTroop.Response resp = new RPCGetReinforceTroop.Response();
        for (RoyalWarTroop t : RoyalTroopService.instance.getDefendTroopList(cityNodeId, warId,flagUser.getBattleField())) {
            resp.troops.add(RoyalViewService.instance.createTroopView(t));
        }
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetMarchTroopInfo.Response getMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
        RPCGetMarchTroopInfo.Response resp = new RPCGetMarchTroopInfo.Response();
        RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(request.troopId);
        Map<Integer, Integer> soldiers = troopInfo.getSoldiers();
//        if (troopInfo.isRallyLeader()) {
//            for (RoyalWarTroop partnerTroop : RoyalRallyService.instance.getPartnerTroops(troopInfo)) {
//                soldiers = GameUtility.add(soldiers, partnerTroop.getSoldiers());
//            }
//        }
        resp.soldiers = GameUtility.convertMapToIntList(soldiers);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWSyncTroop.Response rwSyncTroop(RequestContext context, RPCRWSyncTroop.Request request) {
        if (request.troopIds != null) {
            for (long troopId : request.troopIds) {
                RoyalWarTroop troop = RoyalTroopService.instance.getTroopInfo(troopId);
                if (troop != null) {
                    if (troop.getUserId() != request.userId) {
                        continue;
                    }
                    RoyalCommonResponse.addUpdateView(request.userId, RoyalViewService.instance.createTroopView(troop));
                } else {
                    RoyalCommonResponse.addDeleteView(request.userId, ViewTroop.class, troopId);
                }
            }
        }
        RPCRWSyncTroop.Response resp = new RPCRWSyncTroop.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWSyncBattleField.Response rwSyncBattleField(RequestContext context, RPCRWSyncBattleField.Request request) {
        RPCRWSyncBattleField.Response resp = new RPCRWSyncBattleField.Response();
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(request.userId);
        Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "user %d not join war", request.userId);
        resp.userBattleField = RoyalService.instance.createViewUserBattleField(user.getId(), user.getJoinWarId());
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWSyncMapData.Response rwSyncMapData(RequestContext context, RPCRWSyncMapData.Request request) {
        RPCRWSyncMapData.Response resp = new RPCRWSyncMapData.Response();
        int x = Math.max(Math.min(WorldRoyalMapManager.instance.getMapWidth() - 1, request.x), 0);
        int y = Math.max(Math.min(WorldRoyalMapManager.instance.getMapHeight() - 1, request.y), 0);
        long viewportNodeId = RoyalMapNode.toId(x, y);

        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(request.userId);
        if (user != null) {
            LoggerService.debug("rwSyncMapData user :{},warId:{},battleField:{}", request.userId,user.getJoinWarId(),user.getJoinBattleField());
            ViewMapData mapData = RoyalViewService.instance.createViewportMapData(viewportNodeId, user.getJoinWarId(),user.getJoinBattleField());
            resp.mapData = mapData;
            WorldRoyalMapManager.instance.changeUserViewport(user.getId(), viewportNodeId, user.getJoinWarId(),user.getJoinBattleField());
            RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());
            if (request.needCastle != null && request.needCastle && city != null) {
                RoyalMapNode cityNode = RoyalMapNodeManager.getInstance(user.getJoinWarId(),user.getJoinBattleField()).getMapNodeRead(user.getCityNodeId());
                ViewMapNode view = RoyalViewService.instance.createMapNodeView(cityNode);
                if (view != null)
                    resp.mapData.getNodes().add(view);
            }
        }
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWSyncMapThumbnail.Response rwSyncMapThumbnail(RequestContext context, RPCRWSyncMapThumbnail.Request request) {
        RPCRWSyncMapThumbnail.Response resp = new RPCRWSyncMapThumbnail.Response();
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(request.userId);
        ViewMapData mapData = RoyalViewService.instance.createViewportMapThumbnail(user, request.viewIndexes);
        resp.mapData = mapData;
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWUnSyncMapData.Response rwUnSyncMapData(RequestContext context, RPCRWUnSyncMapData.Request request) {
        WorldRoyalMapManager.instance.clearUserViewPort(request.userId, request.royalWarId);

        RPCRWUnSyncMapData.Response resp = new RPCRWUnSyncMapData.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetSmallMapData.Response getSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(request.royalWarId);
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(request.userId);
        RoyalAlliInfo alli = RoyalService.instance.findRoyalAlli(user.getAllianceId());
        WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(request.userId);

        List<Map> resultMap = RoyalCityNodeService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getList(
                "select c.user_id as uid, c.node_id as nid, u.alliance_id as aid, u.alliance_rank as ar, u.server_id as sv from " + RoyalWarNodeCity.EntryTableName + " c, "
                        + RoyalUserInfo.EntryTableName + " u where c.war_id=" + request.royalWarId + " and c.battle_field=" + wu.getJoinBattleField() + " and c.user_id=u.id;", new Object[] {});
        Ranking ranking = war.getRanking(wu.getJoinBattleField());
        List<RankUnit> units = ranking.topN(10);
        List<Long> top10 = new ArrayList<>();
        for (RankUnit unit : units) {
            top10.add(unit.getId());
        }
        List<Long> list = Lists.newArrayList();
        List<Integer> topNodes = Lists.newArrayList();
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
            if (top10.contains(userId)) {
                topNodes.add(RoyalMapNode.idToX(nodeId));
                topNodes.add(RoyalMapNode.idToY(nodeId));
            }
        }

        List<Integer> friendNodes = Lists.newArrayList();
        List<Integer> otherNodes = Lists.newArrayList();
        List<Integer> enemyNodes = Lists.newArrayList();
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
            friendNodes.add(RoyalMapNode.idToX(chiefNodeId));
            friendNodes.add(RoyalMapNode.idToY(chiefNodeId));
        }

        for (int idx = 0; idx < list.size(); idx += 5) {
            long userId = list.get(idx);
            long nodeId = list.get(idx + 1);
            long allianceId = list.get(idx + 2);
            int serverId = list.get(idx + 4).intValue();
            if (chiefNodeId - nodeId == 0) {
                continue;
            }
            if (user.getServerId() == serverId) {
                if (allianceId == user.getAllianceId()) {
                    if (userId != user.getId()) {
                        friendNodes.add(RoyalMapNode.idToX(nodeId));
                        friendNodes.add(RoyalMapNode.idToY(nodeId));
                    }
                } else {
                    if (RoyalWarStatus.inFightStage1(war.getStatus())) {
                        otherNodes.add(RoyalMapNode.idToX(nodeId));
                        otherNodes.add(RoyalMapNode.idToY(nodeId));
                    } else {
                        enemyNodes.add(RoyalMapNode.idToX(nodeId));
                        enemyNodes.add(RoyalMapNode.idToY(nodeId));
                    }
                }
            } else {
                enemyNodes.add(RoyalMapNode.idToX(nodeId));
                enemyNodes.add(RoyalMapNode.idToY(nodeId));
            }
        }

        RPCGetSmallMapData.Response resp = new RPCGetSmallMapData.Response();
        resp.userData = friendNodes;
        resp.enemyData = enemyNodes;
        resp.otherData = otherNodes;
        if (request.royalWarFindBoss) {
            resp.top10 = topNodes;
        }
        resp.userId = request.userId;
        resp.serverId = ConstantConfig.server_id;
        resp.innerReq = request;
        return resp;
    }

//    @RPCMethodAnnotation(auth = false)
//    public void lwAddSoldiers(RequestContext context, RPCLWAddSoldiers.Request request) {
//        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(request.userId);
//        if (army == null || army.getWarId() != request.legendWarId)
//            return;
//        Map<Integer, Integer> map = GameUtility.convertIntListToMap(request.soldiers);
//        army.addPuppets(map);
//        army.addSoldiers(map);
//        RoyalArmyService.instance.update(army);
//    }

    @RPCMethodAnnotation(auth = false)
    public RPCSendBackReinforce.Response sendBackReinforce(RequestContext context, RPCSendBackReinforce.Request request) {
        long userId = request.userId;
        long troopId = request.troopId;

        RoyalTroopService.instance.sendBackMarch(userId, troopId, MarchTimeType.Calc);
        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();
        msg.reinforce = RoyalCityNodeService.instance.getReinforceTroops(userId);
        return msg;
    }

//    @RPCMethodAnnotation(auth = false)
//    public void addLoginLog(RequestContext context, RPCAddLoginLog.Request request) {
//        LoggerService.addLoginLog(request.userId, request.deviceId, request.deviceModel, request.ip, request.deviceTrust, request.idfa, request.fromServerId);
//    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        response.gameServerId = ConstantConfig.server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void rwSyncCitySkin(RequestContext context, RPCRWSyncCitySkin.Request request) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(request.userId);
        if (city != null) {
            city.setCityEffect(request.cityEffect);
            city.setCityDecorationEffect(request.cityDecorationEffect);
            city.setMarchEffect(request.marchEffect);
            RoyalCityNodeService.instance.updateCityOnly(city);
            RoyalMapNodeManager.getInstance(city.getWarId(),city.getBattleField()).syncCityNodeView(city.getWarId(), city.getBattleField(), city.getUserId());
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.getInstance().setOnline(request.fromServerId, request.connectorId,context.getIoSession());
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWLeave.Response rwLeave(RequestContext context, RPCRWLeave.Request request) {
        long userId = request.userId;

        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        Assertion.notNull(city, RPCErrorType.ErrorDataError, "user %d has not join war", userId);

        long warId = city.getWarId();
        int battleField = city.getBattleField();
//        RoyalMapNode node = RoyalMapNodeManager.getInstance(warId, battleField).getMapNodeWrite(city.getNodeId());
//        Assertion.isFalse(node.isInBattle(), RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d has troop in battle", userId);
//        Assertion.isTrue(RoyalService.instance.hasNoTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has troop out city, not allowed to leave", userId);
        WorldRoyalMapManager.instance.clearUserViewPort(userId, city.getWarId());

        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        List<Long> troopIds = Lists.newArrayList();
        if (user.hasAlliance()) {
            troopIds = Lists.newArrayList(RoyalAllianceBattleManager.getInstance(warId).getAllianceBattle(user.getAllianceId()).getAllTroopIds().keySet());
        }
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoList(userId);
        Assertion.isTrue(troops.size() == 0, RPCErrorType.ErrorBattleTroopLimit, "rwLeave user:%d,has troops ",userId);

        List<Long> watcherIds = RoyalTowerManager.instance.getWatchTroopsIdList(userId);
        RoyalTowerManager.instance.clear(userId);

        RPCRWLeave.Response resp = new RPCRWLeave.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.clearAlliBattleTroopIds = troopIds;
        resp.clearWatcherTroopIds = watcherIds;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWExit.Response rwExit(RequestContext context, RPCRWExit.Request request) {
        long userId = request.userId;
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        Assertion.isNull(city, RPCErrorType.ErrorDataError, "user %d still in war", userId);
        RoyalWarUserWatch watch = RoyalService.instance.findUserWatch(userId, request.warId);
        Assertion.notNull(watch, RPCErrorType.ErrorDataError, "user %d do not in watching game", userId);
        watch.setQuit(true);
        RoyalService.instance.update(watch);
        WorldRoyalMapManager.instance.clearUserViewPort(userId, watch.getWarId());
        WorldRoyalUserManager.getInstance().refreshUser(userId);
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        List<Long> troopIds = Lists.newArrayList();
        if (user.hasAlliance()) {
            troopIds = Lists.newArrayList(RoyalAllianceBattleManager.getInstance(watch.getWarId()).getAllianceBattle(user.getAllianceId()).getAllTroopIds().keySet());
        }
//        List<Long> watcherIds = RoyalTowerManager.instance.getWatchTroopsIdList(userId);
//        RoyalTowerManager.instance.clear(userId);
        RPCRWExit.Response resp = new RPCRWExit.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.clearAlliBattleTroopIds = troopIds;
//        resp.clearWatcherTroopIds = watcherIds;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWInspire.Response rwInspire(RequestContext context, RPCRWInspire.Request request) {
        long userId = request.userId;
        int coin = request.coin;
        RoyalWarNodeCity cityNode = RoyalCityNodeService.instance.getCity(userId);
        Assertion.notNull(cityNode, RPCErrorType.ErrorDataError, "user %d not in war", userId);
        long warId = cityNode.getWarId();
        RoyalWarInspire inspire = RoyalService.instance.getOrCreateInspire(userId, warId);
        Assertion.notNull(inspire, RPCErrorType.ErrorDataError, "user %d war %d inspire is null", userId, warId);
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        RoyalService.instance.checkInspireCount(war, inspire);
        Assertion.isTrue(RoyalWarConfManager.getInstance().canInspire(inspire.getInspireCount()), RPCErrorType.ErrorDataError,
                "user %d war %d status %s inspire count max", userId, warId, war.getStatus().name());
        int stage = RoyalWarStatus.getFightStage(war.getStatus());
        Assertion.isTrue(stage > 0, RPCErrorType.ErrorDataError, "user %d war %d not in fight", userId, warId);
        int cost = RoyalWarConfManager.getInstance().getInspireCost(stage - 1, inspire.getInspireCount());
        Assertion.isTrue(cost != -1, RPCErrorType.ErrorDataError, "user %d inspire count %d conf error", userId, inspire.getInspireCount());
        if (cost > 0) {
            Assertion.isTrue(coin >= cost, RPCErrorType.ErrorDataError, "user %d has not enough coin to inspire, have %d need %d", userId, coin, cost);
        }
        inspire.setLastInspireTime(Time.nowInt());
        inspire.inspire();
        List<Integer> effects = inspire.getEffects();
        RandomElementFactory<Integer> fac = new RandomElementFactory<>();
        for (int i = 0; i < effects.size(); i++) {
            RoyalWarInspireConf conf = ConfigManager.getInstance().getRoyalWarInspireConfs().get(i + 1);
            fac.add(i, conf.getHeavy().get(stage - 1));
        }
        int bonusCount = ConfigManager.getInstance().getRoyalWarConstantConf().getInspireSeniorCount();
        int turn = inspire.getInspireTotalCount() / bonusCount + 1;
        int tcount = inspire.getInspireTotalCount() % bonusCount;
        int index = -1;
        if (tcount == bonusCount - 1 && effects.get(effects.size() - 1) < turn) {
            index = effects.size() - 1;
        } else {
            for (int i = 0; i < 100; i++) {
                index = fac.get();
                if (index == effects.size() - 1 && effects.get(index) >= turn) {
                    index = -1;
                    continue;
                }
                break;
            }
        }
        Assertion.isTrue(index != -1, RPCErrorType.ErrorDataError, "inspire generate effect error!");
        RoyalWarInspireConf inspireConf = ConfigManager.getInstance().getRoyalWarInspireConfs().get(index + 1);
        effects.set(index, effects.get(index) + 1);
        inspire.setInspireTotalCount(inspire.getInspireTotalCount() + 1);
        RoyalService.instance.update(inspire);
        Map<Integer, Integer> inspireEffects = Maps.newHashMap();
        List<Integer> effect = inspireConf.getEffect();
        int lvValue = inspireConf.getLvValue();
        for (int gid : effect) {
            GameUtility.addAnyValue(inspireEffects, gid, lvValue);
        }
        cityNode.setBuffs(GameUtility.add(cityNode.getBuffs(), inspireEffects));
        RoyalCityNodeService.instance.updateCity(cityNode);
        RPCRWInspire.Response resp = new RPCRWInspire.Response();
        resp.innerReq = request;
        resp.pay = cost;
        resp.effects = inspire.getEffects();
        resp.canInspire = RoyalWarConfManager.getInstance().canInspire(inspire.getInspireCount());
        resp.cost = RoyalWarConfManager.getInstance().getInspireCost(stage - 1, inspire.getInspireCount());
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWUseItem.Response useItem(RequestContext context, RPCRWUseItem.Request request) {
    	RPCRWUseItem.Response resp = new RPCRWUseItem.Response();
        long userId = request.userId;
        long warId = request.royalWarId;
        int gid = request.gid;
        int level = request.level;
        int count = request.count;
        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(request.userId, request.royalWarId);
        Assertion.isTrue(count <= 1000, RPCErrorType.ErrorDataError, "user %d buy item %d count over limit", userId, gid);
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorDataError, "user %d war is null or not in fight stage", userId);

        GlobalType gt = GlobalType.get(gid);
        switch (gt) {
        case itemMarchSpeepUp:{
            long troopId = Long.parseLong(request.extData);
            SpeedUpMarchItemProcessor.speedUpMarch(warId, flagUser.getBattleField(), troopId, gid, level);
        }
            break;
        case itemRecall: {
            long troopId = Long.parseLong(request.extData);
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            RoyalMapNode toNode = RoyalMapNodeManager.getInstance(warId,troopInfo.getBattleField()).getMapNodeWrite(troopInfo.getToNodeId());

            if (troopInfo.getStatus() == TroopStatus.stay) {
                Assertion.isFalse(toNode.isInBattle(), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is in battle", troopInfo.getUserId(), troopInfo.getId());
                resp.recallMarchTroopAndCostItemOrMojo = false;
            } else {
                resp.recallMarchTroopAndCostItemOrMojo = true;
            }
            RoyalTroopService.instance.recallMarch(userId, troopId);
        }
            break;
        case itemMoveCityAdvance:{
            Assertion.isTrue(RoyalCityNodeService.instance.hasNoBattleTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has battle troop, cannot open shield", userId);
            Long moveTo = null;
            CityMoveType moveType = CityMoveType.RandomMove;
            if (request.extData != null && request.extData2 != null) {
                moveTo = RoyalMapNode.toId(Integer.parseInt(request.extData), Integer.parseInt(request.extData2));
                moveType = CityMoveType.AdvanceMove;
                RoyalMoveCityFrequencyManager.checkFreq(warId, moveTo, request.userId);
            }

            WorldRoyalMapManager.instance.moveTo(request.userId, moveType, moveTo, flagUser.getBattleField(),false);

            long nodeId = RoyalCityNodeService.instance.getCityNode(userId);
            resp.royalPosX = RoyalMapNode.idToX(nodeId);
            resp.royalPosY = RoyalMapNode.idToY(nodeId);
        }
            break;
        case itemMoveCityRandom:
//            List<WorldRoyalMapRegion> regions = WorldRoyalMapRegionManager.getInstance(warId,flagUser.getBattleField()).getVaildRegionsByStatus(war.getStatus());
            long moveTo = WorldRoyalMapRegionManager.getInstance(warId,flagUser.getBattleField()).getRandomCityNodeId();
            WorldRoyalMapManager.instance.moveTo(request.userId, CityMoveType.RandomMove, moveTo, flagUser.getBattleField(),false);
            long nodeId = RoyalCityNodeService.instance.getCityNode(userId);
            resp.royalPosX = RoyalMapNode.idToX(nodeId);
            resp.royalPosY = RoyalMapNode.idToY(nodeId);
            break;
        case itemRWProtect:
//            Assertion.isTrue(ConfigManager.getInstance().getRoyalWarConstantConf().getStageUnlockInts(war.getStatus()).contains(RoyalWarStageAttack.canProtect.id()), RPCErrorType.ErrorRoyalWar1,
//                    "user {} not allow to use this item in cur stage", userId);
            Assertion.isFalse(RoyalCityNodeService.instance.hasAggressTroop(userId), RPCErrorType.ErrorLegendWarLimit, "user %d has battle troop, cannot open shield", userId);
            RoyalBuffService.instance.useBuff(userId, gid, level, count);
            break;
        case itemRWFog: {
            RoyalBuffService.instance.useBuff(userId, gid, level, count);
        }
            break;
        case itemRW1: {//黑客攻击
        	Long targetUserId = request.targetUserId;
        	Assertion.notNull(targetUserId, RPCErrorType.ErrorDataError, "target user %d is null", userId);
        	RoyalWarFlagUser targetFlagUser = RoyalWarFlagService.instance.findFlagUser(targetUserId, request.royalWarId);
        	Assertion.notNull(targetFlagUser, RPCErrorType.ErrorDataError, "target flag user %d is null", targetUserId);
        	WorldRoyalUser targetUser = WorldRoyalUserManager.getInstance().getUserRead(targetUserId);
        	Assertion.notNull(targetUser, RPCErrorType.ErrorDataError, "target user %d is null", targetUserId);
        	RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(warId,flagUser.getBattleField()).getMapNodeRead(targetUser.getCityNodeId());
        	Assertion.notNull(targetNode, RPCErrorType.ErrorDataError, "targetNode %d is null", targetUserId);
        	Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());

        	List<Long> userIds = Lists.newArrayList();
        	userIds.add(userId);
        	userIds.add(targetUserId);
        	RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(targetUserId);
        	Assertion.notNull(city, RPCErrorType.ErrorDataError, "targetCity %d is null", targetUserId);
        	BurningBuild burningBuild = BurningBuild.of(city.getCurHp(), city.getMaxHp(), 0);
        	Set<Long> attackerMap = Sets.newHashSet();
        	Set<Long> defenderMap = Sets.newHashSet();
        	attackerMap.add(userId);
        	defenderMap.add(targetUserId);

        	Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> deathSoliderMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> killSoliderMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> killSoldierPopMap = Maps.newHashMap();

            long totalPopulation = 0;

            RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(targetUserId);
            survivedSoldierMap.put(targetUserId, army.getSoldierMap());
            totalPopulation += WarriorConfManager.getInstance().getWarriorPopulation(army.getSoldierMap());

            List<RoyalWarTroop> reinforceTroops = RoyalTroopService.instance.getDefendTroopList(targetNode.getId(), warId, targetFlagUser.getBattleField());
            for(RoyalWarTroop troop : reinforceTroops) {
            	defenderMap.add(troop.getUserId());
            	survivedSoldierMap.put(troop.getUserId(), troop.getSoldiers());
            	totalPopulation += WarriorConfManager.getInstance().getWarriorPopulation(troop.getSoldiers());
            	if(!userIds.contains(troop.getUserId())) {
            		userIds.add(troop.getUserId());
            	}
            }

            Map<Long, Integer> powerLoseMap = RoyalBattleResultService.instance.processPowerLose(woundedSoliderMap, deathSoliderMap);

            Map<Long, Integer> killEnemyScores = RoyalBattleResultService.instance.calcKillScore(userIds, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackerMap, defenderMap, RoyalBattleService.instance.getBattleStage(war.getStatus())); // 战斗积分,杀敌
        	RoyalBattleResultService.instance.createItemPvpMail(targetNode, burningBuild, true, true, userIds, attackerMap, defenderMap, powerLoseMap,  survivedSoldierMap, woundedSoliderMap, deathSoliderMap,
                    killSoliderMap,killSoldierPopMap, killEnemyScores, warId,gid);
            RoyalBuffService.instance.useBattleBuff(targetUserId, gid, level, count);

            Set<Long> watchers = Sets.newHashSet(WorldRoyalMapManager.instance.findWatchersWithNode(targetNode));
            RoyalOptimizeManager.sendItemEffectMessage(watchers, targetNode.x(), targetNode.y(), gid);

            resp.rwDefenderPopulation = totalPopulation;
        }
            break;
        case itemRW3: {//尖刺护甲
            RoyalBuffService.instance.useBattleBuff(userId, gid, level, count);
        }
            break;
        case itemRW6: {//核弹
        	Long targetUserId = request.targetUserId;
        	Assertion.notNull(targetUserId, RPCErrorType.ErrorDataError, "target user %d is null", userId);
        	RoyalWarFlagUser targetFlagUser = RoyalWarFlagService.instance.findFlagUser(targetUserId, request.royalWarId);
        	Assertion.notNull(targetFlagUser, RPCErrorType.ErrorDataError, "target flag user %d is null", targetUserId);
        	WorldRoyalUser targetUser = WorldRoyalUserManager.getInstance().getUserRead(targetUserId);
        	Assertion.notNull(targetUser, RPCErrorType.ErrorDataError, "target user %d is null", targetUserId);
        	RoyalMapNode targetNode = RoyalMapNodeManager.getInstance(warId,flagUser.getBattleField()).getMapNodeRead(targetUser.getCityNodeId());
        	Assertion.notNull(targetNode, RPCErrorType.ErrorDataError, "targetNode %d is null", targetUserId);
        	Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());

        	List<Long> userIds = Lists.newArrayList();
        	userIds.add(userId);
        	userIds.add(targetUserId);
        	RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(targetUserId);
        	Assertion.notNull(city, RPCErrorType.ErrorDataError, "targetCity %d is null", targetUserId);
        	Assertion.isTrue(city.getNuclearCount() < ConfigManager.getInstance().getRoyalWarConstantConf().getNuclearLimit(), RPCErrorType.ErrorDataError, "targetCity %d nuclear count max", targetUserId);
        	RoyalUserInfo targetUserInfo = RoyalService.instance.findRoyalUser(targetUserId);
        	BurningBuild burningBuild = RoyalCityNodeService.instance.damage(targetUserInfo);

        	Set<Long> attackerMap = Sets.newHashSet();
        	Set<Long> defenderMap = Sets.newHashSet();
        	attackerMap.add(userId);
        	defenderMap.add(targetUserId);

        	Map<Long, Map<Integer, Integer>> allSoldierMap = Maps.newHashMap();
        	Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> deathSoliderMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> killSoliderMap = Maps.newHashMap();
            Map<Long, Map<Integer, Integer>> killSoldierPopMap = Maps.newHashMap();

            RoyalWarArmy targetArmy = RoyalArmyService.instance.getUserArmy(targetUserId);
        	List<RoyalWarTroop> reinforceTroops = RoyalTroopService.instance.getDefendTroopList(targetNode.getId(), warId, targetFlagUser.getBattleField());
        	LoggerService.debug("Royal use nuclear user:{}, target:{},reinforceTroops:{}",userId,targetUserId,reinforceTroops.size());

        	int totalPopulation = 0;
        	if(!targetArmy.getSoldierMap().isEmpty()) {
        		allSoldierMap.put(targetUserId, targetArmy.getSoldierMap());
        		totalPopulation += WarriorConfManager.getInstance().getWarriorPopulation(targetArmy.getSoldierMap());
        	}
        	for(RoyalWarTroop reinTroop : reinforceTroops) {
        		allSoldierMap.put(reinTroop.getUserId(), reinTroop.getSoldiers());
        		totalPopulation += WarriorConfManager.getInstance().getWarriorPopulation(reinTroop.getSoldiers());
                if(!userIds.contains(reinTroop.getUserId())) {
                    userIds.add(reinTroop.getUserId());
                }
        		defenderMap.add(reinTroop.getUserId());
        		LoggerService.debug("Royal use nuclear reinforce user:{}, target:{},reinforceTroop:{},soliders:{}",userId,targetUserId,reinTroop.getUserId(),reinTroop.getSoldiers());
        	}
        	RoyalWarItemConf royalItemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(gid);

        	List<Integer> killEffects = royalItemConf.getEffect1();
        	int killRate = killEffects.get(0);
        	int max = killEffects.get(1);
            int min = killEffects.get(2);
        	float realRate = killRate * 0.001f;
            boolean needCeil = false;
        	if (totalPopulation <= min) {
                realRate = 1;
            } else {
                if (totalPopulation * (killRate * 0.001f) > max) {
                    realRate = max * 1f / totalPopulation;
                } else if (totalPopulation * (killRate * 0.001f) < min) {
                    needCeil = true;
                    realRate = min * 1f / totalPopulation;
                }
            }
        	LoggerService.debug("use nuclear user:{},target:{},totalPopulation:{},killRate:{},max:{},min{},realRate:{}",userId,targetUserId,totalPopulation,killRate,max,min,
                    realRate);

        	Map<Integer,Integer> allWoundedMap = Maps.newHashMap();
        	Map<Integer,Integer> allWoundedPopMap = Maps.newHashMap();
        	for(Entry<Long, Map<Integer, Integer>> entry : allSoldierMap.entrySet()) {
        		long uid = entry.getKey();
        		Map<Integer,Integer> solidersMap = entry.getValue();
        		Map<Integer,Integer> woundSolidersMap = GameUtility.multi(solidersMap, realRate, needCeil);
        		woundedSoliderMap.put(uid, woundSolidersMap);
        		survivedSoldierMap.put(uid, GameUtility.dec(solidersMap, woundSolidersMap));
        		allWoundedMap = GameUtility.add(allWoundedMap, woundSolidersMap);
        	}
        	killSoliderMap.put(userId, allWoundedMap);
        	for(Entry<Integer, Integer> entry : allWoundedMap.entrySet()) {
        		allWoundedPopMap.put(entry.getKey(), entry.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()));
        	}
        	killSoldierPopMap.put(userId, allWoundedPopMap);

        	Map<Long, Integer> powerLoseMap = RoyalBattleResultService.instance.processPowerLose(woundedSoliderMap, deathSoliderMap);

            Map<Long, Integer> killEnemyScores = RoyalBattleResultService.instance.calcKillScore(userIds, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackerMap, defenderMap, RoyalBattleService.instance.getBattleStage(war.getStatus())); // 战斗积分,杀敌
        	RoyalBattleResultService.instance.createItemPvpMail(targetNode, burningBuild, true, true, userIds, attackerMap, defenderMap, powerLoseMap,  survivedSoldierMap, woundedSoliderMap, deathSoliderMap,
                    killSoliderMap,killSoldierPopMap, killEnemyScores, warId,gid);
        	LoggerService.debug("use nuclear user:{},target:{},killEnemyScores:{}",userId, targetUserId, killEnemyScores);
        	if(killEnemyScores.get(userId) != null && killEnemyScores.get(userId) > 0) {
                int score = killEnemyScores.get(userId);
                score = ConfigManager.getInstance().getRoyalWarConstantConf().processScore(score);
                LoggerService.debug("use nuclear user:{},target:{},ratio score:{}",userId, targetUserId, score);
        		RoyalRewardService.instance.giveReward(userId, GlobalType.rwScore.id(), 0, score);
                RoyalBattleResultService.instance.createUserScoreLog(userId, score, warId, 0, 0, war.getStatus(), RoyalWarScoreType.ItemRw6);
        	}
        	//先扣自己的 再处理协防的
        	if(woundedSoliderMap.get(targetArmy.getUserId()) != null) {
        		targetArmy.addWoundeds(woundedSoliderMap.get(targetArmy.getUserId()));
            	targetArmy.removeSoldiers(woundedSoliderMap.get(targetArmy.getUserId()));
        	}

        	RoyalArmyService.instance.update(targetArmy);

        	for(RoyalWarTroop reinTroop : reinforceTroops) {
        		reinTroop.setSoldiers(survivedSoldierMap.get(reinTroop.getUserId()));
        		RoyalTroopService.instance.update(reinTroop);
        		if(reinTroop.getSoldiers().isEmpty())
        			RoyalTroopService.instance.safeRemove(reinTroop);

        		RoyalWarArmy reinArmy = RoyalArmyService.instance.getUserArmy(reinTroop.getUserId());
        		if(reinArmy != null) {
        			reinArmy.addWoundeds(woundedSoliderMap.get(reinTroop.getUserId()));
        			RoyalArmyService.instance.update(reinArmy);
        		}
        	}
            RoyalBuffService.instance.useBattleBuff(targetUserId, gid, level, count);
            city.setNuclearCount(city.getNuclearCount() + 1);
            RoyalCityNodeService.instance.updateCity(city);

            Set<Long> watchers = Sets.newHashSet(WorldRoyalMapManager.instance.findWatchersWithNode(targetNode));
            RoyalOptimizeManager.sendItemEffectMessage(watchers, targetNode.x(), targetNode.y(), gid);
        }
            break;
        default:
            break;
        }
        resp.battleFiled = flagUser.getBattleField();
        resp.userId = userId;
        resp.innerReq = request;
        resp.uniqueId = UUID.randomUUID().toString();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWQueryRankInMap.Response rwQueryRank(RequestContext context, RPCRWQueryRankInMap.Request request) {
        long userId = request.userId;
        long warId = request.warId;
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(wu, RPCErrorType.ErrorDataError, "user %d not in game", userId);
        int battleField = wu.getJoinBattleField();
        Assertion.isTrue(battleField > 0, RPCErrorType.ErrorDataError, "user %d not in battleField", userId);
        RPCRWQueryRankInMap.Response resp = new RPCRWQueryRankInMap.Response();
        resp.innerReq = request;
        resp.totalRank = RoyalService.instance.getTotalRank(war, userId);
        resp.fightRank = RoyalService.instance.getBattleFieldRank(war, battleField, userId);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void rwDebugAddScore(RequestContext context, RPCRWDebugAddScore.Request request) {
        long userId = request.userId;
        long score = request.score;
        RoyalWarNodeCity cityNode = RoyalCityNodeService.instance.getCity(userId);
        if (cityNode != null) {
            RoyalWarFlagService.instance.changeScore(userId, score);
        } else {
            LoggerService.error("RoyalMapHandler rwDebugAddScore user {} out, can't add score", userId);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRWAirdropBuy.Response rwAirdropBuy(RequestContext context, RPCRWAirdropBuy.Request request) {
        long userId = request.userId;
        long warId = request.warId;
        int gid = request.gid;
        int level = request.level;
        int idx = request.idx;
//        int stage = request.stage;

        WorldRoyalWar worldRoyalWar = WorldRoyalWarManager.getInstance().getWarRead(warId);

        RoyalWarAirdrop airdrop = RoyalService.instance.getAirdrop(userId, warId, worldRoyalWar.getStatus().id(), gid, level, idx);
        Assertion.notNull(airdrop, RPCErrorType.ErrorDataError, "rwAirdropBuy airdrop is null user: %d,warId: %d,battleField: %d,gid:%d,level:%d,idx:%d",userId, warId, worldRoyalWar.getBattleField(), gid, level, idx);
        Assertion.isTrue(airdrop.getStatus() == 0, RPCErrorType.ErrorDataError, "rwAirdropBuy airdrop already buy user: %d,warId: %d,stage: %d,gid:%d,level:%d,idx:%d",userId, warId, worldRoyalWar.getBattleField(), gid, level, idx);

        List<Integer> effect = airdrop.getEffect();
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId);
        army.addAllSoldiers(GameUtility.convertIntListToMap(effect));
        army.addSoldiers(GameUtility.convertIntListToMap(effect));
        airdrop.setStatus(1);
        RoyalService.instance.updateAirdrop(airdrop);

        RoyalArmyService.instance.update(army);

        RPCRWAirdropBuy.Response response = new RPCRWAirdropBuy.Response();
        response.innerReq = request;
        response.airdrop = airdrop.toView();

        return response;
    }

}
