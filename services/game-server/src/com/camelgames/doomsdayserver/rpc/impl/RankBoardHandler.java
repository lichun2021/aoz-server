package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RankBoardRewardType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossAlli;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossUser;
import com.camelgames.doomsdayserver.bean.AllianceDailyBossProgress;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.WorshipAlliance;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.AllianceBuildingHonourConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleRankBoardManager;
import com.camelgames.doomsdayserver.cross.bean.CrossStarAlliRank;
import com.camelgames.doomsdayserver.cross.bean.CrossStarUserRank;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.legendwar.LegendWarDataManager;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSQueryAlliRankFristOne;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSQueryAllianceRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSQueryUserRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSQueryUserRankFristOne;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllCommonRankInfoForFirstOne;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCommonRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRankBoardDailyReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceTreasureRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWHornor;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AllianceDonateUnit;
import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.LuckyDrawActivityService;
import com.camelgames.doomsdayserver.service.RankBoardDailyRewardService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.doomsdayserver.service.TowerDefenceService;
import com.camelgames.doomsdayserver.service.UserDonateLogService;
import com.camelgames.doomsdayserver.service.UserPrayerDonateLogService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.activity.cycle.rankborad.CycleRankBoardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RPCAnnotation
public class RankBoardHandler {

