package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.AllianceHospitalManager;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarBuyLog;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarInspireConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarPayStageRewardConf;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCChatInSurvivalWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCChatInSurvivalWarCommand;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWAirdropBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWChooseTime;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetAllianceRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetAllianceRecordRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetDefenceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWHospitalHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWItemBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWPayScoreReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryAlliRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryBattleFieldInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryPayScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWReplay;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWReplayShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWRewardStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSmallMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSpy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncBattleField;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncCommand;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUnsyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplayTroop;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ForceTranslateAllianceChat;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.ForbidWarChatService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarRankManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarRouter;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAirdrop;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAllianceRecord;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarInspire;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarReplay;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
import com.camelgames.doomsdayserver.bean.SurvivalWarItem;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalWarItemBuy;
import com.camelgames.doomsdayserver.bean.SurvivalWarUserScore;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalReplayEvent;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayBattleNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitAlli;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitUser;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayOccupyNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayScore;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayTroop;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.camelgames.tools.tuple.Tuple3;
import com.camelgames.tools.tuple.Tuples;
import com.google.common.base.Strings;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RPCAnnotation
public class SurvivalWarHandler {

    public static SurvivalWarHandler instance;

    public SurvivalWarHandler() {
        instance = this;
    }

