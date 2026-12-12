package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.CarnivalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf.SuperCarnivalTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalIndependentActivityConf;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMember;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuerySpecialWarSoliderCount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarErrorTip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalIndependentWarInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalSeizeHallSetAttack;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarHieronProtect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarHospitalHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarHospitalHeal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarHospitalSpeedup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarJoinInternal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarKickEnemy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarLeaveInternal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarOfficerUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarRobInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarSimpleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalRobAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.AutomaticKMService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalOfficerManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalRobService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarUser;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalTreatEvent;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

@RPCAnnotation
public class SuperCarnivalWarHandler {

    private void routeErrorTip(final int toServerId, final long userId, final int sid, final int error) {
        RPCSTWarErrorTip.Request request = new RPCSTWarErrorTip.Request();
        request.error = error;
        request.userId = userId;
        request.errorSid = sid;
        request.toServerId = toServerId;
        request.fromServerId = ConstantConfig.server_id;

        boolean success = GSService.instance.sendCrossRequest(request);
        if (!success) {
            LoggerService.debug("routeMsg stwar error toserver:{},userId:{},sid:{},request:{} ", toServerId, userId, sid, request);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void superCarnivalWarHieronProtect(RequestContext context, RPCSuperCarnivalWarHieronProtect.Request request) {
        for (long userId : request.protectUserIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            MapNodeManager.getInstance().syncCityNodeView(user);
        }
    }

    @RPCMethodAnnotation
    public RPCSuperCarnivalIndependentWarInfo.Response superCarnivalIndependentWarInfo(RequestContext context,
            RPCSuperCarnivalIndependentWarInfo.Request request) {
        UserInfo user = context.getUser();
        SuperCarnivalIndependentActivityConf conf = SuperCarnivalIndependentActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d super carnival war act not exists", user.getId());
        RPCSuperCarnivalIndependentWarInfo.Response resp = new RPCSuperCarnivalIndependentWarInfo.Response();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null && !war.isIndependent()) {
            war = null;
        }
        fillSuperCarnivalWarInfo(user, conf, resp, war);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperCarnivalWarInfo.Response superCarnivalWarInfo(RequestContext context, RPCSuperCarnivalWarInfo.Request request) {
        UserInfo user = context.getUser();
        SuperCarnivalActivityConf conf = SuperCarnivalActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d super carnival war act not exists", user.getId());
        RPCSuperCarnivalWarInfo.Response resp = new RPCSuperCarnivalWarInfo.Response();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null && war.isIndependent()) {
            war = null;
        }
        fillSuperCarnivalWarInfo(user, conf, resp, war);
        return resp;
    }

    private void fillSuperCarnivalWarInfo(UserInfo user, SuperCarnivalActivityConf conf, RPCSuperCarnivalWarInfo.Response resp, SuperCarnivalWar war) {
        SuperCarnivalTaskConf taskConf = conf.getTaskLevel(CityService.instance.getCityLevel(user.getId()));
        resp.stage = CarnivalWarStatus.Waitting.id();
        resp.warId = 0l;
        resp.timeLeft = 0l;

        long now = Time.nowLong();

        JdbcDBTool dbTool = SuperCarnivalDbToolManager.instance.getReadDbTool();

        if (war != null && war.getWeekStartTime() <= now && now <= war.getFinishTime() + Time.Day) {
            if (now <= war.getStartTime()) {
                resp.stage = CarnivalWarStatus.Waitting.id();
                resp.timeLeft = (war.getStartTime() - now) / Time.Second;
            } else if (Time.nowLong() <= war.getFinishTime()) {
                resp.stage = CarnivalWarStatus.Fight.id();
                resp.timeLeft = (war.getFinishTime() - now) / Time.Second;
            } else if (Time.nowLong() <= war.getFinishTime() + Time.Day) {
                resp.stage = CarnivalWarStatus.Finish.id();
                resp.timeLeft = (war.getFinishTime() + Time.Day - now) / Time.Second;
            }
            resp.warId = war.getId();
            for (SuperCarnivalWarRealm realm : war.getRealmMap().values()) {
                ViewSTWarSimpleInfo view = new ViewSTWarSimpleInfo();
                view.serverId = realm.getServerId();
                view.serverFlag = SpaceWarDataManager.instance.getKingdomFlag(realm.getServerId());
                view.kingdomName = SpaceWarDataManager.instance.getKingdomStr(realm.getServerId());
                resp.realmList.add(view);
            }

            SuperCarnivalWarUser warUser = SuperCarnivalDbToolManager.instance.findWarUser(war.getId(), user.getId());
            if (warUser != null) {
                resp.score = warUser.getScore();
                resp.rank = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + SuperCarnivalWarUser.EntryTableName + " where war_id=" + war.getId()
                        + " and ((score >" + warUser.getScore() + ") or (score=" + warUser.getScore() + " and user_id<=" + user.getId() + "))");
                taskConf = conf.getTaskLevel(warUser.getCityLvl());
            }
        }
        resp.hospital = war != null ? SuperCarnivalHospitalService.instance.getHospitalView(user.getId()) : new ViewSuperCarnivalWarHospital();
        resp.desc = conf.getBase().getContent3("3", user.getLanguage());
        resp.targets = taskConf.getActivityTask();
        resp.rankRewards = conf.toRankRewardView();
        resp.scorePoints = conf.toScorePointsView();
        if (war!= null && war.isSeizeHall()) {
            List<ViewSuperCarnivalRobAlliance> robAlliancesView = SuperCarnivalRobService.instance.getSuperCarnivalRobAllianceViewList();
            resp.robAlliances = robAlliancesView;
            resp.canRob = robAlliancesView.stream().map(c -> c.id).collect(Collectors.toList()).contains(user.getAllianceId());
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void superCarnivalWarJoin(RequestContext context, RPCSuperCarnivalWarJoin.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        SpaceWarService.instance.checkJoinSpecialWarLimit2(user);
        SuperCarnivalService.instance.checkJoinSpecialWarLimit2(user);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(ExpeditionWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join expedition war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        //Assertion.isFalse(SurvialWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
        if (akm != null) {
            Assertion.isTrue(akm.getAutoState() != 1, RPCErrorType.ErrorDataError, "user %d autoState == 1", user.getId());
        }
        long nodeId = MapNode.toId(request.x, request.y);
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());
        Assertion.isTrue(war.isFight(), RPCErrorType.ErrorSuperCarnivalWarNotStart, "super carnival war %d is not in war time", war.getId());
        Assertion.isTrue(user.getJumpedCityNodeId() != nodeId, RPCErrorType.ErrorDataError, "user %d already jumped to space war, oldNode:%d, newNode:%d", user.getId(), user.getJumpedCityNodeId(),
                nodeId);
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(GlobalConf.instance.getSuperCarnivalWarCityLevel() <= cityLevel, RPCErrorType.ErrorDataError, "user %d city level limit", user.getId());

        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorDataError, "user %d has troop in battle, not allowed to recall", user.getId());

        MapNode city = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        for (Entry<Long, Long> ent : city.getDefendTroops().entrySet()) {
            TroopService.instance.sendBackMarch(ent.getValue(), ent.getKey(), MarchTimeType.Calc);
        }
        TroopService.instance.safeRemoveTroops(user.getId());

        Assertion.isTrue(war.getRealmMap().containsKey(request.serverId), RPCErrorType.ErrorDataError, "user %d not join %d server carnival war", user.getId(), request.serverId);
        Assertion.isTrue(user.getFromServerId() != request.serverId, RPCErrorType.ErrorDataError, "user %d not join %d server carnival war", user.getId(), request.serverId);

        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d is jumped to other svr", user.getId());
        RPCSuperCarnivalWarJoinInternal.Request jumpReq = new RPCSuperCarnivalWarJoinInternal.Request();
        jumpReq.commonRequest.sid = request.commonRequest.sid;
        jumpReq.warId = war.getId();
        jumpReq.x = request.x;
        jumpReq.y = request.y;
        CrossKingdomWarService.instance.routeToSvr(context, request.serverId, jumpReq);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSuperCarnivalWarJoinInternal.Response superCarnivalWarJoinInternal(RequestContext context, RPCSuperCarnivalWarJoinInternal.Request request) {
        long newNodeId = MapNode.toId(request.x, request.y);
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        WorldUserManager.getInstance().setOnline(user.getId(), context.getIoSession(), false);

        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());
        Assertion.isTrue(war.isFight(), RPCErrorType.ErrorDataError, "space war %d is not in war time", war.getId());
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(request.userId);
        Assertion.isTrue(troops == null || troops.size() == 0, RPCErrorType.ErrorDataError, "carnival war user %d has troop outside, can not join other server", user.getId());
        Assertion.isTrue(WorldMapManager.instance.isCityRectClear(newNodeId), RPCErrorType.ErrorDataError, "space kingdom war %d ,user %d new city node (%d, %d) not clear", war.getId(), user.getId(),
                request.x, request.y);

        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d is jumped to other svr", user.getId());
        SuperCarnivalService.instance.joinWar(user, war, request.x, request.y);
        CityService.instance.refreshUserEffects(user);

        RPCSuperCarnivalWarJoinInternal.Response resp = new RPCSuperCarnivalWarJoinInternal.Response();
        resp.innerReq = request;
        resp.allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(user);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void superCarnivalWarKickEnemy(RequestContext context, RPCSuperCarnivalWarKickEnemy.Request request) {
        for (long userId : request.kickUserIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            WorldUserManager.getInstance().refreshUser(userId);
            CrossKingdomWarService.instance.backToLocalServer(user);
            CommonResponse.updateUserSimpleView(userId);
            CommonResponse.get(user.getId()).getMessage().getUpdate().userInfo = ViewService.instance.createUserInfoView(user.getId());
            CommonResponse.get(user.getId()).getMessage().getUpdate().userInfo.serverId = user.getFromServerId();
            CommonResponse.get(user.getId()).getMessage().getUpdate().x = MapNode.idToX(user.getCityNodeId());
            CommonResponse.get(user.getId()).getMessage().getUpdate().y = MapNode.idToY(user.getCityNodeId());
            LoggerService.debug("back to local server user {} in attackersBackToLocalServer", user.getId());
        }
    }

    @RPCMethodAnnotation(noReturn = true)
    public void superCarnivalWarLeave(RequestContext context, RPCSuperCarnivalWarLeave.Request request) {
        UserInfo user = context.getUser();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());
        Assertion.isTrue(war.isFight(), RPCErrorType.ErrorDataError, "space war not exists, user id %d", user.getId());

        RPCSuperCarnivalWarLeaveInternal.Request jumpReq = new RPCSuperCarnivalWarLeaveInternal.Request();
        jumpReq.commonRequest.sid = request.commonRequest.sid;
        CrossKingdomWarService.instance.routeToSvr(context, user.getJumpedServerId(), jumpReq);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSuperCarnivalWarLeaveInternal.Response superCarnivalWarLeaveInternal(RequestContext context, RPCSuperCarnivalWarLeaveInternal.Request request) {
        RPCSuperCarnivalWarLeaveInternal.Response resp = new RPCSuperCarnivalWarLeaveInternal.Response();
        WorldUser user = WorldUserManager.getInstance().getUserRead(request.userId);
        if (WorldUserManager.getInstance().hasBattleTroop(user.getId())) {
            routeErrorTip(request.fromServerId, request.userId, request.commonRequest.sid, RPCErrorType.ErrorMoveCityWithBattleTroopLimit.id());
            throw RPCExceptions.error(RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d is in battle", request.userId);
        } else {
            List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
            if (troops.size() > 0) {
                routeErrorTip(request.fromServerId, request.userId, request.commonRequest.sid, RPCErrorType.ErrorBattleTroopLimit.id());
            }
            Assertion.isTrue(troops.size() == 0, RPCErrorType.ErrorBattleTroopLimit, "user %d has troop out city, not allowed to leave", user.getId());
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(user.getAllianceId());
            if (allianceBattle != null) {
                resp.allianceBattles = Lists.newArrayList(allianceBattle.getAllTroopIds().keySet());
            }
            CrossKingdomWarFightService.instance.leaveWar(Lists.newArrayList(request.userId));
        }
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void superCarnivalWarOfficeUpdate(RequestContext context, RPCSuperCarnivalWarOfficerUpdate.Request request) {
        SuperCarnivalOfficerManager.instance.loadOtherSvrMembers();
        for (long userId : request.officers) {
            if (userId != KingdomMember.DefaultUser) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                CityService.instance.refreshUserEffects(user);
            }
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSuperCarnivalWarHospitalHarvest.Response harvestHospital(RequestContext context, RPCSuperCarnivalWarHospitalHarvest.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        if (user.isLocalUser()) {
            Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d not allow do harvest op in local server when fly to other server", user.getId());
        } else {
            Assertion.isTrue(user.isJumpedToServer(ConstantConfig.server_id), RPCErrorType.ErrorDataError, "user %d not allowd do harvest op in other server when war end", user.getId());
        }

        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war is null", user.getId());

        SuperCarnivalHospitalService.instance.harvestHospital(user, "super-carnival-harvest");

        RPCSuperCarnivalWarHospitalHarvest.Response resp = new RPCSuperCarnivalWarHospitalHarvest.Response();
        resp.hospital = SuperCarnivalHospitalService.instance.getHospitalView(user.getId());
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSuperCarnivalWarHospitalHeal.Response healHospital(RequestContext context, RPCSuperCarnivalWarHospitalHeal.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        if (user.isLocalUser()) {
            Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d not allow do harvest op in local server when fly to other server", user.getId());
        } else {
            Assertion.isTrue(user.isJumpedToServer(ConstantConfig.server_id), RPCErrorType.ErrorDataError, "user %d not allowd do harvest op in other server when war end", user.getId());
        }
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war not exists", user.getId());
        Assertion.isTrue(war.isFight(), RPCErrorType.ErrorDataError, "user %d not alowed do this op while war not in fight", war.getId());

        SuperCarnivalWarHospital hospital = SuperCarnivalHospitalService.instance.findHospital(war.getId(), user.getId());
        Assertion.isFalse(hospital.getWoundMap().isEmpty(), RPCErrorType.ErrorDataError, "user %d hospital has troop, need harvest", user.getId());
        Assertion.isTrue(hospital.getTreatMap().isEmpty(), RPCErrorType.ErrorDataError, "user %d hospital has troop, need harvest", user.getId());

        List<BuildingProduction> newProdList = Lists.newArrayList();
        for (int i = 0; i < request.productionsList.size(); i += 2) {
            newProdList.add(new BuildingProduction(request.productionsList.get(i), request.productionsList.get(i + 1)));
        }
        Map<Integer, Integer> woundedMap = hospital.getWoundMap();
        Map<Integer, Integer> cureMap = new HashMap<Integer, Integer>();
        for (BuildingProduction bp : newProdList) {
            Integer totalWounded = woundedMap.get(bp.getProductionType());
            if (totalWounded == null || totalWounded < bp.getProductionCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            Assertion.isTrue(!cureMap.containsKey(bp.getProductionType()), "soldier duplicated!user=%d, soldiers=%s", user.getId(), JsonUtils.toString(request.productionsList));
            cureMap.put(bp.getProductionType(), bp.getProductionCount());
        }

        int useTime = WarriorConfManager.getInstance().calcFinishTime(newProdList);
        Building building = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());
        useTime = CityService.instance.getAllUpRecruit(user, building.getGid(), building.getLevel(), useTime);
        useTime = (int) (useTime * GlobalConf.instance.getSlaughterCarnivalCureTimePercent());

        hospital.setCureMap(cureMap);
        if (request.directComplete) {
            int mojo = RewardService.getInstance().getMojoByTime(user, useTime);
            LoggerService.debug("directComplete produce  time {} cost mojo={}", useTime, mojo);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
            hospital.setTreatTime(Time.nowLong());

            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, useTime / 60);
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), useTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, useTime / 60);
            //            UserLongTermGoalService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, useTime);
            //            UserOpenRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, useTime);
            //            BattlePassService.instance.recordAddCount(user.getId(), RealmTaskType.SpeedUp, useTime);
            //            RealmTaskRecordService.instance.record(user.getId(), RealmTaskType.SpeedUp, useTime);
            //            StarTreasureService.instance.record(AccountService.instance.getUserInfo(user.getId()), StarTreasureTaskType.Speed, 0, useTime);
            //黑五加速
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);

            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);

        } else {
            hospital.setTreatTime(Time.nowLong() + useTime * Time.Second);
        }
        SuperCarnivalHospitalService.instance.updateHospital(hospital);

        SuperCarnivalHospitalService.instance.harvestHospital(user, "super-carnival-heal");
        SuperCarnivalTreatEvent.submitEvent(user.getId());

        RPCSuperCarnivalWarHospitalHeal.Response resp = new RPCSuperCarnivalWarHospitalHeal.Response();
        resp.hospital = SuperCarnivalHospitalService.instance.getHospitalView(user.getId());
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSuperCarnivalWarHospitalSpeedup.Response speedupHospital(RequestContext context, RPCSuperCarnivalWarHospitalSpeedup.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        if (user.isLocalUser()) {
            Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d not allow do harvest op in local server when fly to other server", user.getId());
        } else {
            Assertion.isTrue(user.isJumpedToServer(ConstantConfig.server_id), RPCErrorType.ErrorDataError, "user %d not allowd do harvest op in other server when war end", user.getId());
        }
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war not exists", user.getId());
        Assertion.isTrue(war.isFight(), RPCErrorType.ErrorDataError, "user %d not alowed do this op while war not in fight", war.getId());

        SuperCarnivalWarHospital hospital = SuperCarnivalHospitalService.instance.findHospital(war.getId(), user.getId());
        Assertion.isFalse(hospital.getWoundMap().isEmpty(), RPCErrorType.ErrorDataError, "user %d hospital has troop, need harvest", user.getId());
        Assertion.isTrue(hospital.getTreatTime() >= Time.nowLong(), RPCErrorType.ErrorDataError, "user %d treat time error", user.getId());

        int needTime = Math.max(0, (int) ((hospital.getTreatTime() - Time.nowLong()) / 1000));
        int speedTimeInt = needTime;
        if (request.useMojo) {
            int mojo = RewardService.getInstance().getMojoByTime(user, needTime);
            LoggerService.debug("directComplete produce  time {} cost mojo={}", needTime, mojo);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
            hospital.setTreatTime(Time.nowLong());
        } else {        
            if (request.speedUpItems != null && request.speedUpItems.size() > 0) {
                List<Integer> speedUpItems = request.speedUpItems;
                int speedTime = 0;
                for (int i = 0; i < speedUpItems.size(); i += 3) {
                     int gid = speedUpItems.get(i);
                     int level = speedUpItems.get(i+1);
                     int count = speedUpItems.get(i+2);
                     int realCount = 0;
                     int time = 0;
                     int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
                     for (int j = 1; j <= count; j++) {
                         realCount = j;
                         time =  realCount * itemTime;
                         if(time >= needTime) {
                             break;
                         }
                     }
                     speedTime += time;
                     RewardService.getInstance().pay(user, gid, realCount, level);
                     hospital.setTreatTime(hospital.getTreatTime() - time * Time.Second);
                     if(speedTime >= needTime) {
                         break;
                     }
                }
                speedTimeInt = speedTime;
            } else {
                int realCount = 0;   
                int itemTime = ItemConfManager.getInstance().getItemLevelConf(request.gid, request.level).getEffectValue1();
                for (int i = 1; i <= request.count; i++) {
                    realCount = i;
                    if (realCount * itemTime >= needTime) {
                        break;
                    }
                }
                RewardService.getInstance().pay(user, request.gid, realCount, request.level);
                hospital.setTreatTime(hospital.getTreatTime() - realCount * itemTime * Time.Second);
                speedTimeInt = realCount * itemTime;
            }
        }
        SuperCarnivalHospitalService.instance.updateHospital(hospital);

        UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, speedTimeInt / 60);
        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), speedTimeInt / 60);
        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, speedTimeInt / 60);
        //黑五加速
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), speedTimeInt / 60);
        BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), speedTimeInt / 60);

        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), speedTimeInt / 60);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, speedTimeInt / 60);
        UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, speedTimeInt / 60);
        ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.SPEED_UP, speedTimeInt / 60);
        SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP, speedTimeInt / 60);
        ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.SPEED_UP, speedTimeInt / 60);

        //        UserLongTermGoalService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, speedTimeInt);
        //        UserOpenRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, speedTimeInt);
        //        BattlePassService.instance.recordAddCount(user.getId(), RealmTaskType.SpeedUp, speedTimeInt);
        //        RealmTaskRecordService.instance.record(user.getId(), RealmTaskType.SpeedUp, speedTimeInt);
        //        StarTreasureService.instance.record(AccountService.instance.getUserInfo(user.getId()), StarTreasureTaskType.Speed, 0, speedTimeInt);