    @RPCMethodAnnotation
    public RPCGSQueryUserRankBoard.Response gsQueryUserRankBoard(RequestContext context, RPCGSQueryUserRankBoard.Request request) {
        RankInfoType rankType = IdEnum.get(RankInfoType.class, request.rankType);

        RPCGSQueryUserRankBoard.Response response = new RPCGSQueryUserRankBoard.Response();
        Ranking ranking = RankingManager.instance.get(rankType);

        List<RankUnit> units = ranking.topN(GlobalConf.instance.getMaxCommonRankInfoNum());
        for (RankUnit unit : units) {
            if (unit.getScore() == Ranking.DefaultScore && rankType == RankInfoType.UserKillEnemy) {
                break;
            }
            ViewUserSimple view = ViewService.instance.createUserRank(unit, false, rankType);
            if (view != null)
                response.ranks.add(view);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGSQueryAllianceRankBoard.Response gsQueryAllianceRankBoard(RequestContext context, RPCGSQueryAllianceRankBoard.Request request) {
        RankInfoType rankType = IdEnum.get(RankInfoType.class, request.rankType);
        RPCGSQueryAllianceRankBoard.Response response = new RPCGSQueryAllianceRankBoard.Response();

        Ranking ranking = RankingManager.instance.get(rankType);

        List<RankUnit> units = ranking.topN(GlobalConf.instance.getMaxCommonRankInfoNum());
        for (RankUnit unit : units) {
            if (unit.getScore() == Ranking.DefaultScore)
                continue;
            ViewAlliance view = ViewService.instance.createAllianceRank(unit, false, rankType);
            if (view != null)
                response.ranks.add(view);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetCommonRankInfo.Response getCommonRankInfo(RequestContext context, RPCGetCommonRankInfo.Request request) {
        UserInfo user = context.getUser();
        if (user == null) {
            RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
            return response;
        }
        RankInfoType rankType = IdEnum.get(RankInfoType.class, request.rankType);

        if (request.serverId != null) {
            if (LegendWarDataManager.instance.getServerConfMap().containsKey(request.serverId) || ExpeditionWarDataManager.instance.getConfMap().containsKey(request.serverId)
                /*|| SurvialWarDataManager.instance.getServerConfMap().containsKey(request.serverId)*/) {
                request.serverId = ConstantConfig.server_id;
            }
        }

        if (rankType == RankInfoType.AlliancePeak) {
            return createAlliancePeakRank(request.serverId, user.getAllianceId());
        }
        if (rankType == RankInfoType.SlaughterCarnivalActivityRank) {
            return this.getSlaughterCarnivalActivityRank(user, request.activityId);
        }
        if (rankType == RankInfoType.AllianceDailyBoss) {
            return getAllianceDailyBossActivityRank(user);
        }
        
        if (rankType == RankInfoType.OpenPowerImproveRank) {
            return OpenPowerImproveActivityManager.instance.getOpenPowerImproveRank(user, request.activityId);
        }
        
        if (rankType == RankInfoType.StarAlliancePower || rankType == RankInfoType.StarAllianceKillEnemy || rankType == RankInfoType.StarAlliancePopularity) {
            RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
            List<CrossStarAlliRank> list = RankingManager.instance.getStarAlliRank(GlobalConf.instance.getMaxCommonRankInfoNum(), rankType.id());
            if (list != null && list.size() > 0) {
                List<ViewAlliance> viewList = ViewService.instance.creatStarAlliRank(list);
                response.ranks.addAll(viewList);
                for (ViewAlliance v : viewList) {
                    if (v.id == user.getAllianceId()) {
                        response.selfRank = v;
                    }
                }
            }
            return response;
        }
        if (rankType == RankInfoType.StarUserPower || rankType == RankInfoType.StarUserLevel || rankType == RankInfoType.StarUserMajorCityLevel 
                || rankType == RankInfoType.StarUserKillEnemy || rankType == RankInfoType.StarUserDecorate || rankType == RankInfoType.StarUserPopularity) {
            RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
            List<CrossStarUserRank> list = RankingManager.instance.getStarUserRank(GlobalConf.instance.getMaxCommonRankInfoNum(), rankType.id());
            if (list != null && list.size() > 0) {
                List<ViewUserSimple> viewList = ViewService.instance.creatStarUserRank(list);
                response.ranks.addAll(viewList);
                for (ViewUserSimple v : viewList) {
                    if (v.id == user.getId()) {
                        response.selfRank = v;
                    }
                }
            }
            return response;
        }

        if (request.serverId == ConstantConfig.server_id || request.serverId == user.getJumpedServerId()) {
            if (RankInfoType.isCycleGroupActivityRank(rankType)) {
                return getCycleGroupActivityRankBoard(rankType, user, request.activityId, request.subActivityId);
            } else if (RankInfoType.isAllianceRank(rankType)) {
                return getAllianceRankBoard(rankType, user);
            } else if (RankInfoType.isUserRank(rankType)) {
                return getUserRankBoard(rankType, user);
            } else if (RankInfoType.isAllianceDonateRank(rankType)) {
                return getAllianceDonateRank(rankType, user);
            } else if (RankInfoType.isAllianceFlagRank(rankType)) {
                return getAllianceFlagBoard(rankType, user);
            } else if (RankInfoType.isAlliancePrayerDonate(rankType)) {
                return this.getPrayerDonateRank(rankType, user);
            } else if (RankInfoType.isLuckyDrawActivity(rankType)) {
                return getLuckyDrawActivityRank(user, request.activityId);
            }/* else if (RankInfoType.isSlaughterCarnivalActivity(rankType)) {
                return getSlaughterCarnivalActivityRank(user, request.activityId);
            }*/ else if (RankInfoType.isEndlessTDWeekRank(rankType)) {
                return this.getEndlessTDWeekRank(rankType, user, 0);
            } else
                throw RPCExceptions.unknow();
        } else {
            if (RankInfoType.isAllianceRank(rankType)) {
                RPCGSQueryAllianceRankBoard.Request forwardMessage = new RPCGSQueryAllianceRankBoard.Request();
                forwardMessage.serverId = request.serverId;
                forwardMessage.rankType = request.rankType;
                RPCGSQueryAllianceRankBoard.Response msg = GSService.instance.tryForwardRequest(forwardMessage.serverId, forwardMessage, RPCGSQueryAllianceRankBoard.Response.class);

                RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
                if (msg.ranks != null)
                    response.ranks.addAll(msg.ranks);
                return response;
            } else if (RankInfoType.isUserRank(rankType)) {
                RPCGSQueryUserRankBoard.Request forwardMessage = new RPCGSQueryUserRankBoard.Request();
                forwardMessage.serverId = request.serverId;
                forwardMessage.rankType = request.rankType;
                RPCGSQueryUserRankBoard.Response msg = GSService.instance.tryForwardRequest(forwardMessage.serverId, forwardMessage, RPCGSQueryUserRankBoard.Response.class);

                RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
                if (msg.ranks != null)
                    response.ranks.addAll(msg.ranks);
                return response;
            } else
                throw RPCExceptions.unknow();
        }
    }

    private RPCGetCommonRankInfo.Response getEndlessTDWeekRank(RankInfoType rankType, UserInfo user, Integer weekIndex) {
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        weekStartTime -= weekIndex * 7 * 24 * 3600;
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
        if (TowerDefenceService.instance.hasRanking(weekStartTime)) {
            Ranking ranking = TowerDefenceService.instance.getWeekRanking(weekStartTime);
            List<RankUnit> units = ranking.topN(TowerDefenceService.DISPLAY_RANK_COUNT);
            int index = 0;
            for (RankUnit unit : units) {
                ViewUserSimple view = createUserSimpleView(unit);
                if (view != null) {
                    view.commonRankIndex = index;
                    view.commnRankScore = unit.getScore();
                    index++;
                    response.ranks.add(view);
                }
            }

            if (ranking.hasRanking(user.getId())) {
                RankUnit unit = ranking.findById(user.getId());
                if (unit != null) {
                    ViewUserSimple view = createUserSimpleView(unit);
                    if (view != null) {
                        view.commonRankIndex = unit.getIndex();
                        view.commnRankScore = unit.getScore();
                        response.selfRank = view;
                    }
                }
            }
        }
        return response;
    }

    public static RPCGetCommonRankInfo.Response getLuckyDrawActivityRank(UserInfo user, long activityId) {
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
        Ranking ranking = LuckyDrawActivityService.instance.loadAndGetRankData(activityId, true);
        List<RankUnit> units = ranking.topN(50);
        int index = 0;
        for (RankUnit unit : units) {
            ViewUserSimple view = createUserSimpleView(unit);
            if (view != null) {
                view.commonRankIndex = index;
                index++;
                response.ranks.add(view);
            }
        }

        if (ranking.hasRanking(user.getId())) {
            RankUnit unit = ranking.findById(user.getId());
            if (unit != null) {
                ViewUserSimple view = createUserSimpleView(unit);
                if (view != null) {
                    view.commonRankIndex = unit.getIndex();
                    response.selfRank = view;
                }
            }
        }
        return response;
    }

    public static RPCGetCommonRankInfo.Response getSlaughterCarnivalActivityRank(UserInfo user, long activityId) {
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
        Ranking ranking = SlaughterCarnivalActivityService.instance.loadAndGetRankData(activityId);
        List<RankUnit> units = ranking.topN(50);
        int index = 0;
        for (RankUnit unit : units) {
            ViewUserSimple view = createUserSimpleView(unit);
            if (view != null) {
                view.commonRankIndex = index;
                index++;
                response.ranks.add(view);
            }
        }

        if (user != null) {
            if (ranking.hasRanking(user.getId())) {
                RankUnit unit = ranking.findById(user.getId());
                if (unit != null) {
                    ViewUserSimple view = createUserSimpleView(unit);
                    if (view != null) {
                        view.commonRankIndex = unit.getIndex();
                        response.selfRank = view;
                    }
                }
            }
        }
        return response;
    }

    public static RPCGetCommonRankInfo.Response getAllianceTreasureActivityRank(long userId, long allianceId, long activityId) {
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
        if (allianceId == 0) return response;
        Ranking ranking = AllianceTreasureActivityService.instance.loadAndGetRankData(allianceId, activityId);
        List<Boolean> allThumbStatus = AllianceTreasureActivityService.instance.getRankThumbStatus(ranking, userId, allianceId, activityId);
        List<RankUnit> units = ranking.topN(100);
        int index = 0;
        for (RankUnit unit : units) {
            ViewAllianceTreasureRank view = ViewService.instance.createAllianceTreasureRank(unit); // 得到了玩家id和玩家名
            view.commonRankIndex = index;
            view.thumbStatus = allThumbStatus.get(index);
            index++;
            response.ranks.add(view);
            if (unit.getId() == userId) {
                response.selfRank = view;
            }
        }
        return response;
    }

    public static ViewUserSimple createUserSimpleView(RankUnit unit) {
        long rankUserId = unit.getId();
        WorldUser rankUser = WorldUserManager.getInstance().getUserRead(rankUserId);
        if (rankUser != null) {
            ViewUserSimple userSimple = new ViewUserSimple();
            userSimple.id = rankUserId;
            userSimple.name = rankUser.getName();
            userSimple.icon = rankUser.getSystemIcon();
            userSimple.customIcon = rankUser.getCustomIcon();
            userSimple.iconBox = rankUser.getIconBox();
            if (rankUser.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(rankUser.getAllianceId());
                if (alliance != null) {
                    userSimple.allianceShortName = alliance.getShortName();
                    userSimple.allianceFullName = alliance.getName();
                }
            }
            userSimple.commnRankScore = unit.getScore();
            return userSimple;
        } else {
            return null;
        }
    }

    private RPCGetCommonRankInfo.Response getAllianceDonateRank(RankInfoType rankType, UserInfo user) {
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();

        AllianceDonateUnit donate = UserDonateLogService.instance.queryAllianceDonateUnit(user.getAllianceId(), rankType);
        if (rankType == RankInfoType.AllianceDonateWeek) {
            response.time = (int) (Time.startOfWeek(Time.nowLong() + 7 * Time.Day) / 1000);
        }
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        Map<Long, Integer> memberRankMap = Maps.newHashMap();
        for (AllianceMember member : members) {
            memberRankMap.put(member.getUserId(), member.getRank());
        }

        List<Long> allRanks = donate.getRanks();

        int index = 0;
        for (long userId : allRanks) {
            ViewUserSimple vus = ViewService.instance.createUserInfoViewByOthers(userId);
            if (vus != null) {
                vus.commnRankScore = donate.getScore(userId);
                vus.commonRankIndex = index;
                vus.allianceRank = memberRankMap.get(userId);
                response.ranks.add(vus);

                index++;
            }
        }

        return response;
    }

    private RPCGetCommonRankInfo.Response getCycleGroupActivityRankBoard(RankInfoType rankType, UserInfo user, int activityId, int subActivityId) {
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
        try {
            CycleGroupRankActivityConf activity = CycleGroupRankActManager.instance.getCurrentActivity();
            Assertion.notNull(activity, "activity %d not exist", activityId);
            Assertion.isFalse(activity.getId() != activityId, "activity %d not exist", activityId);
            ActivityState state = ActivityService.instance.getActivityStatus(activityId);
            SubActivityConf subActivity = activity.getCurrentSubActivity();
            if (subActivity != null) {
                // SubActivityConf subActivity =
                // activity.getCurrentSubActivity();
                if (activity.isOpend() && activity.isGroupValid()) {
                    List<RankUnit> units = CycleRankBoardService.instance.topN(state.getValue1(), subActivity.getTargetType(), GlobalConf.instance.getMaxCommonRankInfoNum());
                    for (RankUnit unit : units) {
                        ViewUserSimple view = ViewService.instance.createUserRank(unit, false);
                        if (view != null)
                            response.ranks.add(view);
                    }
                    if (user != null) {
                        RankUnit unit = CycleRankBoardService.instance.findById(state.getValue1(), subActivity.getTargetType(), user.getId());
                        response.selfRank = ViewService.instance.createUserRank(unit, true);
                    }
                }
            } else {
                if (activity.isOpend()) {
                    List<RankUnit> units = CycleRankBoardService.instance.totalTopN(state.getValue1(), GlobalConf.instance.getMaxCommonRankInfoNum());
                    for (RankUnit unit : units) {
                        ViewUserSimple view = ViewService.instance.createUserRank(unit, false);
                        if (view != null)
                            response.ranks.add(view);
                    }
                    if (user != null) {
                        RankUnit unit = CycleRankBoardService.instance.findTotalRankById(state.getValue1(), user.getId());
                        response.selfRank = ViewService.instance.createUserRank(unit, true);
                    }

                }
            }
        } catch (Exception e) {
            LoggerService.error("AccountHandler.getCycleGroupActivityRankBoard error.activityId=" + activityId + " subActivityId=" + subActivityId, e);
        }
        return response;
    }

    private RPCGetCommonRankInfo.Response getUserRankBoard(RankInfoType rankType, UserInfo user) {
        if (rankType == RankInfoType.UserKillEnemy) {
            WorldUserManager.getInstance().refreshUser(user.getId());
            RankingManager.instance.recordRanking(RankInfoType.UserKillEnemy, user.getId());
        }
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();

        Ranking ranking = RankingManager.instance.get(rankType);

        List<RankUnit> units = ranking.topN(GlobalConf.instance.getMaxCommonRankInfoNum());
        for (RankUnit unit : units) {
            if (unit.getScore() == Ranking.DefaultScore && (rankType == RankInfoType.UserKillEnemy || rankType == RankInfoType.UserDecorate || rankType == RankInfoType.fighterPower)) {
                break;
            }
            ViewUserSimple view = ViewService.instance.createUserRank(unit, false, rankType);
            if (view != null)
                response.ranks.add(view);
        }
        if (user != null) {
            RankUnit unit = ranking.findById(user.getId());
            response.selfRank = ViewService.instance.createUserRank(unit, true, rankType);
        }
        if (rankType == RankInfoType.UserPower) {
            CommonResponse.updateUserSimpleView(user.getId());
        }
        return response;
    }

    private RPCGetCommonRankInfo.Response getAllianceRankBoard(RankInfoType rankType, UserInfo user) {
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();

        Ranking ranking = RankingManager.instance.get(rankType);

        List<RankUnit> units = ranking.topN(GlobalConf.instance.getMaxCommonRankInfoNum());
        for (RankUnit unit : units) {
            if (unit.getScore() == Ranking.DefaultScore)
                continue;
            ViewAlliance view = ViewService.instance.createAllianceRank(unit, false, rankType);
            if (view != null)
                response.ranks.add(view);
        }
        if (user != null) {
            if (user.hasAlliance()) {
                if (rankType != RankInfoType.AllianceDailyBoss || ranking.hasRanking(user.getAllianceId())) {
                    RankUnit unit = ranking.findById(user.getAllianceId()); //findById函数会自动插入ranking
                    response.selfRank = ViewService.instance.createAllianceRank(unit, true, rankType);
                }
            }
        }
        return response;
    }

    private RPCGetCommonRankInfo.Response getAllianceFlagBoard(RankInfoType rankType, UserInfo user) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<WorshipAlliance> alliList = dbTool.findAll(WorshipAlliance.class);
        List<ViewAlliance> list = Lists.newArrayList();
        for (WorshipAlliance alli : alliList) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(alli.getAllianceId());
            if (worldAlliance != null && worldAlliance.getChiefId() != 0) {
                ViewAlliance view = ViewService.instance.createAllianceSimplestView(worldAlliance);
                view.chiefInfo = ViewService.instance.createSimpleUserInfoView(worldAlliance.getChiefId());
                view.totalWorship = alli.getTotalVisit();
                view.todayWorship = alli.todayVisitNum();
                view.honorBuildingGid = worldAlliance.getAllianceHonorBuildingGid();
                list.add(view);
            }
        }
        Collections.sort(list, new Comparator<ViewAlliance>() {
            @Override
            public int compare(ViewAlliance o1, ViewAlliance o2) {
                if (o1.totalWorship - o2.totalWorship == 0) {
                    if (o1.todayWorship - o2.todayWorship == 0) {
                        return Long.compare(o1.id, o2.id);
                    }
                    return Integer.compare(o2.todayWorship, o1.todayWorship);
                }
                return Integer.compare(o2.totalWorship, o1.totalWorship);
            }
        });

        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
        response.ranks.addAll(list);
        return response;
    }

    private RPCGetCommonRankInfo.Response getPrayerDonateRank(RankInfoType rankType, UserInfo user) {
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();

        AllianceDonateUnit donate = UserPrayerDonateLogService.instance.queryAllianceDonateUnit(user.getAllianceId());

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        Map<Long, Integer> memberRankMap = Maps.newHashMap();
        for (AllianceMember member : members) {
            memberRankMap.put(member.getUserId(), member.getRank());
        }

        List<Long> allRanks = donate.getRanks();

        int index = 0;
        for (long userId : allRanks) {
            ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(userId);
            if (vus != null) {
                vus.commnRankScore = donate.getScore(userId);
                vus.commonRankIndex = index;
                vus.allianceRank = memberRankMap.get(userId);
                response.ranks.add(vus);

                index++;
            }
        }

        return response;
    }

    private RPCGetCommonRankInfo.Response getSlaughterCarnivalActivityRank(UserInfo user, Integer activityId) {
        RPCGetCommonRankInfo.Response response = new RPCGetCommonRankInfo.Response();
        Map<Long, Long> rows = SlaughterCarnivalActivityService.instance.getRankMap(activityId, 50);
        int index = 0;
        for (Map.Entry<Long, Long> ent : rows.entrySet()) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(ent.getKey());
            if (wu == null) {
                continue;
            }
            ViewUserSimple view = new ViewUserSimple();
            view.id = wu.getId();
            view.name = wu.getName();
            if (wu.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                if (alliance != null) {
                    view.allianceShortName = alliance.getShortName();
                }
            }
            view.commnRankScore = ent.getValue();
            view.commonRankIndex = index;
            if (wu.getId() == user.getId()) {
                response.selfRank = view;
            }
            index++;
            response.ranks.add(view);
        }
        return response;
    }
    
    private RPCGetCommonRankInfo.Response getAllianceDailyBossActivityRank(UserInfo user) {
        RPCGetCommonRankInfo.Response resp = new RPCGetCommonRankInfo.Response();
        int selfRank = 0;
        LocalDateTime now = LocalDateTime.now();
        long startOfTheWeek = Time.startOfWeek(Time.nowLong());
        if (now.getDayOfWeek() == DayOfWeek.SUNDAY) {
            //当前时间是周日从上周周1开始时间
            startOfTheWeek -= Time.Day * 6;
        } else {
            //周一~周六从本周周1开始时间
            startOfTheWeek += Time.Day * 1;
        }
        LoggerService.debug("StartofTheWeek is :{}", startOfTheWeek);
        List<Map> damages =
                GameStorageManager.getInstance().getDbTool().getList("SELECT alliance_id, sum( damage ) AS damage from " + AllianceDailyBigBossUser.EntryTableName
                        + " where start_time >= ? GROUP BY alliance_id ORDER BY damage DESC", new Object[]{startOfTheWeek});

        List<Long> cacahList = Lists.newArrayList();
        for (Map row : damages) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(((Number) row.get("alliance_id")).longValue());
            if (alliance == null) {
                continue;
            }
            selfRank += 1;
            ViewAlliance va = null;
            if (resp.ranks.size() < GlobalConf.instance.getMaxCommonRankInfoNum()) {
                va = ViewService.instance.createAllianceSimpleView(alliance);
                va.dailyBossIndex = 26;
                va.dailyBossKillCount = 0;
                va.dailyBossHpPercent = 1.0D;
                va.allianceDailyBigBossDamageScore = ((Number) row.get("damage")).longValue();
                resp.ranks.add(va);
                cacahList.add(alliance.getId());
            }
            if (va != null && va.id == user.getAllianceId()) {
                va.commonRankIndex = selfRank - 1;
                resp.selfRank = va;
            }
        }

        List<Map> allAlianceBigBossMap =
                GameStorageManager.getInstance().getDbTool().getList("SELECT alliance_id, start_time from " + AllianceDailyBigBossAlli.EntryTableName
                        + " ORDER BY start_time asc", new Object[]{});

        for (Map row : allAlianceBigBossMap) {
            long allianceId = ((Number) row.get("alliance_id")).longValue();
            if (cacahList.contains(allianceId)) {
                continue;
            }
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (alliance == null) {
                continue;
            }
            selfRank += 1;
            ViewAlliance va = null;
            if (resp.ranks.size() < GlobalConf.instance.getMaxCommonRankInfoNum()) {
                va = ViewService.instance.createAllianceSimpleView(alliance);
                va.dailyBossIndex = 26;
                va.dailyBossKillCount = 0;
                va.dailyBossHpPercent = 1.0D;
                va.allianceDailyBigBossDamageScore = 0L;
                resp.ranks.add(va);
                cacahList.add(alliance.getId());
            }
            if (va != null && va.id == user.getAllianceId()) {
                va.commonRankIndex = selfRank - 1;
                resp.selfRank = va;
            }
        }

        List<Map> rows = GameStorageManager.getInstance().getDbTool().getList("select alliance_id, current_index, current_kill_count, hp_percent, case when final_kill_time=0 then " + Integer.MAX_VALUE
                + " else final_kill_time end as final_kill_time from " + AllianceDailyBossProgress.EntryTableName
                + " order by current_index desc, final_kill_time asc, hp_percent asc, alliance_id asc", new Object[]{});
        for (Map row : rows) {
            long allianceId = ((Number) row.get("alliance_id")).longValue();
            if (cacahList.contains(allianceId)) {
                continue;
            }
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (alliance == null) {
                continue;
            }
            selfRank += 1;
            ViewAlliance va = null;
            if (resp.ranks.size() < GlobalConf.instance.getMaxCommonRankInfoNum()) {
                va = ViewService.instance.createAllianceSimpleView(alliance);
                va.dailyBossIndex = ((Number) row.get("current_index")).intValue();
                va.dailyBossKillCount = ((Number) row.get("current_kill_count")).intValue();
                va.dailyBossHpPercent = ((Number) row.get("hp_percent")).doubleValue();
                resp.ranks.add(va);
            }
            if (va != null && va.id == user.getAllianceId()) {
                va.commonRankIndex = selfRank - 1;
                resp.selfRank = va;
            }
        }
        return resp;
    }