    @RPCMethodAnnotation
    public RPCSWQueryInfo.Response queryInfo(RequestContext context, RPCSWQueryInfo.Request request) {
        UserInfo user = context.getUser();
        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        if (act == null) {
            return buildSingleServerSwQueryInfo(user);
        }
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d SurvivalWarActivityConf is null", user.getId());
        SurvivalWarConstantConf constConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        Assertion.notNull(constConf, RPCErrorType.ErrorActivityEnded, "user %d SurvivalWarConstantConf is null", user.getId());
        RPCSWQueryInfo.Response response = new RPCSWQueryInfo.Response();
        activityConf.to(response);
        SurvivalWarAlliLadder alliLadder = SurvivalWarService.instance.findSurvivalWarAlliLadder(user.getAllianceId(), activityConf.getId());
        response.alliLadderXp = alliLadder == null ? 1 : alliLadder.getLadderXp();
        response.viewRoundInfos = act.toRoundInfoView(user.getId());
        response.viewSchedule = act.toScheduleView(activityConf);
        response.swAlliRewardConfs = ConfigManager.getInstance().getSurvivalWarAlliRewardConfs();
        response.allianceTotalRank = SurvivalWarRankManager.instance.allianceTotalRank(act.getActId(), user.getAllianceId());
        SurvivalWarService.instance.updateItem(user.getId());
        SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
        response.chooseTime = alliInfo != null && alliInfo.isSelectedTime();
        SurvivalActServer actServer = SurvivalWarDbToolManager.instance.findSurvivalActServer(act.getActId(), ConstantConfig.server_id);
        if(alliInfo != null) {
        	response.swUserRewardConfs = SurvivalWarConfManager.getUserRewardConfsByOpenTime(alliInfo.getServerOpenTime());
        }else {
        	response.swUserRewardConfs = new ArrayList<>();
        	if(actServer != null) {
        		List<Long> topAlliances = actServer.getTopAlliances();
        		if(topAlliances.size() > 0) {
        			SurvivalAlliInfo oneTopAlliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(topAlliances.get(0));
        			response.swUserRewardConfs = SurvivalWarConfManager.getUserRewardConfsByOpenTime(oneTopAlliInfo.getServerOpenTime());
        		}
        	}
		}
        response.userStageReward = SurvivalWarService.instance.toQueryViewSurvivalWarGoals(act.getActId(), user.getId());
        // 活动阶段可能发生变化
        SurvivalWarService.instance.syncAct(user.getId());
        if (!user.hasAlliance()) {
            return response;
        }
        
        response.join = actServer != null && actServer.isSeedAlliance(user.getAllianceId());
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        // if (war == null) {
        //     // 玩家所在联盟没有参赛
        //     return response;
        // }
        
        SurvivalWarUserLadder userLadder = SurvivalWarService.instance.findSurvivalWarUserLadder(user.getId(), activityConf.getId());
        response.ladderXp = userLadder == null ? 0 : userLadder.getTotalScore();
        response.killScore = userLadder == null ? 0 : userLadder.getGoal();
        response.inspireScore = userLadder == null ? 0 : userLadder.getInspireScore();
        response.itemScore = userLadder == null ? 0 : userLadder.getItemScore();
        response.airdropScore = userLadder == null ? 0 : userLadder.getAirdropScore();
        
        SurvivalWarFlagUser flagUser = null;
        if (war != null) {
            response.broadcastUserRank = SurvivalWarRankManager.instance.broadcastUserRank(war.getId());
            flagUser = SurvivalWarDbToolManager.instance.findSurvivalWarFlagUser(user.getId(), war.getId());
            if(war.inFight() && flagUser != null) {
            	response.ladderXp += flagUser.getTotalScore();
            	response.killScore += flagUser.getGoal();
            	response.inspireScore += flagUser.getInspireScore();
            	response.itemScore += flagUser.getItemScore();
            	response.airdropScore += flagUser.getAirdropScore();
            }
        }
        response.joinWarToday = flagUser != null;
        if (act.inChooseTime()) {
            response.viewFightTime = SurvivalWarService.instance.chooseTime(user, null, act);
            long lastWarId = SurvivalWarService.instance.getLastWar(act, user.getId());
            if (lastWarId > 0l) {
                response.lastWarUserRank = SurvivalWarRankManager.instance.broadcastUserRank(lastWarId);
                response.lastWarId = lastWarId;
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWQueryBattleFieldInfo.Response queryBattleFieldInfo(RequestContext context, RPCSWQueryBattleFieldInfo.Request request) {
        UserInfo user = context.getUser();
        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        if (act == null) {
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarInfo(user, 0L);
            RPCSWQueryBattleFieldInfo.Response resp = new RPCSWQueryBattleFieldInfo.Response();
            resp.userPayRewardTip = false;
            resp.userPayRewardProgress = Lists.newArrayList(r.state != null ? r.state.payScore : 0, 0);
            return resp;
        }
        SurvivalWarUserScore swUserScore = SurvivalWarService.instance.getSurvivalWarUserScore(user.getId(), act.getActId(), act.getRound());
        List<Integer> progress = Lists.newArrayList(0);
        progress.add(0);
        RPCSWQueryBattleFieldInfo.Response response = new RPCSWQueryBattleFieldInfo.Response();
        response.userPayRewardTip = false;
        response.userPayRewardProgress = progress;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWQueryAlliRank.Response queryAlliRank(RequestContext context, RPCSWQueryAlliRank.Request request) {
        UserInfo user = context.getUser();
        if (SurvivalWarDataManager.instance.getCurAct() == null) {
            return buildSingleServerSwAlliRank(user);
        }
        long warId = request.warId;
        SurvivalWar war;
        if (warId <= 0) {
            war = SurvivalWarService.instance.getCurrentWar(user.getId());
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d SurvivalWar is null.", user.getId());
        } else {
            war = SurvivalWarDataManager.instance.findWar(warId);
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d SurvivalWar is null, error war id %d.", user.getId(), warId);
        }
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(war.getActivityId());
        Assertion.notNull(survivalAct, RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct end, activity id %d war id %d", user.getId(), war.getActivityId(), war.getId());
        RPCSWQueryAlliRank.Response response = new RPCSWQueryAlliRank.Response();
        if (survivalAct.getMatchTime() < survivalAct.getPrepareTime()) {
            response.viewRankInfo = new ViewRankAlliInfo();
            return response;
        }
        request.warId = war.getId();
        request.allianceId = user.getAllianceId();
        SurvivalWarRouter.routeMsg(context, request);
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWQueryUserRank.Response queryUserRank(RequestContext context, RPCSWQueryUserRank.Request request) {
        UserInfo user = context.getUser();
        if (SurvivalWarDataManager.instance.getCurAct() == null) {
            return buildSingleServerSwUserRank(user);
        }
        long warId = request.warId;
        SurvivalWar war;
        if (warId <= 0) {
            war = SurvivalWarService.instance.getCurrentWar(user.getId());
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d SurvivalWar is null.", user.getId());
        } else {
            war = SurvivalWarDataManager.instance.findWar(warId);
            Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war id %d error.", user.getId(), warId);
        }
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(war.getActivityId());
        Assertion.notNull(survivalAct, RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct end, activity id %d war id %d", user.getId(), war.getActivityId(), war.getId());
        RPCSWQueryUserRank.Response response = new RPCSWQueryUserRank.Response();
        if (Time.nowLong() < survivalAct.getFightTime()) {
            response.viewRankInfo = new ViewRankUserInfo();
            return response;
        }
        request.warId = war.getId();
        SurvivalWarRouter.routeMsg(context, request);
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWChooseTime.Response survivalWarChooseTime(RequestContext context, RPCSWChooseTime.Request request) {
        UserInfo user = context.getUser();
        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        if (act == null) {
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.chooseOccupiedWarTime(
                            user, 0L, request != null ? request.timeIdx : null);
            RPCSWChooseTime.Response resp = new RPCSWChooseTime.Response();
            resp.viewFightTime = buildSingleServerFightTimes(r.state);
            resp.chooseTime = r.state != null && r.state.chooseTimeSet;
            return resp;
        }
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user has no alliance!user=%d", user.getId());
        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "only rank4 or rank5 can chooseTime %d", user.getId());
        SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
        Assertion.notNull(alliInfo, RPCErrorType.ErrorDataError, "SurvivalAlliInfo is null %d", user.getAllianceId());
        Assertion.isTrue(act.inChooseTime(), RPCErrorType.ErrorDataError, "act not in chooseTime status %d", act.getActId());
        SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        List<Integer> timeIdx = request.timeIdx;
        List<Integer> chooseTimes = new ArrayList<>();
        chooseTimes.add(constantConf.getFightTime().get(timeIdx.get(0)));
//        chooseTimes.add(constantConf.getFightTime().get(timeIdx.get(1)));
        alliInfo.setChooseTime(chooseTimes);
        alliInfo.setSelectedTime(true);
        SurvivalWarDbToolManager.instance.updateSurvivalAlliInfo(alliInfo);
        RPCSWChooseTime.Response response = new RPCSWChooseTime.Response();
        response.viewFightTime = SurvivalWarService.instance.chooseTime(user, alliInfo, act);
        response.chooseTime = alliInfo.isSelectedTime();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWSyncMapData.Response syncMapData(RequestContext context, RPCSWSyncMapData.Request request) {
        request.additive = true;
        SurvivalWarRouter.routeMsg(context, request);
        RPCSWSyncMapData.Response resp = new RPCSWSyncMapData.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWSmallMap.Response smallMap(RequestContext context, RPCSWSmallMap.Request request) {
        SurvivalWarRouter.routeMsg(context, request);
        RPCSWSmallMap.Response resp = new RPCSWSmallMap.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public void unSyncMapData(RequestContext context, RPCSWUnsyncMapData.Request request) {
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war error", user.getId());
        request.warId = war.getId();
        SurvivalWarRouter.routeMsg(context, request);
    }

    @RPCMethodAnnotation
    public RPCSWJoin.Response survivalWarJoin(RequestContext context, RPCSWJoin.Request request) {
        UserInfo user = context.getUser();
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        int joinCityLv = ConfigManager.getInstance().getSurvivalWarConstantConf().getJoinCityLv();
        Assertion.isTrue(worldUser.getCityLevel() + 1 >= joinCityLv, RPCErrorType.ErrorCityLevelLimit, "user %d join survival war city level %d", user.getId(), worldUser.getCityLevel());
        MapNodeManager.getInstance().lockUser(user.getId());
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war error", user.getId());
        Assertion.isFalse(WorldUserManager.getInstance().hasTroops(user.getId()), RPCErrorType.ErrorHasTroopInLocalServer, "user %d has troop in battle, not allowed to recall", user.getId());
        int soldierCount = GameUtility.convertIntListToMap(request.soldiers).values().stream().mapToInt(l -> l).sum();
        int soldierMax = ConfigManager.getInstance().getSurvivalWarConstantConf().getSoldierMax();
        Assertion.isTrue(soldierCount <= soldierMax, RPCErrorType.ErrorDataError, "user %d join soldier count=%d max solider=%d", user.getId(), soldierCount, soldierMax);
        request.enterData = SurvivalWarService.instance.createEnterData(user);
        request.enterData.soldiers = request.soldiers;
        SurvivalWarRouter.routeToWarSvr(user, request, war);
        RPCSWJoin.Response resp = new RPCSWJoin.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCChatInSurvivalWar.Response chatInSurvivalBattle(RequestContext context, RPCChatInSurvivalWar.Request request) {
        RPCChatInSurvivalWar.Response resp = new RPCChatInSurvivalWar.Response();
        if (Strings.isNullOrEmpty(request.message)) {
            return resp;
        }
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.BATTLE_CHAT);
        // AlliBattleSyncType syncType = context.getBattleFieldSyncType();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        ForbidWarChatService.instance.checkForbid(user, context.getBattleFieldWarId(), context.getBattleFieldSyncType().id());

        String newStr = request.message;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "alliance chat content length bigger than %d char", 10000);
        AllianceChat chatMsg = ChatService.instance.addSurvivalWarMessage(user, newStr, request.atUserId, request.gif);
        if (SystemConfigService.instance.isForceTranslateCN() && user.getLanguage() != GameLanguage.zh_CN) {
            RequestContext.addOutLinkEvent(new ForceTranslateAllianceChat(chatMsg));
        } else {
            ChatService.instance.pushAllianceChatToAlliance(chatMsg, true);
        }
        ChatService.instance.addGifLog(user.getId(), request.gif);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCChatInSurvivalWarCommand.Response chatInSurvivalBattleCommand(RequestContext context, RPCChatInSurvivalWarCommand.Request request) {
        RPCChatInSurvivalWarCommand.Response resp = new RPCChatInSurvivalWarCommand.Response();
        if (Strings.isNullOrEmpty(request.message)) {
            return resp;
        }
        UserInfo user = context.getUser();
        Assertion.isFalse(BanService.instance.isSystemBanChat(user, BanChatType.AllianceChat), RPCErrorType.ErrorBanUserChat, "user %d is a ban user", user.getId());

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        ForbidWarChatService.instance.checkForbid(user, context.getBattleFieldWarId(), context.getBattleFieldSyncType().id());

        String newStr = request.message;
        Assertion.isTrue(newStr.length() <= 10000, RPCErrorType.ErrorDataError, "alliance chat content length bigger than %d char", 10000);
        AllianceChat chatMsg = ChatService.instance.addSurvivalWarCommandMessage(user, newStr, request.commandType);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        
        RPCSWSyncCommand.Response syncCommandResponse = new RPCSWSyncCommand.Response();
        syncCommandResponse.commandType = request.commandType;
        syncCommandResponse.message = request.message;
        syncCommandResponse.success = true;
        
        Set<Long> members = SurvivalWarService.instance.getJoinWarMembersWithOutSender(user.getAllianceId(),user.getId());
        resp.success = true;
        resp.sid = 0;
        WorldMessageManager.instance.send(members, syncCommandResponse);
        
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWStartMarch.Response swStartMarch(RequestContext context, RPCSWStartMarch.Request request) {
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.warId = war.getId();
        if (request.itemGids != null && !request.itemGids.isEmpty()) {
            for (int itemGid : request.itemGids) {
                SurvivalWarItem item = SurvivalWarService.instance.findItem(user.getId(), itemGid);
                Assertion.isTrue(item != null && item.getCount() >= 1, RPCErrorType.ErrorValleyWarItemNotEnough,
                        "survival war item %d not enough need %d has %d", itemGid, 1, item != null ? item.getCount() : 0);

                SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(itemGid);
                Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "item gid error");
                SurvivalWarItemBuy itemBuy = SurvivalWarService.instance.getOrCreateItemBuy(war.getActivityId(), war.getRound(), user.getId());
                Assertion.isTrue(itemBuy == null || itemBuy.getItemCountUsed(itemGid) < itemConf.getUseLimit(), RPCErrorType.ErrorDataError, "item %d useLimit", itemGid);
            }
        }
        int addTroopLimit = 0;
        if (request.itemGids != null && request.itemGids.contains(GlobalType.itemSurvivalTroopExpend.id())) {
            SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(GlobalType.itemSurvivalTroopExpend.id());
            addTroopLimit += itemConf.getEffect().get(0);
        }

        if (request.itemGids != null && request.itemGids.contains(GlobalType.itemSurvivalTroopExpend1.id())) {
            SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(GlobalType.itemSurvivalTroopExpend1.id());
            addTroopLimit += itemConf.getEffect().get(0);
        }

        request.marchSpeed = TroopService.instance.getMarchSpeed(user.getId(), null, null, GameUtility.convertIntListToMap(request.soldiers), IdEnum.get(MarchType.class, request.cate));
        request.marchPveRate = CityService.instance.getUserEffectValue(user, TechEffectType.pveMarchSpeed) / ConstantConfig.base_percent_value + GlobalConf.instance.getPveSpeedRate1();
        request.power = WarriorConfManager.getInstance().getWarriorPower(GameUtility.convertIntListToMap(request.soldiers), context.getUser().getId(), request.fighterId);
        request.maxSoliderNum = TroopService.instance.getTroopSoliderCountLimit(context.getUser(), true) + addTroopLimit;
        SurvivalWarInspire inspire = SurvivalWarDbToolManager.instance.findSurvivalWarInspire(war.getId(), user.getAllianceId());
        if (inspire != null) {
            request.maxSoliderNum += SurvivalWarConfManager.getInstance().getInspireValue(inspire.getInspireCount(), TechEffectType.troopSoldierExtraLimit.id());
        }

        fillCommonReq(context, request);
        SurvivalWarRouter.routeMsg(context, request);

        RPCSWStartMarch.Response resp = new RPCSWStartMarch.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWSpy.Response survivalWarSpy(RequestContext context, RPCSWSpy.Request request) {
        UserInfo user = context.getUser();

        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct is null", user.getId());

        SurvivalWarConstantConf constConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        Assertion.isTrue(user.getMojoAndFreeMojo() >= constConf.getInvestigatePrice(), RPCErrorType.ErrorNoMoreSource, "user %d spy item not enough", user.getId());
        request.alliId = user.getAllianceId();
        Assertion.isTrue(request.alliId > 0, RPCErrorType.ErrorDataError, "user %d has no alliance", user.getId());

        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.warId = war.getId();

        RPCSWSpy.Response resp = new RPCSWSpy.Response();

        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        long chiefId = worldAlliance.getChiefId();

        MapNodeManager.getInstance().lockUser(chiefId);
        SurvivalWarRouter.routeToWarSvr(user, request);
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWAirdropBuy.Response swAirdropBuy(RequestContext context, RPCSWAirdropBuy.Request request) {
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.warId = war.getId();

        SurvivalWarAirdrop airdrop = SurvivalWarDbToolManager.instance.findSurvivalWarAirdrop(user.getId(), request.warId, request.stage, request.gid, request.level, request.idx);
        Assertion.notNull(airdrop, RPCErrorType.ErrorDataError, "swAirdropBuy airdrop is null user: %d,warId: %d,stage: %d,gid:%d,level:%d,idx:%d", user.getId(), request.warId, request.stage, request.gid, request.level, request.idx);
        int swCoin = ItemService.instance.getItemCount(user.getId(), GlobalType.survivalCoupons.id(), 0);
        Assertion.isTrue(swCoin >= airdrop.getPrice(), RPCErrorType.ErrorDataError, "swAirdropBuy airdrop is null user: %d coin not enough has %d ,need %d", user.getId(), swCoin, airdrop.getPrice());

        fillCommonReq(context, request);
        SurvivalWarRouter.routeMsg(context, request);

        RPCSWAirdropBuy.Response resp = new RPCSWAirdropBuy.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWQueryInspire.Response queryInspire(RequestContext context, RPCSWQueryInspire.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");

        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());

        SurvivalWarInspire inspire = SurvivalWarDbToolManager.instance.findSurvivalWarInspire(war.getId(), user.getAllianceId());
        RPCSWQueryInspire.Response resp = new RPCSWQueryInspire.Response();
        List<ViewInspireEffect> effect = Lists.newArrayList();
        if (inspire == null) {
            resp.effect = effect;
            resp.count = 0;
            resp.canInspire = false;
            return resp;
        }
        Map<Integer, SurvivalWarInspireConf> inspireConfMap = ConfigManager.getInstance().getSurvivalWarInspireConfMap();
        int inspireCount = inspire.getInspireCount();
        if (inspireCount > 0) {
            for (SurvivalWarInspireConf inspireConf : inspireConfMap.values()) {
                ViewInspireEffect view = new ViewInspireEffect();
                view.value = inspireConf.getLvValue() * inspireCount;
                view.level = inspireCount;
                view.msg = inspireConf.getText();
                effect.add(view);
            }
        }

        resp.effect = effect;
        resp.count = inspire.getInspireCount();
        resp.canInspire = SurvivalWarConfManager.getInstance().canInspire(inspire.getInspireCount());
        if (resp.canInspire) {
            resp.cost = SurvivalWarConfManager.getInstance().getInspireCost(inspire.getInspireCount());
        }
        resp.userInspireLog = inspire.getUserInspireLog();
        return resp;
    }

    @RPCMethodAnnotation
    public void inspire(RequestContext context, RPCSWInspire.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user.getAllianceId()==AllianceInfo.NO_ALLIANCE");
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "act is null");
        SurvivalWarActivityConf conf = SurvivalWarActivityManager.instance.getActById(act.getActId());
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.allianceId = user.getAllianceId();
        request.actId = act.getActId();
        request.warId = war.getId();
        request.coin = ItemService.instance.getItemCount(user.getId(), GlobalType.survivalCoupons.id(), 0);
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        SurvivalWarRouter.routeToMinSvr(user, request);
    }

    @RPCMethodAnnotation
    public RPCSWUseItem.Response swUseItem(RequestContext context, RPCSWUseItem.Request request) {
        int gid = request.gid;
        if (GlobalType.isSurvivalCanUseItem(gid)) {
            SurvivalWarRouter.routeUseItem(context, request.commonRequest.sid, gid, request.level, request.count, request.extData, null, request.targetNodeId, request.troopId);
        }
        RPCSWUseItem.Response resp = new RPCSWUseItem.Response();
        resp.dropResp = true;
        return resp;
    }

    private void fillCommonReq(RequestContext context, CrossRequestMessage request) {
        long userId = context.getUser().getId();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(userId);
        request.userId = userId;
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
    }

    @RPCMethodAnnotation
    public void buyItem(RequestContext context, RPCSWItemBuy.Request request) {
        UserInfo user = context.getUser();
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        Assertion.notNull(survivalAct, RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct is null", user.getId());
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(survivalAct.getActId());
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d SurvivalWar is null", user.getId());
        Assertion.notNull(survivalAct.isActualActEnd(Time.nowLong()), RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct is end", user.getId());
        int gid = request.gid;
        int count = request.count;
        SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d SurvivalWar item gid %d error.", user.getId(), gid);
        Assertion.isTrue(itemConf.isCanBuy(), RPCErrorType.ErrorDataError, "user %d SurvivalWar item %d can not buy", user.getId(), gid);
        SurvivalWarItemBuy itemBuy = SurvivalWarService.instance.getOrCreateItemBuy(survivalAct.getActId(), survivalAct.getRound(), user.getId());
        int buyCount = itemBuy.getItemCountPurchased(gid);
        if (itemConf.isCanGoldBuy() && buyCount < itemConf.getGold().size()) {
            Assertion.isTrue(count == 1, RPCErrorType.ErrorDataError, "user %d SurvivalWar item %d gold buy one by one", user.getId(), gid);
            int gold = itemConf.getGold().get(buyCount);
            SurvivalWarBuyLog buyLog = SurvivalWarBuyLog.forFree;
            if (gold > 0) {
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), gold);
                buyLog = SurvivalWarBuyLog.costMojo;
            }
            SurvivalWarService.instance.log(SurvivalWarLog.buyItem, user.getId(), gid, 0, count, buyLog, gold);
        } else {
            Assertion.isTrue(count <= 10, RPCErrorType.ErrorDataError, "user %d SurvivalWar item count %d > 10", user.getId(), gid);
            int price = itemConf.getPrice(buyCount, count);
            RewardService.getInstance().pay(user, GlobalType.survivalCoupons.id(), price);
            SurvivalWarService.instance.log(SurvivalWarLog.buyItem, user.getId(), gid, 0, count, SurvivalWarBuyLog.costCoin, price);
        }
        itemBuy.recordBuy(gid, count);
        SurvivalWarService.instance.update(itemBuy);
        RewardService.getInstance().giveReward(user, gid, count);
    }

    @RPCMethodAnnotation
    public RPCSWReplay.Response survivalWarReplay(RequestContext context, RPCSWReplay.Request request) {
        RequestContext.startMonitor();
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarDbToolManager.instance.findReplayWar(request.warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user {} survival war {} not exists", context.getUser().getId(), request.warId);

        List<SurvivalWarReplay> list = SurvivalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + SurvivalWarReplay.EntryTableName + " where war_id="
                + request.warId + " order by event_time asc, id asc", SurvivalWarReplay.class, new Object[] {});

        Map<Long, Map<Long, Long>> occupyOffset = Maps.newHashMap();
        list.stream().filter(l -> l.getEventType() == SurvivalReplayEvent.OccupyNode)
                .map(l -> (SurvivalWarReplayOccupyNode) l.getDetailInfo())
                .filter(l -> l.occupyTime <= war.getFinishTime()).forEach(t -> {
                    Map<Long, Long> m = occupyOffset.computeIfAbsent(t.nodeId, k -> Maps.newLinkedHashMap());
                    m.put((t.occupyTime - war.getStartTime()) / Time.Second, t.occupyAlli);
                });

        Map<Long, Map<Long, Tuple3<Long, Long, Long>>> battleOffset = Maps.newHashMap();
        list.stream().filter(l -> l.getEventType() == SurvivalReplayEvent.BattleNode)
                .map(l -> (SurvivalWarReplayBattleNode) l.getDetailInfo())
                .forEach(t -> {
                    Map<Long, Tuple3<Long, Long, Long>> m = battleOffset.computeIfAbsent(t.nodeId, k -> Maps.newLinkedHashMap());
                    m.put((t.battleStartTime - war.getStartTime()) / Time.Second, Tuples.of((t.battleEndTime - war.getStartTime()) / Time.Second, t.atkAlli, t.defAlli));
                });

        AtomicLong troopId = new AtomicLong(10000L);
        Multimap<String, SurvivalWarReplayTroop> troopMap = ArrayListMultimap.create();
        list.stream().filter(l -> l.getEventType() == SurvivalReplayEvent.Troop)
                .map(l -> (SurvivalWarReplayTroop) l.getDetailInfo())
                .forEach(t -> troopMap.put(t.replayUUID, t));

        Map<Long, SurvivalWarReplayInitUser> userMap = Maps.newHashMap();
        list.stream().filter(l -> l.getEventType() == SurvivalReplayEvent.InitUser) //
                .map(l -> (SurvivalWarReplayInitUser) l.getDetailInfo()) //
                .forEach(l -> userMap.put(l.id, l));

        RPCSWReplay.Response resp = new RPCSWReplay.Response();
        resp.user = userMap.values().stream().map(l -> l.toView()).collect(Collectors.toList());

        Map<Long, ViewAlliance> allis = new HashMap<>();
        List<Long> alliIds = SurvivalWarDbToolManager.instance.findReplayAlliIdOrderList(war.getId(), user);
        for (long aid : alliIds) {
            Optional<SurvivalWarReplayInitAlli> o = list.stream().filter(l -> l.getEventType() == SurvivalReplayEvent.InitAlli)
                    .map(l -> (SurvivalWarReplayInitAlli) l.getDetailInfo())
                    .filter(l -> l.id == aid).findAny();
            if (o.isPresent()) {
                ViewAlliance view = o.get().toView();
                resp.alli.add(view);
                allis.put(view.id, view);
            }
        }

        resp.nodes = list.stream().filter(l -> l.getEventType() == SurvivalReplayEvent.InitNode)
                .map(l -> (SurvivalWarReplayInitNode) l.getDetailInfo())
                .map(l -> l.toView(occupyOffset, battleOffset))
                .collect(Collectors.toList());
        resp.troops = troopMap.asMap().entrySet().stream()
                .map(l -> ViewSurvivalWarReplayTroop.of(troopId.incrementAndGet(), l.getValue(), war.getStartTime()))
                .collect(Collectors.toList());
        resp.scores = list.stream().filter(l -> l.getEventType() == SurvivalReplayEvent.Score)
                .map(l -> (SurvivalWarReplayScore) l.getDetailInfo())
                .map(l -> l.toView(war.getStartTime(), allis))
                .collect(Collectors.toList());
        resp.fightTime = (int) ((war.getEndTime() - war.getStartTime()) / Time.Second);

        return resp;
    }

    @RPCMethodAnnotation
    public void survivalWarReplayShare(RequestContext context, RPCSWReplayShare.Request request) {
        UserInfo user = context.getUser();
        long warId = request.warId;

        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not in alliance", user.getId());

        SurvivalWarAllianceRecord record = SurvivalWarDbToolManager.instance.queryAllianceRecord(user.getAllianceId(), warId);
        Assertion.notNull(record, RPCErrorType.ErrorDataError, "record is null alliance %d war %d", user.getAllianceId(), warId);

        String survivalAlli = "#" + user.getFromServerId();
        if (user.hasAlliance()) {
            WorldAlliance worldAlli = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (worldAlli != null) {
                survivalAlli = "#" + user.getFromServerId() + "(" + worldAlli.getShortName() + ")" + worldAlli.getName();
            }
        }

        long survivalSeason = record.getSeasonId();
        long survivalLoop = record.getRoundId();
        int survivalRank = record.getRank();

        if (request.world) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareEquipMojo());
            TopicInfo topic = ChatService.instance.addTopicSurvivalWar(user, warId, survivalAlli, survivalSeason, survivalLoop, survivalRank);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
        } else {
            AllianceChat chatMsg = ChatService.instance.addSurvivalWarReplay(user, warId, survivalAlli, survivalSeason, survivalLoop, survivalRank);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }

    }

    @RPCMethodAnnotation
    public RPCSWHealHospital.Response swHealHospital(RequestContext context, RPCSWHealHospital.Request request) {
        UserInfo user = context.getUser();
        request.currentMojo = user.getMojoAndFreeMojo();
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);
        List<BuildingProduction> prods = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : treatment.entrySet()) {
            prods.add(new BuildingProduction(ent.getKey(), ent.getValue()));
        }
        List<Reward> cost = Lists.newArrayList();
        float swCureTimePer = ((float) ConfigManager.getInstance().getSurvivalWarConstantConf().getRoyalCureTimePercent()) / ConstantConfig.base_percent_value;
        int useTime = AllianceHospitalManager.calcHealCost(user, prods, request.directComplete, cost, swCureTimePer);
        request.finishTime = Time.nowInt() + useTime;
        request.costs = RewardUtil.toList(cost);
        fillCommonReq(context, request);
        SurvivalWarRouter.routeMsg(context, request);

        RPCSWHealHospital.Response resp = new RPCSWHealHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWHospitalHarvest.Response swHospitalHarvest(RequestContext context, RPCSWHospitalHarvest.Request request) {
        fillCommonReq(context, request);
        SurvivalWarRouter.routeMsg(context, request);
        RPCSWHospitalHarvest.Response resp = new RPCSWHospitalHarvest.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWSpeedUpHospital.Response swSpeedUpHospital(RequestContext context, RPCSWSpeedUpHospital.Request request) {
        UserInfo user = context.getUser();
        request.currentMojo = user.getMojoAndFreeMojo();
        List<Integer> speedUpItems = request.speedUpItems;
        List<Integer> currentCounts = Lists.newArrayList();
        if (speedUpItems != null && speedUpItems.size() % 3 == 0) {
            for (int i = 0; i < speedUpItems.size(); i += 3) {
                ItemInfo item = ItemService.instance.getItem(user.getId(), speedUpItems.get(i), speedUpItems.get(i + 1));
                if (item == null) {
                    currentCounts.add(0);
                } else {
                    currentCounts.add(item.getCount());
                }
            }
        }
        request.currentCounts = currentCounts;
        fillCommonReq(context, request);
        SurvivalWarRouter.routeMsg(context, request);
        RPCSWSpeedUpHospital.Response resp = new RPCSWSpeedUpHospital.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWQueryStage.Response swQueryStage(RequestContext context, RPCSWQueryStage.Request request) {
        UserInfo user = context.getUser();
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarInfo(user, 0L);
            RPCSWQueryStage.Response resp = new RPCSWQueryStage.Response();
            resp.goals = buildSingleServerGoals(r.state);
            resp.userScore = r.state != null ? (r.state.killScore + r.state.inspireScore + r.state.itemScore + r.state.airdropScore) : 0;
            return resp;
        }
        Assertion.notNull(survivalAct.isActualActEnd(Time.nowLong()), RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct is end", user.getId());
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d SurvivalWar is null", user.getId());
        SurvivalWarFlagUser flagUser = SurvivalWarDbToolManager.instance.findSurvivalWarFlagUser(user.getId(), war.getId());
        Assertion.notNull(flagUser, RPCErrorType.ErrorDataError, "user %d war %d user not join war", user.getId(), war.getId());
        RPCSWQueryStage.Response resp = new RPCSWQueryStage.Response();
        resp.goals = SurvivalWarService.instance.toViewSurvivalWarGoals(user.getId(), war.getId());
        resp.userScore = flagUser.getTotalScore();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWRewardStage.Response swRewardStage(RequestContext context, RPCSWRewardStage.Request request) {
        UserInfo user = context.getUser();
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            int tier = (request != null && request.goal != null) ? request.goal.intValue() : 1;
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.claimOccupiedWarStageReward(user, 0L, tier);
            Assertion.isTrue(r.ok, RPCErrorType.ErrorDataError, r.message);
            RPCSWRewardStage.Response resp = new RPCSWRewardStage.Response();
            resp.rewards = r.grantedRewards;
            resp.survivalCoupons = r.state != null ? Long.valueOf(r.state.coupons) : Long.valueOf(0L);
            resp.goals = buildSingleServerGoals(r.state);
            return resp;
        }
        Assertion.notNull(survivalAct.isActualActEnd(Time.nowLong()), RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct is end", user.getId());
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war error", user.getId());
        request.warId = war.getId();
        SurvivalWarRouter.routeToWarSvr(user, request, war);
        RPCSWRewardStage.Response resp = new RPCSWRewardStage.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWQueryPayScore.Response queryPayScore(RequestContext context, RPCSWQueryPayScore.Request request) {
        UserInfo user = context.getUser();
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarInfo(user, 0L);
            RPCSWQueryPayScore.Response resp = new RPCSWQueryPayScore.Response();
            resp.score = r.state != null ? r.state.payScore : 0;
            resp.tasks = buildSingleServerPayRewards(r.state);
            resp.userPayRewardTip = false;
            for (ViewStageReward vsr : resp.tasks) {
                if (vsr.state != null && vsr.state.intValue() == GameEnums.RewardStatus.notReceived.id()) {
                    resp.userPayRewardTip = true;
                    break;
                }
            }
            return resp;
        }
        Assertion.notNull(survivalAct.isActualActEnd(Time.nowLong()), RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct is end", user.getId());
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(survivalAct.getActId());
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
        // SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        // Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d not join war.", user.getId());
        SurvivalWarUserScore swUserScore = SurvivalWarService.instance.getOrCreateSurvivalWarUserScore(user.getId(), survivalAct.getActId(), survivalAct.getRound());
        List<ViewStageReward> viewPayStageRewards = SurvivalWarService.instance.getViewPayStageRewards(swUserScore);
        RPCSWQueryPayScore.Response response = new RPCSWQueryPayScore.Response();
        response.score = swUserScore == null ? 0 : swUserScore.getCoin();
        response.tasks = viewPayStageRewards;
        response.userPayRewardTip = viewPayStageRewards.stream().filter(v -> v.state == GameEnums.RewardStatus.notReceived.id()).findFirst().isPresent();
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWPayScoreReward.Response payScoreReward(RequestContext context, RPCSWPayScoreReward.Request request) {
        UserInfo user = context.getUser();
        int stage = request.stage;
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.claimOccupiedWarPayReward(user, 0L, stage);
            Assertion.isTrue(r.ok, RPCErrorType.ErrorDataError, r.message);
            RPCSWPayScoreReward.Response resp = new RPCSWPayScoreReward.Response();
            resp.score = r.state != null ? r.state.payScore : 0;
            resp.tasks = buildSingleServerPayRewards(r.state);
            resp.rewards = r.grantedRewards;
            return resp;
        }
        Assertion.notNull(survivalAct.isActualActEnd(Time.nowLong()), RPCErrorType.ErrorActivityEnded, "user %d SurvivalAct is end", user.getId());
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(survivalAct.getActId());
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d SurvivalWarActivityConf is null", user.getId());
        // SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        // Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d not join war.", user.getId());
        SurvivalWarUserScore swUserScore = SurvivalWarService.instance.getOrCreateSurvivalWarUserScore(user.getId(), survivalAct.getActId(), survivalAct.getRound());
        Assertion.notNull(swUserScore, RPCErrorType.ErrorDataError, "error get SurvivalWarUser user %d actId %d", user.getId(), survivalAct.getActId());
        SurvivalWarPayStageRewardConf stageRewardConf = ConfigManager.getInstance().getSurvivalWarPayStageRewardConf(stage);
        Assertion.notNull(stageRewardConf, RPCErrorType.ErrorDataError, "user %d SurvivalWarPayStageRewardConf is null, stage %d", user.getId(), stage);
        Assertion.isTrue(ConfigManager.getInstance().checkSWPayStageRewardUnlock(stage, swUserScore.getCoin()), RPCErrorType.ErrorDataError, "user %d activity %d pay reward stage %d is lock",
                user.getId(), survivalAct.getActId(), stage);
        Assertion.isTrue(!swUserScore.getStage().contains(stage), RPCErrorType.ErrorDataError, "user %d activity %d pay reward stage %d already rewarded", user.getId(),
                survivalAct.getActId(), stage);
        RewardService.getInstance().giveRewards(user, stageRewardConf.getRewards());
        swUserScore.addStage(stage);
        List<SurvivalWarPayStageRewardConf> payStageRewardConfs = ConfigManager.getInstance().getSurvivalWarPayStageRewardConfs();
        swUserScore.setMail(swUserScore.getStage().size() == payStageRewardConfs.size() ? 1 : 0);
        SurvivalWarService.instance.update(swUserScore);
        RPCSWPayScoreReward.Response response = new RPCSWPayScoreReward.Response();
        response.score = swUserScore.getCoin();
        response.tasks = SurvivalWarService.instance.getViewPayStageRewards(swUserScore);
        response.rewards = stageRewardConf.getRewards();
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWEnterWildMap.Response survivalWarEnterWildMap(RequestContext context, RPCSWEnterWildMap.Request request) {
        UserInfo user = context.getUser();
        request.enterData = SurvivalWarService.instance.createEnterData(user);
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war error", user.getId());
        Assertion.isFalse(WorldUserManager.getInstance().hasTroops(user.getId()), RPCErrorType.ErrorHasTroopInLocalServer, "user %d has troop in battle, not allowed to recall", user.getId());

        SurvivalWarRouter.routeToWarSvr(user, request, war);

        RPCSWEnterWildMap.Response resp = new RPCSWEnterWildMap.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWLeave.Response swLeave(RequestContext context, RPCSWLeave.Request request) {
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war error", user.getId());
        request.warId = war.getId();
        SurvivalWarRouter.routeToWarSvr(user, request, war);
        RPCSWLeave.Response resp = new RPCSWLeave.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWGetDefenceInfo.Response swGetDefenceInfo(RequestContext context, RPCSWGetDefenceInfo.Request request) {
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war error", user.getId());
        request.warId = war.getId();
        SurvivalWarRouter.routeToWarSvr(user, request, war);
        RPCSWGetDefenceInfo.Response resp = new RPCSWGetDefenceInfo.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWSyncBattleField.Response rwSyncBattleField(RequestContext context, RPCSWSyncBattleField.Request request) {
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war error", user.getId());
        request.warId = war.getId();
        fillCommonReq(context, request);
        SurvivalWarRouter.routeMsg(context, request);
        RPCSWSyncBattleField.Response response = new RPCSWSyncBattleField.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWGetAllianceRecord.Response swGetAllianceRecord(RequestContext context, RPCSWGetAllianceRecord.Request request) {
        UserInfo user = context.getUser();
        int limit = request.limit != null ? request.limit : 10;
        RPCSWGetAllianceRecord.Response response = new RPCSWGetAllianceRecord.Response();
        if (user.hasAlliance()) {
            response.records = SurvivalWarDbToolManager.instance.queryAllianceRecord(user.getAllianceId(), user.getId(), limit);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCSWGetAllianceRecordRank.Response swGetAllianceRecordRank(RequestContext context, RPCSWGetAllianceRecordRank.Request request) {
        UserInfo user = context.getUser();
        RPCSWGetAllianceRecordRank.Response response = new RPCSWGetAllianceRecordRank.Response();
        if (user.hasAlliance()) {
            response.alliances = SurvivalWarDbToolManager.instance.queryAllianceRecordRank(user.getAllianceId(), request.warId);
        }
        response.users = SurvivalWarDbToolManager.instance.queryUserRecordRank(user.getId(), request.warId);
        return response;
    }

    // === Phase 5 Wave 5.1 Single-Server Fallback Builders (when cross-server SurvivalAct is absent) ===

    private RPCSWQueryInfo.Response buildSingleServerSwQueryInfo(UserInfo user) {
        com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarInfo(user, 0L);
        com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarState st = r.state;
        int nowSec = (int) (System.currentTimeMillis() / 1000L);
        RPCSWQueryInfo.Response resp = new RPCSWQueryInfo.Response();
        resp.confs = Lists.newArrayList(1, 10, 60, 120, 500, 1000);
        resp.ladderXp = st != null ? Integer.valueOf(st.userLadderXp) : Integer.valueOf(100);
        resp.alliLadderXp = st != null ? Integer.valueOf(st.alliLadderXp) : Integer.valueOf(100);
        resp.join = true;
        resp.joinWarToday = st != null ? Boolean.valueOf(st.joined) : Boolean.FALSE;
        resp.chooseTime = st != null ? Boolean.valueOf(st.chooseTimeSet) : Boolean.FALSE;
        resp.killScore = st != null ? Integer.valueOf(st.killScore) : Integer.valueOf(0);
        resp.inspireScore = st != null ? Integer.valueOf(st.inspireScore) : Integer.valueOf(0);
        resp.itemScore = st != null ? Integer.valueOf(st.itemScore) : Integer.valueOf(0);
        resp.airdropScore = st != null ? Integer.valueOf(st.airdropScore) : Integer.valueOf(0);
        resp.lastWarId = st != null ? st.warId : 305700101L;

        com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarRoundInfo round =
                new com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarRoundInfo();
        round.id = st != null ? st.roundId : 1;
        round.currentSeason = Integer.valueOf(st != null ? st.seasonId : 1);
        round.currentStage = Integer.valueOf(4);
        round.stageList = new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarStage>();
        for (int sid = 1; sid <= 5; sid++) {
            com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarStage vs =
                    new com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarStage();
            vs.id = sid;
            vs.startTime = nowSec - (5 - sid) * 3600;
            vs.endTime = nowSec + sid * 86400;
            vs.fightStartTime = Integer.valueOf(nowSec - 1800);
            vs.fightEndTime = Integer.valueOf(nowSec + 86400);
            round.stageList.add(vs);
        }
        resp.viewRoundInfos = round;
        resp.viewSchedule = Lists.newArrayList(round);
        resp.viewFightTime = buildSingleServerFightTimes(st);
        resp.swAlliRewardConfs = ConfigManager.getInstance().getSurvivalWarAlliRewardConfs();
        if (resp.swAlliRewardConfs == null) resp.swAlliRewardConfs = new ArrayList<>();
        resp.swUserRewardConfs = new ArrayList<>();
        try {
            List<com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarUserRewardConf> uConfs =
                    SurvivalWarConfManager.getUserRewardConfsByOpenTime(nowSec - 30 * 86400);
            if (uConfs != null) resp.swUserRewardConfs = uConfs;
        } catch (Throwable ignored) {}
        resp.userStageReward = buildSingleServerGoals(st);
        resp.paymentStageRewards = buildSingleServerPayRewards(st);
        resp.stageRewards = resp.paymentStageRewards;
        resp.battleRecord = new ArrayList<>();
        com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo totalRank =
                new com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo();
        totalRank.id = 1L;
        totalRank.timestamp = nowSec;
        resp.allianceTotalRank = totalRank;
        resp.broadcastUserRank = totalRank;
        return resp;
    }

    private List<com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarFightTime> buildSingleServerFightTimes(
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarState st) {
        int nowSec = (int) (System.currentTimeMillis() / 1000L);
        List<com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarFightTime> list = new ArrayList<>();
        int[] offsets = new int[] { 2 * 3600, 8 * 3600, 14 * 3600, 20 * 3600 };
        for (int i = 0; i < offsets.length; i++) {
            com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarFightTime ft =
                    new com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarFightTime();
            ft.id = i;
            ft.startTime = nowSec + offsets[i];
            ft.serverTime = nowSec;
            ft.selected = st != null && st.chooseTimeIdx != null && st.chooseTimeIdx.contains(Integer.valueOf(i));
            list.add(ft);
        }
        return list;
    }

    private List<com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal> buildSingleServerGoals(
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarState st) {
        long cur = (st != null) ? (long) (st.killScore + st.inspireScore + st.itemScore + st.airdropScore) : 0L;
        int mask = (st != null) ? st.stageRewardMask : 0;
        long[] targets = new long[] { 100L, 500L, 1200L, 2500L, 5000L, 10000L };
        List<com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal> goals =
                new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal>();
        for (int i = 0; i < targets.length; i++) {
            com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal g =
                    new com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal();
            g.index = Integer.valueOf(i + 1);
            g.cur = Long.valueOf(Math.min(cur, targets[i]));
            g.max = Long.valueOf(targets[i]);
            boolean claimed = (mask & (1 << i)) != 0;
            g.status = Integer.valueOf(claimed ? 2 : (cur >= targets[i] ? 1 : 0));
            g.rewards = Lists.newArrayList(new Reward(67240179, 0, i + 1), new Reward(67240022, 1, 2 + i));
            goals.add(g);
        }
        return goals;
    }

    private List<ViewStageReward> buildSingleServerPayRewards(
            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarState st) {
        int score = (st != null) ? st.payScore : 0;
        int mask = (st != null) ? st.payRewardMask : 0;
        int[] pts = new int[] { 100, 300, 600, 1200, 2500 };
        List<ViewStageReward> list = new ArrayList<ViewStageReward>();
        for (int i = 0; i < pts.length; i++) {
            ViewStageReward sr = new ViewStageReward();
            sr.stageId = Integer.valueOf(i + 1);
            sr.point = Integer.valueOf(pts[i]);
            boolean claimed = (mask & (1 << i)) != 0;
            sr.state = Integer.valueOf(claimed ? GameEnums.RewardStatus.received.id()
                    : (score >= pts[i] ? GameEnums.RewardStatus.notReceived.id() : 0));
            sr.unlock = Integer.valueOf(score >= pts[i] ? 1 : 0);
            sr.rewards = Lists.newArrayList(new Reward(67240179, 0, 2 + i));
            list.add(sr);
        }
        return list;
    }

    private RPCSWQueryAlliRank.Response buildSingleServerSwAlliRank(UserInfo user) {
        com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarRank(user, 0L);
        RPCSWQueryAlliRank.Response resp = new RPCSWQueryAlliRank.Response();
        ViewRankAlliInfo info = new ViewRankAlliInfo();
        info.id = 1L;
        info.timestamp = (int) (System.currentTimeMillis() / 1000L);
        ViewAlliance my = new ViewAlliance();
        my.id = r.myAlliance != null ? r.myAlliance.allianceId : user.getAllianceId();
        my.name = r.myAlliance != null ? r.myAlliance.name : "Sunrise Legion";
        my.shortName = r.myAlliance != null ? r.myAlliance.shortName : "SUN";
        my.serverId = Integer.valueOf(ConstantConfig.server_id);
        my.rank = Integer.valueOf(r.alliRoundRank);
        my.commonRankIndex = Integer.valueOf(r.alliRoundRank);
        my.commnRankScore = Long.valueOf(r.state != null ? r.state.terriScore : 1000L);
        info.info = my;
        info.ranks = Lists.newArrayList(my);
        resp.viewRankInfo = info;
        return resp;
    }

    private RPCSWQueryUserRank.Response buildSingleServerSwUserRank(UserInfo user) {
        com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarRank(user, 0L);
        RPCSWQueryUserRank.Response resp = new RPCSWQueryUserRank.Response();
        ViewRankUserInfo info = new ViewRankUserInfo();
        info.id = 1L;
        info.timestamp = (int) (System.currentTimeMillis() / 1000L);
        com.camelgames.messages.view.ViewUserSimple self = new com.camelgames.messages.view.ViewUserSimple();
        self.id = Long.valueOf(user.getId());
        self.name = user.getName();
        self.serverId = Integer.valueOf(ConstantConfig.server_id);
        self.commonRankIndex = Integer.valueOf(r.userRoundRank);
        long sc = r.state != null ? (long) (r.state.killScore + r.state.inspireScore + r.state.itemScore + r.state.airdropScore) : 0L;
        self.commnRankScore = Long.valueOf(sc);
        self.rankScore = Integer.valueOf((int) sc);
        info.info = self;
        info.ranks = Lists.newArrayList(self);
        resp.viewRankInfo = info;
        return resp;
    }
}