//        SuperCarnivalHospitalService.instance.harvestHospital(user, "super-carnival-speedup");
        SuperCarnivalTreatEvent.submitEvent(user.getId());

        RPCSuperCarnivalWarHospitalSpeedup.Response resp = new RPCSuperCarnivalWarHospitalSpeedup.Response();
        resp.hospital = SuperCarnivalHospitalService.instance.getHospitalView(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperCarnivalWarRank.Response superCarnivalWarRank(RequestContext context, RPCSuperCarnivalWarRank.Request request) {
        RPCSuperCarnivalWarRank.Response resp = new RPCSuperCarnivalWarRank.Response();
        UserInfo userInfo = context.getUser();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null) {
            resp.userList = getTopUserList(war.getId());
            resp.myRank = getMyRank(userInfo.getId(),war.getId());
        }
        return resp;
    }

    private Integer getMyRank(long userId,long warId) {
    	 List<Map> orderRows = SuperCarnivalDbToolManager.instance.getReadDbTool().getList("select user_id as u, server_id as s, score as p from " + SuperCarnivalWarUser.EntryTableName
                 + " where war_id=" + warId + " and score >0 order by score desc, user_id asc ", new Object[] {});
    	 int rankIdx = 1;
    	 for (Map row : orderRows) {
             long uid = ((Number) row.get("u")).longValue();
             if(uid == userId) {
            	 return rankIdx;
             }
             rankIdx += 1;
         }
    	 return null;
    }
    
    private List<ViewUserSimple> getTopUserList(long warId) {
        List<Map> orderRows = SuperCarnivalDbToolManager.instance.getReadDbTool().getList("select user_id as u, server_id as s, score as p from " + SuperCarnivalWarUser.EntryTableName
                + " where war_id=" + warId + " and score >0 order by score desc, user_id asc limit 100", new Object[] {});

        Set<Integer> serverIds = Sets.newHashSet();
        Set<Long> userIds = Sets.newHashSet();
        for (Map row : orderRows) {
            serverIds.add(((Number) row.get("s")).intValue());
            userIds.add(((Number) row.get("u")).longValue());
        }

        Map<Long, UserInfo> userInfoMap = Maps.newHashMap();
        Map<Long, UserIcon> userIconMap = Maps.newHashMap();
        Map<Long, AllianceInfo> alliInfoMap = Maps.newHashMap();
        for (int serverId : serverIds) {
            loadFromGS(serverId, userIds, userInfoMap, userIconMap, alliInfoMap);
        }
        List<ViewUserSimple> ret = Lists.newArrayList();
        int rankIdx = 1;
        for (Map row : orderRows) {
            long userId = ((Number) row.get("u")).longValue();
            UserInfo user = userInfoMap.get(userId);
            if (user == null) {
                continue;
            }
            ViewUserSimple view = new ViewUserSimple();
            view.id = user.getId();
            view.name = user.getName();
            view.language = user.getLanguage().id();
            view.power = 0;
            UserIcon icon = userIconMap.get(userId);
            view.icon = icon == null ? UserIcon.SYS_ICON : icon.getSystemIcon();
            view.customIcon = icon == null ? UserIcon.NO_ICON : icon.getCustomIcon();
            view.iconBox = icon == null ? UserIcon.DEFAULT_ICON_BOX : icon.getIconBox();

            view.allianceId = user.getAllianceId();
            AllianceInfo alliInfo = alliInfoMap.get(user.getAllianceId());
            if (alliInfo != null) {
                view.allianceFullName = alliInfo.getName();
                view.allianceShortName = alliInfo.getShortName();
                view.allianceFlag = AllianceService.instance.getFlag(alliInfo.getFlag(), alliInfo.getCustomFlag(), alliInfo.getCustomFlagEffect());
            }
            view.serverId = ((Number) row.get("s")).intValue();
            view.commnRankScore = ((Number) row.get("p")).longValue();
            view.commonRankIndex = rankIdx;
            ret.add(view);
            rankIdx += 1;
        }
        return ret;
    }

    private void loadFromGS(int serverId, Set<Long> userIds, Map<Long, UserInfo> userInfoMap, Map<Long, UserIcon> userIconMap, Map<Long, AllianceInfo> alliInfoMap) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        Set<Long> alliIds = Sets.newHashSet();
        if (!userIds.isEmpty()) {
            List<UserInfo> userInfoList = dbTool.queryList("select * from " + UserInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(userIds) + ")", UserInfo.class,
                    new Object[] {});
            for (UserInfo user : userInfoList) {
                userInfoMap.put(user.getId(), user);
                alliIds.add(user.getAllianceId());
            }
            List<UserIcon> userIconList = dbTool.queryList("select * from " + UserIcon.EntryTableName + " where user_id in (" + GameUtility.convertListToString(userIds) + ")", UserIcon.class,
                    new Object[] {});
            for (UserIcon l : userIconList) {
                userIconMap.put(l.getUserId(), l);
            }
        }
        loadFromGS(serverId, alliIds, alliInfoMap);
    }

    private void loadFromGS(int serverId, Set<Long> alliIds, Map<Long, AllianceInfo> alliInfoMap) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        if (!alliIds.isEmpty()) {
            List<AllianceInfo> alliInfoList = dbTool.queryList("select * from " + AllianceInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(alliIds) + ")", AllianceInfo.class,
                    new Object[] {});
            for (AllianceInfo l : alliInfoList) {
                alliInfoMap.put(l.getId(), l);
            }
        }
    }

    @RPCMethodAnnotation
    public RPCQuerySpecialWarSoliderCount.Response querySpecialWarSoliderCount(RequestContext context, RPCQuerySpecialWarSoliderCount.Request request) {
        UserInfo user = context.getUser();

        RPCQuerySpecialWarSoliderCount.Response resp = new RPCQuerySpecialWarSoliderCount.Response();
        List<Integer> soldiers = ArmyService.instance.getSpecialWarSolider(user, false);
        for (int i = 0; i < soldiers.size(); i += 2) {
            resp.soldiersCount += soldiers.get(i + 1);
        }
        resp.totalCount += resp.soldiersCount;
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troop : troops) {
            Map<Integer, Integer> map = troop.getSoldiers();
            for (int gid : map.keySet()) {
                resp.totalCount += map.get(gid);
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSuperCarnivalSeizeHallSetAttack.Response superCarnivalSeizeHallSetAttack(RequestContext context, RPCSuperCarnivalSeizeHallSetAttack.Request request) {
        UserInfo user = context.getUser();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "no superCarnival activity!");
        Assertion.isTrue(war.isSeizeHall() && !war.isFight(), RPCErrorType.ErrorDataError, "war can not set attack time!");
        long realAttackTime = war.getStartTime() + request.attackTime * Time.Hour;
        Assertion.isTrue(Time.isHour(realAttackTime) && realAttackTime >= war.getStartTime() && realAttackTime < war.getFinishTime(), RPCErrorType.ErrorDataError,
                "time is not allowed to set! warStartTime: %d, warFinishTime: %d, realAttackTime: %d", war.getStartTime(), war.getFinishTime(), realAttackTime);
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member != null && member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "not alliance leader!user=%d, memberrank=%d",
                user.getId(), member.getRank());
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        allianceInfo.setSuperCarnivalSeizeHallAttackClock(request.attackTime);
        AllianceService.instance.update(allianceInfo);
        RPCSuperCarnivalSeizeHallSetAttack.Response response = new RPCSuperCarnivalSeizeHallSetAttack.Response();
        response.attackTime = request.attackTime;
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCSuperCarnivalWarRobInfo.Response superCarnivalWarRobInfo(RequestContext context, RPCSuperCarnivalWarRobInfo.Request request) {
        UserInfo user = context.getUser();
//        SuperCarnivalActivityConf conf = SuperCarnivalActivityManager.instance.getCurAct();
//        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d super carnival war act not exists", user.getId());
        RPCSuperCarnivalWarRobInfo.Response resp = new RPCSuperCarnivalWarRobInfo.Response();
        List<ViewSuperCarnivalRobAlliance> robAlliancesView = SuperCarnivalRobService.instance.getSuperCarnivalRobAllianceViewList();
        resp.robAlliances = robAlliancesView;
        resp.canRob = robAlliancesView.stream().map(c -> c.id).collect(Collectors.toList()).contains(user.getAllianceId());
        return resp;
    }

}