    private RPCGetCommonRankInfo.Response createAlliancePeakRank(int serverId, long allianceId) {
        RPCGetCommonRankInfo.Response resp = new RPCGetCommonRankInfo.Response();

        int rank = 0;
        List<Map> resultMap = AlliBattleDBToolManager.instance.getReadDbTool().getList(
                "select c.id, c.name, c.short_name, c.language, c.flag, c.custom_flag, c.custom_flag_effect, c.power, c.server_id, e.score from cross_alliance c, cross_alliance_ext e where c.id= e.id and c.server_id="
                        + serverId + " order by score desc, id asc;", new Object[]{});
        List<Long> allianceIdOrders = AlliBattleRankBoardManager.instance.getOrders();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        List<Long> ids = Lists.newArrayList();
        for (Map row : resultMap) {
            ids.add(((Number) row.get("id")).longValue());
        }
        Map<Long, ViewUserSimple> chiefMap = Maps.newHashMap();
        if (ids.size() > 0) {
            List<Map> temp = dbTool.getList("select u.id, u.name, u.alliance_id from user_info u, alliance_member m where m.alliance_id in (" + GameUtility.convertListToString(ids)
                    + ") and m.user_id=u.id and m.member_rank=5;", new Object[]{});
            for (Map row : temp) {
                long uid = ((Number) row.get("id")).longValue();
                String name = row.get("name").toString();
                long aid = ((Number) row.get("alliance_id")).longValue();

                ViewUserSimple chief = new ViewUserSimple();
                chief.id = uid;
                chief.allianceId = aid;
                chief.name = name;
                chiefMap.put(aid, chief);
            }
        }
        Map<Long, Integer> honorBuildingMap = Maps.newHashMap();
        if (ids.size() > 0) {
            int now = Time.nowInt();
            String sql = "select alliance_id, gid, expired_time from alliance_building where alliance_id in ("+GameUtility.convertListToString(ids)+") and expired_time > 0 and node_id != -1 and demolished = 0";
            List<Map> tmp = dbTool.getList(sql, new Object[]{} );
            for (Map row : tmp) {
                long aid = ((Number) row.get("alliance_id")).longValue();
                int gid = ((Number) row.get("gid")).intValue();
                int expiredTime = ((Number) row.get("expired_time")).intValue();
                if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
                    if (expiredTime >= now) {
                        if (honorBuildingMap.containsKey(aid)) {
                            int lastGid = honorBuildingMap.get(aid);
                            AllianceBuildingHonourConf lastConf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(lastGid).getHonourConf();
                            AllianceBuildingHonourConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid).getHonourConf();
                            if (conf.getPriority() < lastConf.getPriority()) {
                                honorBuildingMap.put(aid, gid);
                            }
                        } else {
                            honorBuildingMap.put(aid, gid);
                        }
                    }
                }
            }
        }
        for (Map row : resultMap) {
            long aid = ((Number) row.get("id")).longValue();
            if (chiefMap.containsKey(aid) && allianceIdOrders.contains(aid)) {
                ViewAlliance view = new ViewAlliance();
                view.id = aid;
                view.shortName = row.get("short_name").toString();
                view.name = row.get("name").toString();
                view.language = ((Number) row.get("language")).intValue();
                view.flag = AlliBattleRankBoardManager.instance.getAllianceCustomFlagStr(row.get("flag").toString(), ((Number) row.get("custom_flag")).longValue(), ((Number) row.get(
                        "custom_flag_effect")).intValue());
                view.serverId = ((Number) row.get("server_id")).intValue();
                view.commonRankIndex = rank;
                view.commnRankScore = (long) (((Number) row.get("score")).intValue());
                view.chiefInfo = chiefMap.get(aid);
                view.honorBuildingGid = honorBuildingMap.getOrDefault(aid, -1);
                resp.ranks.add(view);
                if (allianceId == view.id) {
                    resp.selfRank = view;
                }
                view.commonRankIndex = (int) (allianceIdOrders.indexOf(aid));
                view.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(aid, view.commnRankScore);
                rank += 1;
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCAllCommonRankInfoForFirstOne.Response getAllCommonRankInfoForFirstOne(RequestContext context, RPCAllCommonRankInfoForFirstOne.Request request) {
        long time = Time.nowLong();
        UserInfo user = context.getUser();
        RPCAllCommonRankInfoForFirstOne.Response response = new RPCAllCommonRankInfoForFirstOne.Response();
        if (user == null) {
            response.starRewardStatus = false;
            response.worldRewardStatus = false;
            response.rewards = GlobalConf.instance.getRankBoardDailyReward();
            return response;
        }
        long userId = user.getId();
        if (LegendWarDataManager.instance.getServerConfMap().containsKey(request.serverId) || ExpeditionWarDataManager.instance.getConfMap().containsKey(request.serverId)) {
            request.serverId = ConstantConfig.server_id;
        }
        response.starRewardStatus = RankBoardDailyRewardService.instance.getStarRewardStatus(userId);
        response.worldRewardStatus = RankBoardDailyRewardService.instance.getWorldRewardStatus(userId);
        response.rewards = GlobalConf.instance.getRankBoardDailyReward();

        List<RankInfoType> rankTypes = RankingManager.instance.getRankEnumForFirstOne();
        rankTypes.addAll(RankingManager.instance.getStarRankEnumForFirstOne());
        ViewRankInfo rankInfo;
        for (RankInfoType rankType : rankTypes) {
            rankInfo = new ViewRankInfo();
            rankInfo.id = rankType.id();
            if (rankType == RankInfoType.AlliancePeak) {
                List<MessageBase> list = createAlliancePeakRank(request.serverId, user.getAllianceId()).ranks;
                if (list != null && list.size() > 0) {
                    rankInfo.info = list.get(0);
                }
            }
            if (request.serverId == ConstantConfig.server_id || request.serverId == user.getJumpedServerId()) {
                List<RankUnit> units = RankingManager.instance.getRankLimit(rankType);
                if (units != null && units.size() > 0) {
                    if (RankInfoType.isAllianceRank(rankType)) {
                        for (int i = 0; i < Math.min(units.size(), 3); i++) {
                            RankUnit unit = units.get(i);
                            AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(unit.getId());
                            if (allianceInfo != null) {
                                ViewAlliance view = ViewService.instance.createAllianceRank(unit, false);
                                rankInfo.info = view;
                                break;
                            }
                        }

                    } else if (RankInfoType.isUserRank(rankType)) {
                        ViewUserSimple view = ViewService.instance.createUserRank(units.get(0), false, rankType);
                        rankInfo.info = view;
                    }
                }
            }
            if (rankType == RankInfoType.StarAlliancePower || rankType == RankInfoType.StarAllianceKillEnemy
                    || rankType == RankInfoType.StarAlliancePopularity) {
                List<CrossStarAlliRank> list = RankingManager.instance.getStarAlliRank(1, rankType.id());
                if (list != null && list.size() > 0) {
                    List<ViewAlliance> viewList = ViewService.instance.creatStarAlliRank(list);
                    rankInfo.info = viewList.get(0);
                }
            } else if (rankType == RankInfoType.StarUserPower || rankType == RankInfoType.StarUserKillEnemy
                    || rankType == RankInfoType.StarUserLevel || rankType == RankInfoType.StarUserMajorCityLevel 
                    || rankType == RankInfoType.StarUserDecorate || rankType == RankInfoType.StarUserPopularity) {
                List<CrossStarUserRank> list = RankingManager.instance.getStarUserRank(1, rankType.id());
                if (list != null && list.size() > 0) {
                    List<ViewUserSimple> viewList = ViewService.instance.creatStarUserRank(list);
                    rankInfo.info = viewList.get(0);
                }
            }
            response.ranks.add(rankInfo);
        }

        if (request.serverId != ConstantConfig.server_id && request.serverId != user.getJumpedServerId()) {
            List<Integer> rankType = Lists.newArrayList();
            for (RankInfoType type : rankTypes) {
                rankType.add(type.id());
            }
            RPCGSQueryAlliRankFristOne.Request alliMessage = new RPCGSQueryAlliRankFristOne.Request();
            alliMessage.serverId = request.serverId;
            alliMessage.rankType = rankType;
            RPCGSQueryAlliRankFristOne.Response alliMsg = GSService.instance.tryForwardRequest(alliMessage.serverId, alliMessage, RPCGSQueryAlliRankFristOne.Response.class);
            if (alliMsg.ranks != null) {
                for (ViewAlliance view : alliMsg.ranks) {
                    rankInfo = new ViewRankInfo();
                    rankInfo.id = view.commonRankType;
                    rankInfo.info = view;
                    response.ranks.add(rankInfo);
                }
            }

            RPCGSQueryUserRankFristOne.Request userMessage = new RPCGSQueryUserRankFristOne.Request();
            userMessage.serverId = request.serverId;
            userMessage.rankType = rankType;
            RPCGSQueryUserRankFristOne.Response userMsg = GSService.instance.tryForwardRequest(userMessage.serverId, userMessage, RPCGSQueryUserRankFristOne.Response.class);
            if (userMsg.ranks != null) {
                for (ViewUserSimple view : userMsg.ranks) {
                    rankInfo = new ViewRankInfo();
                    rankInfo.id = view.commonRankType;
                    rankInfo.info = view;
                    response.ranks.add(rankInfo);
                }
            }
        }

        int serverId = ConstantConfig.server_id;
        int starId = ExpeditionStarManager.getStarId(serverId);
        ExpeditionStar star = ExpeditionWarDataManager.instance.findStar(starId);
        if (star != null) {
            ViewEWHornor view = new ViewEWHornor();
            view.id = star.getId();
            view.minSvr = ExpeditionStarManager.getStarMinServer(star.getId());
            view.maxSvr = ExpeditionStarManager.getStarMaxServer(star.getId());
            if (star.getWinUser() != null) {
                view.topWinner = star.getWinUser();
            }
            if (!Strings.isNullOrEmpty(star.getStarName())) {
                view.starName = star.getStarName();
            }
            view.topServer = GSService.instance.getServerHornorMapData(star.getWinServer());
            response.hornor = view;
        }

        LoggerService.debug("getAllCommonRankInfoForFirstOne use time for long:{}", Time.nowLong() - time);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGSQueryAlliRankFristOne.Response gsQueryAlliRankFristOne(RequestContext context, RPCGSQueryAlliRankFristOne.Request request) {
        RPCGSQueryAlliRankFristOne.Response response = new RPCGSQueryAlliRankFristOne.Response();
        for (Integer types : request.rankType) {
            RankInfoType type = IdEnum.get(RankInfoType.class, types);
            List<RankUnit> units = RankingManager.instance.getRankLimit(type);
            if (units != null && units.size() > 0) {
                if (RankInfoType.isAllianceRank(type)) {
                    ViewAlliance view = ViewService.instance.createAllianceRank(units.get(0), false);
                    if (view != null) {
                        view.commonRankType = types;
                        response.ranks.add(view);
                    }
                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGSQueryUserRankFristOne.Response gsQueryUserRankFristOne(RequestContext context, RPCGSQueryUserRankFristOne.Request request) {
        RPCGSQueryUserRankFristOne.Response response = new RPCGSQueryUserRankFristOne.Response();
        for (Integer types : request.rankType) {
            RankInfoType type = IdEnum.get(RankInfoType.class, types);
            List<RankUnit> units = RankingManager.instance.getRankLimit(type);
            if (units != null && units.size() > 0) {
                if (RankInfoType.isUserRank(type)) {
                    ViewUserSimple view = ViewService.instance.createUserRank(units.get(0), false, type);
                    if (view != null) {
                        view.commonRankType = types;
                        response.ranks.add(view);
                    }
                }
            }

        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCRankBoardDailyReward.Response getRankBoardDailyReward(RequestContext context, RPCRankBoardDailyReward.Request request) {
        RPCRankBoardDailyReward.Response response = new RPCRankBoardDailyReward.Response();
        UserInfo user = context.getUser();
        Long userId = user.getId();
        boolean starRewardStatus = RankBoardDailyRewardService.instance.getStarRewardStatus(userId);
        boolean worldRewardStatus = RankBoardDailyRewardService.instance.getWorldRewardStatus(userId);
        response.rewards = GlobalConf.instance.getRankBoardDailyReward();

        if (starRewardStatus && request.type == RankBoardRewardType.StarBoard.id()) {
            RankBoardDailyRewardService.instance.updateStarRewardStatus(userId);
            RewardService.getInstance().giveRewards(user, GlobalConf.instance.getRankBoardDailyReward());
            response.starRewardStatus = false;
            response.worldRewardStatus = worldRewardStatus;
        } else if (worldRewardStatus && request.type == RankBoardRewardType.WorldBoard.id()) {
            RankBoardDailyRewardService.instance.updateWorldRewardStatus(userId);
            RewardService.getInstance().giveRewards(user, GlobalConf.instance.getRankBoardDailyReward());
            response.worldRewardStatus = false;
            response.starRewardStatus = starRewardStatus;
        }
        return response;
    }
}
