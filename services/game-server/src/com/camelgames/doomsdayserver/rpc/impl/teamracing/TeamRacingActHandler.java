package com.camelgames.doomsdayserver.rpc.impl.teamracing;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingFightObj;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingJoinRequest;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingAct;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingScoreLog;
import com.camelgames.doomsdayserver.bean.noviceguidance.UserNoviceGuidanceStatusData;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.teamracing.CatchTypeEnum;
import com.camelgames.doomsdayserver.configs.teamracing.OptionEnum;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingCarLvlConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingCarLvlScoreConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingCarSkillConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingCatchConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingColorConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingMapConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingRankRewardConf;
import com.camelgames.doomsdayserver.cross.bean.teamracing.TeamRacingGlobalScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCActiveTeamRacingMotor;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCDecomposeTeamRacingMotor;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCDoTeamRacingGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCGetTeamRacingHangUpRwd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCGetTeamRacingLvlRwd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCGetTeamRacingTeamScoreRwd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryTeamRacingGameKey;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryTeamRacingGetUserScoreList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryTeamRacingMotor;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryTeamRacingPanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryTeamRacingReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryTeamRacingTeamRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryUserTeamRacingRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCQueryUserTeamRacingScoreHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCSearchTeamForJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCSeeNewTeamRacingMotor;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCSeeTeamInfoSimple;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTeamRacingGetOneTeamInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTeamRacingOption;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTeamRacingTeamsForShow;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTransferFormMotor;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTrapTeamRacingMotor;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingRequest;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingScoreHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeamSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTrapResp;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamUserSimple;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingMotorService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldTeamLockManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.hash.Hashing;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * @Title: TeamRacingActHandler
 * @ClassName: com.camelgames.doomsdayserver.rpc.impl.teamracing.TeamRacingActHandler.java
 * @Description: 组队赛车消息处理器
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-18
 */
@RPCAnnotation
public class TeamRacingActHandler {
    /**
     * 查询活动主面板
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCQueryTeamRacingPanel.Response queryTeamRacingPanel(RequestContext context, RPCQueryTeamRacingPanel.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        UserTeamRacingAct userAct = TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());


        RPCQueryTeamRacingPanel.Response resp = new RPCQueryTeamRacingPanel.Response();
        if (state.isFight()) {
            resp.status = 2;
            resp.endTimestamp = state.getEndFightTimeSecond();
        } else if (state.isSendRewardPeriod()) {
            resp.status = 3;
            resp.endTimestamp = state.getEndShowTimeSecond();
        } else if (state.isMatch()) {
            resp.status = 1;
            resp.endTimestamp = state.getEndMatchTimeSecond();
        }

        UserTeamRacingMotor motor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), state.getActivityId());
        resp.curMotor = motor != null ? motor.toView() : null;
        resp.itemNum = conf.getExpItemNum(user.getId());
        resp.levelConfs = conf.getLevelViews();
        resp.colorConfs = conf.getColorViews();

        TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
        resp.teamScore = teamInfo != null ? teamInfo.getScore() : 0;
        int teamRank = -1;
        resp.team = teamInfo != null ? TeamRacingService.instance.transferTeamInfoToView(state, teamInfo, userAct, 0l) : null;
        if (resp.teamScore > 0) {
            int tmpRank = TeamRacingActivityManager.instance.queryTeamRank(resp.teamScore, teamInfo.getUpdateTime(), conf);
            if (tmpRank <= TeamRacingActivityManager.CURRENT_ACTIVITY_CACHE_RANK_COUNT) {
                teamRank = tmpRank;
            }
            resp.team.teamRankIndex = teamRank;
        }
        resp.applyTeamMax = conf.getApplyTeamNum();
        resp.applyTeamList = TeamRacingService.instance.getApplyViewTeamListByMyUid(state, user.getId());

        resp.oilRatio = conf.getOilRatio();
        resp.speedRatio = conf.getSpeedRatio();
        resp.xpGid = conf.getExpGid();
        resp.xpCnt = conf.getExpCnt();
        resp.maxFightNum = conf.getFightTimesLimit();
        resp.curFightNum = TeamRacingService.instance.getFightNum(user.getId());
        resp.lvlRwds = TeamRacingService.instance.getLvlRwdsView(user.getId(), conf);
        resp.teamScoreRwds = TeamRacingService.instance.getTeamScoreRwdsView(userAct, conf);
        resp.selfMaxScore = userAct.getMaxScore();
        resp.createTeamNeedMojo = conf.getCreateTeamMojo();
        int day = (int) ((Time.nowLong() - state.getStartTimeSecond() * 1000L) / Time.Day) + 1;
        resp.jumpIds = conf.getJumpIds(day, user.getLanguage());
        resp.hangUpCntEachHour = conf.getHangUpCnt();
        resp.hangUpMax = conf.getHangUpMax();
        resp.teamRacingMonsterConfs = conf.getMonsterViews();
        resp.skillConfs = conf.getSkillConfViews();
        resp.trapMojoCostEachTimes = TeamRacingService.instance.getTrapMojo(user);
        resp.oilCostEachSec = conf.getOilCost();
        resp.speedRate = conf.getSpeedRate();
        resp.mojoTrapTimesLimit = conf.getDailyGoldNum();
        resp.mojoTrapTimes = userAct.getDailyMojoTrap();
        resp.initialSpeed = conf.getInitialSpeed();
        resp.maxSpeed = conf.getMaxSpeed();
        resp.levelParamConfLists = conf.getLevelParamConfViews();
        resp.totalHigTrap = userAct.getTotalHigTrap();
        resp.mustTrapMotorConf = conf.getMustTrapMotorConf();
        resp.remainDayTryTimes = Math.max(0, conf.getTryDayTimes() - userAct.getDailyTryTimes());
        resp.matchDurationSeconds = conf.getMatchSeconds();
        resp.fightDurationSeconds = conf.getFightSeconds();
        resp.dayTryTimes = conf.getTryDayTimes();
        resp.brs = TeamRacingService.instance.getRecentTs(conf.getId(), conf.getGroupId());
        //是否完成了新手引导教学
        UserNoviceGuidanceStatusData userData = NoviceGuidanceStatusService.instance.getUserNoviceGuidanceStatusDataByActType(user.getId(), conf.getBase().getType().id());
        resp.isFinishNoviceGuidance = userData != null && userData.getStatus() == 1;
        resp.personRankMinScore = conf.getPersonRankMinScore();
        resp.personalTeamRacingBroadcast = TeamRacingActivityManager.instance.getPersonalBroadcast(conf.getId(), 5);

        int curUserScoreRank = TeamRacingService.instance.getUserScoreRankNum(userAct, conf);
        resp.myUserScoreRankNum = curUserScoreRank;

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        return resp;
    }

    /**
     * 用户选择类型抽车
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCTrapTeamRacingMotor.Response trapTeamRacingMotor(RequestContext context, RPCTrapTeamRacingMotor.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());
        Assertion.isTrue(state.isMatch() || state.isFight(), RPCErrorType.ErrorTeamRacingFightEnd, "team racing user %d activity %d end", user.getId(),
                state.getActivityId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        UserTeamRacingAct userAct = TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());
        int times = request.count;
        if (request.trapType == CatchTypeEnum.MOJO.getId()) {
            Assertion.isTrue(userAct.getDailyMojoTrap() + times <= conf.getDailyGoldNum(), RPCErrorType.ErrorDataError, "team racing user %d trap times " +
                    "activity daily limit", user.getId());
        }

        RPCTrapTeamRacingMotor.Response resp = new RPCTrapTeamRacingMotor.Response();
        for (int i = 0; i < times; i++) {
            ViewTeamRacingTrapResp trapResp = trapMotorAction(request.trapType, user, conf, userAct);
            resp.trapResps.add(trapResp);
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        resp.teamRacingTrapTimes = userAct.getDailyMojoTrap();
        resp.brs = TeamRacingService.instance.getRecentTs(conf.getId(), conf.getGroupId());
        return resp;
    }

    public static ViewTeamRacingTrapResp trapMotorAction(int trapType, UserInfo user, TeamRacingActivityConf conf, UserTeamRacingAct userAct) {
        TeamRacingCatchConf catchConf = conf.getCatchConfs().get(trapType);
        ViewTeamRacingTrapResp trapOneReponseView = new ViewTeamRacingTrapResp();

        int dailyTrapCnt = 0;
        int totalTrapCnt = 0;
        int type = 1;


        switch (CatchTypeEnum.getCatchTypeById(catchConf.getTrapType())) {
            case NORMAL:
                dailyTrapCnt = userAct.getDailyLowTrap();
                totalTrapCnt = userAct.getTotalLowTrap();
                userAct.setTotalLowTrap(userAct.getTotalLowTrap() + 1);
                userAct.setDailyLowTrap(userAct.getDailyLowTrap() + 1);
                type = 1;
                break;
            case MOJO:
                dailyTrapCnt = userAct.getDailyMojoTrap();
                totalTrapCnt = userAct.getTotalMojoTrap();
                userAct.setTotalMojoTrap(userAct.getTotalMojoTrap() + 1);
                userAct.setDailyMojoTrap(userAct.getDailyMojoTrap() + 1);
                type = 2;
                break;
            case PACKAGE:
                dailyTrapCnt = userAct.getDailyHigTrap();
                totalTrapCnt = userAct.getTotalHigTrap();
                userAct.setTotalHigTrap(userAct.getTotalHigTrap() + 1);
                userAct.setDailyHigTrap(userAct.getDailyHigTrap() + 1);
                type = 3;
                break;
        }


        Reward cost = catchConf.getCost(dailyTrapCnt);
        RewardService.getInstance().pay(user, cost);

        int confId = catchConf.getTrapConfId(userAct.getUserId(), totalTrapCnt + 1);
        if (confId > 0) {
            int lvl = 0;
            if (userAct.getNeedForbiddenTimes() > 0 && !catchConf.getMustCatchTrapNums().contains(totalTrapCnt + 1)) {
                if (confId > conf.getMinSuperConfId()) {
                    confId = conf.getSuperRandFac().get();
                }

                userAct.setNeedForbiddenTimes(userAct.getNeedForbiddenTimes() + 1);
                if (userAct.getNeedForbiddenTimes() >= 10) {
                    userAct.setNeedForbiddenTimes(0);
                }
            }

            boolean isNewCar = false;
            if (!userAct.getAlreadyGetConfIds().contains(confId)) {
                isNewCar = true;
                userAct.getAlreadyGetConfIds().add(confId);
            }

            UserTeamRacingMotor userMotor = TeamRacingMotorService.instance.createMotor(user.getId(), conf, lvl, confId, false, isNewCar);
            trapOneReponseView.succRwds = userMotor.toView();
            if (SystemConfigService.instance.isDebugOpen() || userMotor.getColor() == conf.getMaxColor()) {
                ViewTicker ticker = new ViewTicker();
                ticker.type = GameEnums.TickerNoticeType.TeamRacingCatch.id();
                ticker.value1 = user.getName();
                if (user.hasAlliance()) {
                    WorldAlliance alli = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                    if (alli != null) {
                        ticker.value1 = "(" + alli.getShortName() + ")" + user.getName();
                    }
                }
                TickerNoticeService.instance.addToNoticeTail(ticker);
                //发送跨服广播
                TeamRacingService.instance.synBroadcastToGlobal(userMotor.getActivityId(), conf.getGroupId(), ConstantConfig.server_id, user.getName());
            }

            if (userMotor.getColor() == 3 && userAct.getNeedForbiddenTimes() == 0) {
                userAct.setNeedForbiddenTimes(1);
            }
            //记录车辆获得日志
            TeamRacingService.instance.addTrapMotorGetLog(userAct, userMotor, type, confId);
        } else {
            List<Reward> failRwds = catchConf.getFailReward();
            RewardService.getInstance().giveRewards(user, failRwds);
            trapOneReponseView.failRwds = failRwds;
        }

        TeamRacingService.instance.updateUserActivity(userAct);

        return trapOneReponseView;
    }

    /**
     * 用户切换赛车上线比赛
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCActiveTeamRacingMotor.Response activeMotor(RequestContext context, RPCActiveTeamRacingMotor.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        RPCActiveTeamRacingMotor.Response resp = new RPCActiveTeamRacingMotor.Response();

        UserTeamRacingMotor oldMotor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), state.getActivityId());
        Assertion.isTrue(oldMotor.getId() != request.id, RPCErrorType.ErrorDataError, "team racing user %d active motor error", user.getId());
        UserTeamRacingMotor newMotor = TeamRacingMotorService.instance.getOneMotorByUidActIdAndId(user.getId(), state.getActivityId(), request.id);
        Assertion.notNull(newMotor, RPCErrorType.ErrorDataError, "user %d activity team racing NEW MOTOR %d not exists", user.getId(), request.id);

        newMotor.setLevel(oldMotor.getLevel());
        newMotor.setXp(oldMotor.getXp());
        newMotor.setUsed(true);
        conf.changeMotor(newMotor);
        TeamRacingMotorService.instance.updateMotor(newMotor);

        oldMotor.setLevel(0);
        oldMotor.setXp(0);
        oldMotor.setUsed(false);
        conf.changeMotor(oldMotor);
        TeamRacingMotorService.instance.updateMotor(oldMotor);

        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

        LoggerService.debug("activeMotor has no team - synTeamInfoToMembers, uid:{}", user.getId());
        if (userAct.getTeamId() == 0) {
            List<TeamRacingJoinRequest> myReqs = TeamRacingService.instance.getApplyRequestListByUid(user.getId(), state.getActivityId());
            if (myReqs.size() > 0) {
                for (TeamRacingJoinRequest req : myReqs) {
                    reqChangeNotifyLeader(state, req.getTeamId());
                }
            }
        } else {
            if (oldMotor.getGrowOil() + oldMotor.getGrowSpeed() != newMotor.getGrowOil() + newMotor.getGrowSpeed()) {
                TeamRacingTeamInfo teamInfo = null;
                //同步成员赛车变化
                if (SystemConfigService.instance.getTeamRacingLoadCrossTeamOnAndOff()) {
                    WorldTeamLockManager.getInstance().lockTeam(userAct.getTeamId());

                    teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());
                    TeamRacingService.instance.refreshTeamTotalProp(state, teamInfo, 0l, 0l);
                } else {
                    teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());
                }
                LoggerService.debug("transferFormMotor has no team - synTeamInfoToMembers, uid:{}", user.getId());
                synTeamInfoToMembers(state, userAct, teamInfo, null, null, 0l);
            }
        }

        resp.list.add(oldMotor.toView());
        resp.list.add(newMotor.toView());
        return resp;
    }

    private void synTeamInfoToMembers(TeamRacingActivityState state, UserTeamRacingAct userAct, TeamRacingTeamInfo myTeamInfo,
                                      ViewTeamRacingTeam viewTeamRacingTeam, UserTeamRacingAct addUserAct, Long removeUid) {

        if (myTeamInfo != null) {
            ViewTeamRacingTeam teamView = TeamRacingService.instance.transferTeamInfoToView(state, myTeamInfo, addUserAct, removeUid);
            for (ViewTeamUserSimple userView : teamView.members) {
                if (userView.id != userAct.getUserId()) {
                    CommonResponse.getMessage(userView.id).getUpdate().teamRacingTeamOption = true;
                    CommonResponse.getMessage(userView.id).getUpdate().viewTeamRacingTeam = teamView;
                }
            }
        } else if (viewTeamRacingTeam != null) {
            for (ViewTeamUserSimple userView : viewTeamRacingTeam.members) {
                if (userView.id != userAct.getUserId()) {
                    CommonResponse.getMessage(userView.id).getUpdate().teamRacingTeamOption = true;
                    CommonResponse.getMessage(userView.id).getUpdate().viewTeamRacingTeam = viewTeamRacingTeam;
                }
            }
        } else {
            LoggerService.debug("team racing user {} has no team ", userAct.getUserId());
        }
    }

    /**
     * 分解赛车
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCDecomposeTeamRacingMotor.Response decomposeMotor(RequestContext context, RPCDecomposeTeamRacingMotor.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        MapNodeManager.getInstance().lockUser(user.getId());
        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        RPCDecomposeTeamRacingMotor.Response resp = new RPCDecomposeTeamRacingMotor.Response();
        List<Reward> rwds = Lists.newArrayList();
        List<UserTeamRacingMotor> motors = TeamRacingMotorService.instance.getMotorListByUidAndActid(user.getId(), state.getActivityId());
        for (UserTeamRacingMotor motor : motors) {
            if (request.ids.contains(motor.getId())) {
                Assertion.isFalse(motor.isUsed(), RPCErrorType.ErrorDataError, "user %d team racing motor %d is in use", user.getId(), motor.getId());
                TeamRacingColorConf cc = conf.getColorConf(motor.getConfId());
                rwds.add(cc.getRetItem());
                TeamRacingMotorService.instance.deleteMotor(motor);
                //记录日志
                TeamRacingService.instance.addTrapMotorDecomposeLog(state.getActivityId(), motor, 0, motor.getConfId());
            } else {
                resp.list.add(motor.toView());
            }
        }
        rwds = RewardUtil.combine(rwds);
        RewardService.getInstance().giveRewards(user, rwds);

        resp.rwds = rwds;
        resp.itemNum = conf.getExpItemNum(user.getId());
        return resp;
    }

    /**
     * 比赛开始前获取GameKey
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCQueryTeamRacingGameKey.Response queryTeamRacingGameKey(RequestContext context, RPCQueryTeamRacingGameKey.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);

        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
        userAct.setGameKey(UUID.randomUUID().toString());
        TeamRacingService.instance.updateUserActivity(userAct);

        RPCQueryTeamRacingGameKey.Response resp = new RPCQueryTeamRacingGameKey.Response();
        resp.gameKey = userAct.getGameKey();
        resp.tutorialGame = !userAct.isFinishTutorial();
        return resp;
    }

    /**
     * 执行比赛
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCDoTeamRacingGame.Response doFightWhenFight(RequestContext context, RPCDoTeamRacingGame.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        RPCDoTeamRacingGame.Response resp = new RPCDoTeamRacingGame.Response();
        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d is not userAct", user.getId());
        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();

        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        int curUserScoreRankNum = -1;
        if (state.isMatch()) {
            Assertion.isTrue(userAct.getDailyTryTimes() < actConf.getTryDayTimes(), RPCErrorType.ErrorDataError, "team racing user %d activity %d no try times",
                    user.getId(), state.getActivityId());

            userAct.setDailyTryTimes(userAct.getDailyTryTimes() + 1);
            TeamRacingService.instance.updateUserActivity(userAct);

            resp.remainDayTryTimes = Math.max(0, actConf.getTryDayTimes() - userAct.getDailyTryTimes());

        } else if (state.isFight()) {
            Assertion.isTrue(userAct.getFightNum() < actConf.getFightTimesLimit(), RPCErrorType.ErrorDataError, "team racing user %d state %d fight " +
                    "limit", user.getId(), state.getActivityId());
            Assertion.isTrue(request.score > 0, RPCErrorType.ErrorDataError, "team racing user %d MaxScore is 0", user.getId());

            //添加跑车同步锁
            WorldTeamLockManager.getInstance().lockTeam(userAct.getTeamId());

            TeamRacingService.instance.refreshAct(user);
            UserTeamRacingMotor userMotor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), state.getActivityId());


            // 服务器校验
            checkScore(request, user, userAct, userMotor, actConf, request.summary);

            //次数+1
            userAct.setFightNum(userAct.getFightNum() + 1);


            TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());


            //如果是赛车期,计算跨服积分部分
            boolean isNeedCalScoreR = false;
            if (state.isFight() && request.score > userAct.getMaxScore()) {
                userAct.setMaxScore(Math.max(userAct.getMaxScore(), request.score));
                TeamRacingService.instance.updateUserActivity(userAct);

                //2022.03.04 满足超过最小积分增加记录
                if (userAct.getMaxScore() > actConf.getPersonRankMinScore()) {
                    TeamRacingActivityManager.instance.refreshUserTeamRacingGlobalScoreToCross(user.getId(), userAct.getMaxScore(), userMotor);
                    curUserScoreRankNum = TeamRacingService.instance.getUserScoreRankNum(userAct, actConf);
                }


                Map<Long, UserTeamRacingAct> userActMap = TeamRacingService.instance.getUserActMapByTeamId(userAct.getTeamId(), state.getActivityId());
                Long teamScore = 0L;
                for (UserTeamRacingAct tmpUserAct : userActMap.values()) {
                    teamScore += tmpUserAct.getMaxScore();
                }
                teamInfo.setScore(teamScore);
                if (request.score > teamInfo.getMvpScore()) {
                    userAct.setMvp(1);
                    for (UserTeamRacingAct tmpUserAct : userActMap.values()) {
                        if (tmpUserAct.getMvp() == 1 && userAct.getUserId() != tmpUserAct.getUserId()) {
                            tmpUserAct.setMvp(0);
                            TeamRacingService.instance.updateUserActivity(tmpUserAct);
                        }
                    }
                    teamInfo.setMvpScore((int) request.score);
                    TeamRacingService.instance.updateTeam(teamInfo);
                }


                //向跨服同步数据
                TeamRacingActivityManager.instance.refreshGlobalScoreToCross(userAct.getUserId());

                isNeedCalScoreR = true;

                //增加记录战斗期最好时期的车等级和品质
                UserTeamRacingMotor motor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), state.getActivityId());
                userAct.setMotorLevelWhenFight(motor.getLevel());
                userAct.setMotorColorWhenFight(motor.getColor());
            } else if (userAct.getMaxScore() > actConf.getPersonRankMinScore()) {
                //分值超过了记录个人分数基数时需要获取下排名名次
                curUserScoreRankNum = TeamRacingService.instance.getUserScoreRankNum(userAct, actConf);
            }
            userAct.setFinishTutorial(true);

            //第一次战斗时将用户数据的匹配状态数据存下来
            if (userAct.getIsRecordUsedMotor() == 0) {
                userAct.setUsedMotorColor(userMotor.getColor());
                userAct.setUsedMotorLevel(userMotor.getLevel());
                userAct.setIsRecordUsedMotor(1);
            }

            //设置本次战斗的gameKey为空
            userAct.setGameKey("");
            TeamRacingService.instance.updateUserActivity(userAct);

            //服务器战斗记录数据打点
            TeamRacingService.instance.addFightLog(userAct, state, request.score, userMotor);

            //记录玩家跑车的积分获取记录,业务用
            TeamRacingService.instance.recoredScoreLog(userAct, (int) request.score);

            resp.team = TeamRacingService.instance.transferTeamInfoToView(state, teamInfo, null, 0L);
            for (ViewTeamUserSimple u : resp.team.members) {
                if (u.id != userAct.getUserId()) {
                    CommonResponse.getMessage(u.id).getUpdate().teamRacingTeamOption = true;
                    CommonResponse.getMessage(u.id).getUpdate().viewTeamRacingTeam = resp.team;
                }
            }

            if (isNeedCalScoreR) {
                resp.teamScoreRwds = TeamRacingService.instance.getTeamScoreRwdsView(userAct, actConf);
            }

            resp.curUserScoreRankNum = curUserScoreRankNum;
            resp.curFightNum = userAct.getFightNum();
            resp.curUserMaxScore = userAct.getMaxScore() >= actConf.getPersonRankMinScore() ? userAct.getMaxScore() : -1;
        } else {
            Assertion.isTrue(false, RPCErrorType.ErrorTeamRacingFightEnd, "user %d still fight but fight is finished...", user.getId());
            LoggerService.debug("team racing now is show time ,cannot fight any more .................................................................");
        }

        return resp;
    }

    private void checkScore(RPCDoTeamRacingGame.Request request, UserInfo user, UserTeamRacingAct userAct, UserTeamRacingMotor userMotor,
                            TeamRacingActivityConf actConf, String summary) {

        checkLvlScore(request.score, user.getId(), userMotor, actConf);


        LoggerService.debug("Client upload user:{}, gameKey:{}", user.getName(), request.gameKey);
        Assertion.isTrue(userAct.useSameKey(request.gameKey), RPCErrorType.ErrorDataError, "user %d game key %s, client game key %s", user.getId(), userAct.getGameKey(), request.gameKey);
        String clientSum = request.summary;
        String clientCheckSum = request.checksum;
        String serverCheckSum = Hashing.sha256().hashString(clientSum, StandardCharsets.UTF_8).toString();
        LoggerService.debug("Client upload user:{}, summary:{}", user.getName(), request.summary);
        LoggerService.debug("Client upload user:{}, gamekey:{}, checkSum:{}, serverCheckSum:{}", user.getName(), request.gameKey, request.checksum, serverCheckSum);
        Assertion.isTrue(serverCheckSum.equals(clientCheckSum), RPCErrorType.ErrorDataError, "user %d checksum error! clieck_sum=%s, client_check_sum=%s, " +
                        "server_check_sum=%s", user.getId(), clientSum, clientCheckSum,
                serverCheckSum);
        TeamRacingFightObj trfo = JSON.parseObject(clientSum, TeamRacingFightObj.class);

        //后端校验客户端参数的实时算法
        checkScoreInvalid(userAct.getUserId(), actConf, userMotor, trfo, request.score, summary);

        double serverScore = 0d;

        //枪伤害=当前车等级取出对应的车等级配置对象--->技能数据 --->根据技能id和lvl拿到技能数据--->根据车辆品质拿到对应参数1/2/3/4里面的第一个值
        int skillDamageValue = 1;
        TeamRacingCarLvlConf carLvlConf = actConf.getCarLvlParamMap().get(userMotor.getLevel());

        int skillSize = carLvlConf.getSkillLevels().size();

        for (int i = 0; i < skillSize; i += 2) {
            int skillId = carLvlConf.getSkillLevels().get(i);
            int skillLv = carLvlConf.getSkillLevels().get(i + 1);

            //此处策划确认可以写死Id
            if (skillId == 335740930) {
                continue;
            }

            TeamRacingCarSkillConf carSkillConf = actConf.getCarSkillMap().get(String.format("%s-%s", skillId, ConfUtil.getDataLevel(skillLv)));
            if (carSkillConf == null) {
                LoggerService.error("Client upload skillConf is null:CONFiD:{}", String.format("%s-%s", skillId, skillLv));
            } else {
                switch (userMotor.getColor()) {
                    case 0:
                        if (carSkillConf.getValue1() == null) {
                            LoggerService.error("Client upload skillConf value1 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue1().size() > 0) {
                            skillDamageValue = carSkillConf.getValue1().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value1 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    case 1:
                        if (carSkillConf.getValue2() == null) {
                            LoggerService.error("Client upload skillConf value2 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue2().size() > 0) {
                            skillDamageValue = carSkillConf.getValue2().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value2 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    case 2:
                        if (carSkillConf.getValue3() == null) {
                            LoggerService.error("Client upload skillConf value3 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue3().size() > 0) {
                            skillDamageValue = carSkillConf.getValue3().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value3 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    case 3:
                        if (carSkillConf.getValue4() == null) {
                            LoggerService.error("Client upload skillConf value4 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue4().size() > 0) {
                            skillDamageValue = carSkillConf.getValue4().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value4 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    default:
                        LoggerService.debug("Client upload skillConf enter default");
                        break;

                }
            }

            float distanceToScore = actConf.getStageParamMap().get("distanceToScore");
            float littleZombieCoin = actConf.getStageParamMap().get("littleZombieCoin");
            float zombieTeamCoin = actConf.getStageParamMap().get("zombieTeamCoin");
            float bigZombieCoin = actConf.getStageParamMap().get("bigZombieCoin");
            float goldZombieCoin = actConf.getStageParamMap().get("goldZombieCoin");
            float coinToScore = actConf.getStageParamMap().get("coinToScore");

            /*distanceToScore*dis+（k_zc*littleZombieCoin+k_bbc*zombieTeamCoin+k_bc*bigZombieCoin+(k_gt*枪伤害)/goldZombieCoin+cc）*coinToScore
            枪伤害=当前车等级取出对应的车等级配置对象--->技能数据 --->根据技能id和lvl拿到技能数据--->根据车辆品质拿到对应参数1/2/3/4里面的第一个值*/
            serverScore += distanceToScore * trfo.getDis() + (trfo.getK_zc() * littleZombieCoin + trfo.getK_bbc() * zombieTeamCoin + trfo.getK_bc() * bigZombieCoin
                    + (trfo.getK_gt() * skillDamageValue) / goldZombieCoin + trfo.getCc()) * coinToScore;
        }

        long serverScoreLong = (long) serverScore;

        Assertion.isTrue(request.score <= serverScoreLong + SystemConfigService.instance.getTeamRacingLoadFaultTolerant(), RPCErrorType.ErrorDataError, "team racing server " +
                        "check score user %d game key %s max " +
                        "score error,serverScore %f, clientScore:%d, D-value(c-s):%f,clientGoldNum:%d,clientBossGoldNum:%d",
                user.getId(), request.gameKey, serverScore, request.score, request.score - serverScore, trfo.getGd(), trfo.getB_gd());
    }

    private void checkLvlScore(long score, long uid, UserTeamRacingMotor userMotor, TeamRacingActivityConf activityConf) {
        if (userMotor == null) {
            LoggerService.debug("team racing server error 4.1 check lvl score not found motor");
            return;
        }

        if (activityConf == null) {
            LoggerService.debug("team racing server error 4.2 check lvl score not found actconf");
            return;
        }

        TeamRacingCarLvlScoreConf scoreConf = ConfigManager.getInstance().getCarLvlScoreParamMap().get(userMotor.getLevel());
        if (scoreConf == null) {
            LoggerService.debug("team racing server error 4.3 check lvl score not found score conf");
            return;
        }

        Assertion.isTrue(score < scoreConf.getMaxScore(), RPCErrorType.ErrorFrequentOperation, "team racing server error 4.4 check lvl score ,the score is wrong:uid:%d,clientScore:%d, lvl:%d," +
                        "confScore:%d",
                uid,
                score,
                scoreConf.getLvl(),
                scoreConf.getMaxScore());

    }

    private void checkScoreInvalid(long userId, TeamRacingActivityConf actConf, UserTeamRacingMotor motor, TeamRacingFightObj trfo, long score,
                                   String summary) {

        double clientMoveDistance = trfo.getDis();
        double clientKillZombieNum = trfo.getK_zc();
        List<Double> clientKillBossNumList = trfo.getK_bcd();
        double clientKillBossBallNum = trfo.getK_bbc();
        double clientKillBossNum = trfo.getK_bc();

        double clientHitCoinCount = trfo.getCc();
        double clientHitGoldZombileTime = trfo.getK_gt();

        double userMotorOil = motor.getOil();
        double oilCostConf = actConf.getOilCost();

        TeamRacingColorConf carColorConf = actConf.getColorConf(motor.getConfId());

        TeamRacingCarLvlConf carLvlConf = actConf.getCarLvlParamMap().get(motor.getLevel());

        double n2CDConf = actConf.getStageParamMap().get("N2CD");
        List<Integer> carSkilIdLvConfs = carLvlConf.getSkillLevels();
        int carSkilIdLvConfsSize = carSkilIdLvConfs.size();
        for (int i = 0; i < carSkilIdLvConfsSize; i += 2) {
            if (carSkilIdLvConfs.get(0) == 335740930) {
                TeamRacingCarSkillConf carSkillConf = actConf.getCarSkillMap().get(String.format("%s-%s", carSkilIdLvConfs.get(0),
                        ConfUtil.getDataLevel(carSkilIdLvConfs.get(1))));
                if (carColorConf.getColor() == 2) {
                    n2CDConf = carSkillConf.getValue3().get(1);
                } else if (carColorConf.getColor() == 3) {
                    n2CDConf = carSkillConf.getValue4().get(1);
                }
            }
        }

        //行驶时间
        //1.1行驶时间=油量/oilCost，
        double userRunningSeconds = userMotorOil / oilCostConf;

        double n2DurationConf = actConf.getStageParamMap().get("N2Duration");
        //氮气使用次数
        //氮气使用次数=roundup(行驶时间/氮气CD，0)
        double userRoundUp = userRunningSeconds / (n2DurationConf + n2CDConf) + 1;
        //不够1次按照1处理
        if (userRoundUp < 1) {
            userRoundUp = 1;
        }
        //没有氮气技能则将氮气次数置0
        boolean isHaveN2 = carColorConf.getColor() >= 2;
        if (!isHaveN2) {
            userRoundUp = 0;
        }

        //**************************************检查行驶距离不能高于后端最大距离************************
        checkClientMoveDistance(userId, actConf, clientMoveDistance, userRunningSeconds, n2DurationConf, userRoundUp);

        double defaultZoneDistanceConf = actConf.getStageParamMap().get("defaultZoneDistance");

        //boss关数值
        double zoneMarginConf = actConf.getStageParamMap().get("zoneMargin");
        int userClientBossOffNum = 0;
        //如果客户端距离跑过了第一关距离
        if (clientMoveDistance > defaultZoneDistanceConf) {
            userClientBossOffNum = 1 + (int) Math.floor((clientMoveDistance - defaultZoneDistanceConf) / zoneMarginConf);
        }
        //***************************************检查最大boss死亡战斗数不能超过后端最强战力下的战斗数************
        checkBossAndBallDamage(userId, actConf, motor, clientMoveDistance, clientKillBossNumList, clientKillBossBallNum, clientKillBossNum, clientHitGoldZombileTime, defaultZoneDistanceConf, userClientBossOffNum);

        //****************************************检查每一关战斗干掉的boss和金币怪不能超过后端所有的,以及每一层的数目*******
        ckeckClientLvls(userId, trfo, clientKillZombieNum, clientHitCoinCount, defaultZoneDistanceConf, zoneMarginConf, clientMoveDistance);
    }

    private void checkClientMoveDistance(long userId, TeamRacingActivityConf actConf, double clientMoveDistance, double userRunningSeconds,
                                         double n2DurationConf, double userRoundUp) {
        //行驶距离=（行驶时间-氮气使用次数*N2Duration）*speed_default+氮气使用次数*5*N2MaxSpeed
        double serverMoveDistance = (userRunningSeconds - userRoundUp * n2DurationConf) * actConf.getStageParamMap().get("speed_default")
                + userRoundUp * n2DurationConf * actConf.getStageParamMap().get("N2MaxSpeed");
        LoggerService.debug("team racing server check user {} serverMoveDistance:{}, clientMoveDistance:{}", userId, serverMoveDistance, clientMoveDistance);
        if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
            Assertion.isTrue(clientMoveDistance <= serverMoveDistance + (ConstantConfig.is_allow_gm_api ? 100 : 300), RPCErrorType.ErrorDataError,
                    "user %d move distance error,server  %f, client :%f", userId, serverMoveDistance, clientMoveDistance);
        }
    }

    private void checkBossAndBallDamage(long userId, TeamRacingActivityConf actConf, UserTeamRacingMotor motor,
                                        double clientMoveDistance, List<Double> clientKillBossNumList,
                                        double clientKillBossBallNum, double clientKillBossNum, double clientHitGoldZombileTime,
                                        double defaultZoneDistanceConf, int userClientBossOffNum) {
        //此处检查没有跑完第一关
        if (userClientBossOffNum == 0) {
            if (clientKillBossNumList != null && clientKillBossNumList.size() > 1) {
                LoggerService.debug("team racing server error 2 user {} has wrong data zombie boss ball data", userId);
            }
            if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
                Assertion.isTrue(clientKillBossNumList == null || clientKillBossNumList.size() <= 1, RPCErrorType.ErrorDataError,
                        "user %d has wrong data zombie boss ball data", userId);
            }

        } else {
            //下面为跑完第一关(轮)情况检查
            double ballCDConf = actConf.getStageParamMap().get("zombieTeamCD");
            double ballHpConf = actConf.getStageParamMap().get("zombieTeamHp");
            double bossCDConf = actConf.getStageParamMap().get("bigZombieCD");
            double bossHpConf = actConf.getStageParamMap().get("bigZombieHp");
            if (clientMoveDistance >= defaultZoneDistanceConf) {

                //击杀金币怪时间=9*BOSS关数(策划要求乘以9)(11.01 改成乘以10了)
                double killCoinMosterTime = 10 * userClientBossOffNum;
                LoggerService.debug("team racing server user {} killCoinMosterTime:{}, hitGoldZombileTime:{}", userId, killCoinMosterTime, clientHitGoldZombileTime);
                if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
                    Assertion.isTrue(clientHitGoldZombileTime <= killCoinMosterTime, RPCErrorType.ErrorDataError, " user %d " +
                            "hitGoldZombileTime error, server %f, client " +
                            ":%f, killCoinMosterTime:%f", userId, killCoinMosterTime, clientHitGoldZombileTime, killCoinMosterTime);
                }
                //获取用户车辆的杀戮值
                double userMotorKillValue = getMotorKillValue(actConf, motor);
                //击破尸球数=MIN(zombieTeamCD*上阵赛车机枪伤害/zombieTeamHp,关卡1尸球数)+MIN(zombieTeamCD*上阵赛车机枪伤害/zombieTeamHp,关卡2尸球数)+...+MIN(zombieTeamCD*上阵赛车机枪伤害/zombieTeamHp,关卡N尸球数)
                double serverKillBallNumAll = 0;

                double ballOrBossBaseNum = actConf.getStageParamMap().get("zombieCount");//尸球/弱点第一次数量，后边每次+1
                for (int i = 0; i < userClientBossOffNum; i++) {
                    double thisGateClientKillBallNum = ballOrBossBaseNum + i;
                    double userCanKillBossBallNum = ballCDConf * userMotorKillValue / ballHpConf;
                    double eachGateServerKillBallNum = Math.min(userCanKillBossBallNum, thisGateClientKillBallNum);
                    serverKillBallNumAll += eachGateServerKillBallNum;
                }

                if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
                    Assertion.isTrue(clientKillBossBallNum <= serverKillBallNumAll, RPCErrorType.ErrorDataError, "user %d killBossBallCount error, server %f, client :%f", userId, serverKillBallNumAll, clientKillBossBallNum);
                }


                //击破弱点数=MIN(bigZombieCD*上阵赛车机枪伤害/zombieTeamHp,关卡1弱点数)+MIN(bigZombieCD*上阵赛车机枪伤害/zombieTeamHp,关卡2弱点数)+...+MIN(bigZombieCD*上阵赛车机枪伤害/zombieTeamHp,关卡N弱点数)
                //N=BOSS关数
                double serverKillBossNum = 0;
                for (int i = 0; i < userClientBossOffNum; i++) {
                    double eachGateKillBossNum = ballOrBossBaseNum + (i > 1 ? 1 : 0);
                    double serverGateKillBossNum = bossCDConf * userMotorKillValue / bossHpConf;
                    serverKillBossNum += Math.min(serverGateKillBossNum, eachGateKillBossNum);
                }

                if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
                    Assertion.isTrue(clientKillBossNum <= serverKillBossNum, RPCErrorType.ErrorDataError, "user %d killBossCount error, server %f, client :%f "
                            , userId, serverKillBossNum, clientKillBossNum);
                }
                //尸球伤害

                double bossBallTotalCount = 0d;
                double serverBallAllDamage = 0d;
                //服务端尸球个数,从第二关开始每关+1
                //丧尸球=ZombieBossBall?
                double bossWeakBaseNum = 3;
                for (int i = 0; i < userClientBossOffNum; i++) {
                    bossBallTotalCount += bossWeakBaseNum + i;
                }
                //2.耐久验证
                //尸球伤害=(关卡1尸球数+关卡2尸球数+...+关卡N尸球数-击破尸球数)*zombieTeamDamage
                double ballDamageConf = actConf.getStageParamMap().get("zombieTeamDamage");
                serverBallAllDamage = (bossBallTotalCount - clientKillBossBallNum) * ballDamageConf;

                //弱点=zombieBoss
                int serverDamageByBossNum = 0;
                //弱点伤害=(if(MIN(zombieTeamCD*上阵赛车机枪伤害/zombieTeamHp,关卡1尸球数)<关卡1尸球数,1,0)+if(MIN(zombieTeamCD*上阵赛车机枪伤害/zombieTeamHp,关卡2尸球数)<关卡2尸球数,1,0)+...+if(MIN(zombieTeamCD*上阵赛车机枪伤害/zombieTeamHp,关卡N尸球数)<关卡N尸球数,1,0))*bigZombieDamage
                //如果(弱点伤害+尸球伤害)-耐久>99，则认为玩家是有作弊
                double bossDamageConf = actConf.getStageParamMap().get("bigZombieDamage");
                if (clientKillBossNumList.size() > 0) {
                    for (int i = 0; i < userClientBossOffNum; i++) {
                        double bossMaxNumThisRoundNum = bossWeakBaseNum + (i > 1 ? 1 : 0);
                        //服务器使用伤害值算出来的打破弱点球的最多个数
                        double serverBossNumThisRoundNum = Math.floor(bossCDConf * userMotorKillValue / bossHpConf);
                        //数目变化为33444444444......
                        double clientBossNumThisRound = clientKillBossNumList.get(i);
                        double bossDamageMinNum = Math.min(clientBossNumThisRound, serverBossNumThisRoundNum);
                        if (bossDamageMinNum < bossMaxNumThisRoundNum) {
                            serverDamageByBossNum += 1;
                        }
                    }

                    double serverBossDamageAll = serverDamageByBossNum * bossDamageConf;

                    double compareValue = serverBossDamageAll + serverBallAllDamage - motor.getSpeed();

                    if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
                        Assertion.isTrue(compareValue <= 99, RPCErrorType.ErrorDataError, "user %d nai jiu error, ",
                                userId);
                    }

                } else {
                    LoggerService.debug("team racing server user {} no kill boss", userId);
                }

            }
        }
    }

    private void ckeckClientLvls(long userId, TeamRacingFightObj trfo, double clientKillZombieNum, double clientHitCoinCount,
                                 double defaultZoneDistanceConf,
                                 double zoneMarginConf, double clientMoveDistance) {
        List<Integer> enterGates = trfo.getLvls();
        double serverTotalZombieNum = 0;
        double serverTotalCoinZombile = 0;
        int enterGatesSize = enterGates.size();
        for (int i = 0; i < enterGatesSize; i++) {
            int lv = enterGates.get(i);
            TeamRacingMapConf mapConf = ConfigManager.getInstance().getTeamRacingMapConfMap().get(lv);
            if (mapConf == null) {
                LoggerService.debug("team racing server error 3.1 user {} game lv :{} no value", userId, lv);
            }
            if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
                Assertion.isTrue(mapConf != null, RPCErrorType.ErrorDataError, "user %d game lv :%d no value", userId, lv);
            }
            serverTotalZombieNum += mapConf.getZombieNum();
            serverTotalCoinZombile += mapConf.getScoreNum();
        }

        if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
            Assertion.isTrue(clientKillZombieNum <= serverTotalZombieNum, RPCErrorType.ErrorDataError, "team racing serveruser %d game totalZombieNum:%f error, client upload:%f", userId,
                    serverTotalZombieNum, clientKillZombieNum);
        }

        if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
            Assertion.isTrue(clientHitCoinCount <= serverTotalCoinZombile, RPCErrorType.ErrorDataError, "team racing server user %d game totalCoinZombile:%f " +
                            "error, client upload:%f", userId,
                    serverTotalCoinZombile, clientHitCoinCount);
        }

        int bossRoundMax = 20;
        double[] zoneDistanceArray = new double[bossRoundMax];
        int[] zoneCountArray = new int[bossRoundMax];
        int[] zoneIndexRangeArray = new int[bossRoundMax];
        for (int i = 0; i < bossRoundMax; ++i) {
            zoneDistanceArray[i] = i == 0 ? defaultZoneDistanceConf : zoneMarginConf;
            zoneCountArray[i] = (int) (zoneDistanceArray[i] / 200) + 1;
            zoneIndexRangeArray[i] = i <= 2 ? 10 + i * 10 : 30;
        }

        int clientGateNum = enterGates.size();      //客户端上传关卡数
        int serverGateNum = 0;
        double leftDistance = clientMoveDistance;
        int roundIndex = 0;
        int gateIndex = 0;
        while (leftDistance > 0) {
            double distance = zoneDistanceArray[roundIndex];
            serverGateNum += zoneCountArray[roundIndex];

            leftDistance -= distance;
            roundIndex = roundIndex + 1;

            for (int j = gateIndex; j < gateIndex + zoneCountArray[roundIndex]; j++) {
                if (j >= enterGates.size()) {
                    break;
                }
                if (enterGates.get(j) > zoneIndexRangeArray[roundIndex]) {
                    LoggerService.debug("team racing server error 3.4 user {} game zone index range error value :{} , index :{}", userId, enterGates.get(j), j);
                }
                if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
                    Assertion.isTrue(enterGates.get(j) <= zoneIndexRangeArray[roundIndex], RPCErrorType.ErrorDataError,
                            "team racing server user %d game zone index range error value :%d , index :%d"
                            , userId, enterGates.get(j), j);
                }
            }
            gateIndex += zoneCountArray[roundIndex];
        }

        if (SystemConfigService.instance.getTeamRacingCheckScoreONOFF()) {
            Assertion.isTrue(clientGateNum <= serverGateNum, RPCErrorType.ErrorDataError, "team racing server user %d game zone count error server count :%d , " +
                    "client upload:%d", userId, serverGateNum, clientGateNum);
        }
    }

    private double getMotorKillValue(TeamRacingActivityConf actConf, UserTeamRacingMotor userMotor) {
        int skillDamageValue = 1;
        TeamRacingCarLvlConf carLvlConf = actConf.getCarLvlParamMap().get(userMotor.getLevel());

        int skillSize = carLvlConf.getSkillLevels().size();

        for (int i = 0; i < skillSize; i += 2) {
            int skillId = carLvlConf.getSkillLevels().get(i);
            int skillLv = carLvlConf.getSkillLevels().get(i + 1);

            //此处策划确认可以写死Id
            if (skillId == 335740930) {
                continue;
            }

            TeamRacingCarSkillConf carSkillConf = actConf.getCarSkillMap().get(String.format("%s-%s", skillId, ConfUtil.getDataLevel(skillLv)));
            if (carSkillConf == null) {
                LoggerService.error("Client upload skillConf is null:CONFiD:{}", String.format("%s-%s", skillId, skillLv));
            } else {
                switch (userMotor.getColor()) {
                    case 0:
                        if (carSkillConf.getValue1() == null) {
                            LoggerService.error("Client upload skillConf value1 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue1().size() > 0) {
                            skillDamageValue = carSkillConf.getValue1().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value1 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    case 1:
                        if (carSkillConf.getValue2() == null) {
                            LoggerService.error("Client upload skillConf value2 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue2().size() > 0) {
                            skillDamageValue = carSkillConf.getValue2().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value2 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    case 2:
                        if (carSkillConf.getValue3() == null) {
                            LoggerService.error("Client upload skillConf value3 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue3().size() > 0) {
                            skillDamageValue = carSkillConf.getValue3().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value3 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    case 3:
                        if (carSkillConf.getValue4() == null) {
                            LoggerService.error("Client upload skillConf value4 is null:CONFiD:{}", carSkillConf.getGid());
                        } else if (carSkillConf.getValue4().size() > 0) {
                            skillDamageValue = carSkillConf.getValue4().get(0);
                        } else {
                            LoggerService.error("Client upload skillConf value4 size is 0, confId:{}", carSkillConf.getGid());
                        }
                        break;
                    default:
                        LoggerService.debug("Client upload skillConf enter default");
                        break;

                }
            }

        }

        return skillDamageValue;

    }


    @RPCMethodAnnotation
    public RPCTeamRacingOption.Response teamRacingTeamOption(RequestContext context, RPCTeamRacingOption.Request request) {
        RPCTeamRacingOption.Response resp = new RPCTeamRacingOption.Response();

        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "team racing user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "team racing user %d activity team racing not exists", user.getId());


        switch (OptionEnum.getEnumByV(request.opType)) {
            case CREATE_TEAM: {
                this.lockTeamLeader(OptionEnum.CREATE_TEAM, user.getId());

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());

                Assertion.isTrue(userAct.getTeamId() == 0, RPCErrorType.ErrorDataError, "team racing user %d already have team", user.getId());
                Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");

                String name = request.value1.trim();
                checkTeamName(user, name);

                TeamRacingTeamInfo tmpTeamInfo = TeamRacingService.instance.getTeamInfoByName(name, state.getActivityId());

                Assertion.isTrue(tmpTeamInfo == null, RPCErrorType.ErrorTeamNameExists, "team racing name exists %s", name);

                TeamRacingTeamInfo teamInfo = new TeamRacingTeamInfo();
                teamInfo.setName(name);
                teamInfo.setLanguage(user.getLanguage());

                //设置为队长
                userAct.setTeamRank(1);
                teamInfo.setActivityId(state.getActivityId());

                teamInfo.setMemberNum(1);
                if (user.hasAlliance()) {
                    AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
                    String alliShortName = "";
                    if (allianceInfo == null) {
                        LoggerService.debug("team racing not find user {} alliance {}", user.getId(), user.getAllianceId());
                    } else {
                        alliShortName = allianceInfo.getShortName();
                    }
                    teamInfo.setAlliId(user.getAllianceId());
                    teamInfo.setShortName(alliShortName);
                }
                teamInfo.setUpdateTime(Time.nowLong());
                TeamRacingService.instance.setTotolTeamPropWhenCreate(userAct, state, teamInfo);
                TeamRacingService.instance.createTeam(teamInfo);

                userAct.setTeamId(teamInfo.getId());

                TeamRacingService.instance.updateUserActivity(userAct);


                RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), conf.getCreateTeamMojo());

                TeamRacingService.instance.refreshHangUpTeam(state, true, user.getId());

                List<TeamRacingJoinRequest> myReqs = TeamRacingService.instance.getApplyRequestListByUid(user.getId(), state.getActivityId());
                for (TeamRacingJoinRequest req : myReqs) {
                    TeamRacingService.instance.deleteRequest(req);
                }

                TeamRacingTeamInfo myTeamInfo = teamInfo;

                resp.team = TeamRacingService.instance.transferTeamInfoToView(state, myTeamInfo, userAct, 0l);
            }
            break;
            case APPLY_TEAM: {
                String teamId = request.value1;
                long teamLongId = Long.parseLong(teamId);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);
                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());
                Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");


                Map<Long, UserTeamRacingAct> userActMap = TeamRacingService.instance.getUserActMapByTeamId(teamLongId, state.getActivityId());

                Assertion.isTrue(userActMap.size() < conf.getTeamMemberNum(), RPCErrorType.ErrorTeamRacingTeamFull, "user %d apply team racing" +
                        "team %d is full", user.getId(), teamLongId);
                UserTeamRacingAct leader = TeamRacingService.instance.findTeamLeader(state, userActMap);
                Assertion.notNull(leader, RPCErrorType.ErrorDataError, "team racing team has no leader");

                LoggerService.debug("team racing leader teamId is {}", leader.getTeamId());

                int applyNum = TeamRacingService.instance.getTeamApplyNum(user.getId(), state.getActivityId());
                Assertion.isTrue(applyNum < conf.getApplyTeamNum(), RPCErrorType.ErrorTeamRacingApplyReq, "team racing user %d apply req max", user.getId());

                TeamRacingTeamInfo applyTeamInfo = TeamRacingService.instance.getTeamInfoByTid(teamLongId, state.getActivityId());
                Assertion.isTrue(applyTeamInfo != null, RPCErrorType.ErrorDataError, "team racing team apply %d no exists", teamId);

                UserTeamRacingMotor motor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), state.getActivityId());
                Assertion.isTrue(motor != null && motor.getColor() >= applyTeamInfo.getLimitColor() && motor.getLevel() >= applyTeamInfo.getLimitLv(),
                        RPCErrorType.ErrorTeamRacingLimitChange, "team racing user {} motor {} cannot apply this team:{}", user.getId(), motor != null ? motor.getId() : "motor " +
                                "no exist",
                        teamId);


                boolean reqFlag = TeamRacingService.instance.getTeamApplyFlayByUidAndTid(userAct.getUserId(), state.getActivityId(), leader.getTeamId());
                Assertion.isTrue(reqFlag, RPCErrorType.ErrorDataError, "team racing user %d already apply join team %s", user.getId(), teamId);

                TeamRacingJoinRequest req = new TeamRacingJoinRequest();
                req.setTeamId(teamLongId);
                req.setUserId(user.getId());
                req.setActivityId(state.getActivityId());
                TeamRacingService.instance.createApplyRequest(req);


                CommonResponse.getMessage(leader.getUserId()).getUpdate().applyMyTeamUsers = TeamRacingService.instance.getApplyRequestByTidActId(state,
                        applyTeamInfo, 0L);
                //此处可能需要随时添加数据
                resp.applyTeamList = TeamRacingService.instance.getApplyViewTeamListByMyUid(state, user.getId());
            }
            break;
            case DEL_APPLY: {
                String teamId = request.value1;
                long teamLongId = Long.parseLong(teamId);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());

                TeamRacingTeamInfo applyTeamInfo = TeamRacingService.instance.getTeamInfoByTid(teamLongId, state.getActivityId());

                Assertion.isTrue(applyTeamInfo != null, RPCErrorType.ErrorDataError, "team racing team del %d no exists", teamLongId);
                TeamRacingJoinRequest myReq = TeamRacingService.instance.getApplyReqByTidAndUid(teamLongId, user.getId(), state.getActivityId());

                TeamRacingService.instance.deleteRequest(myReq);

                UserTeamRacingAct leader = TeamRacingService.instance.getLeaderByTid(teamLongId);

                Assertion.isTrue(leader != null, RPCErrorType.ErrorDataError, "Team racing team %d has no leader", teamLongId);

                CommonResponse.getMessage(leader.getUserId()).getUpdate().applyMyTeamUsers = TeamRacingService.instance.getApplyRequestByTidActId(state,
                        applyTeamInfo, user.getId());
                //此处可能需要从数据库拿出来数据后进行删除
                resp.applyTeamList = TeamRacingService.instance.getApplyViewTeamListByMyUid(state, user.getId());
            }
            break;
            case ALLOW_APPLY: {
                long reqUserId = Long.parseLong(request.value1);
                long teamLongId = Long.parseLong(request.value2);
                lockTeamLeader(OptionEnum.ALLOW_APPLY, reqUserId);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());

                Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");

                UserTeamRacingAct reqUserAct = TeamRacingService.instance.getUserActByUid(reqUserId);

                Assertion.isTrue(reqUserAct != null && reqUserAct.getTeamId() == 0, RPCErrorType.ErrorTeamRacingAddedOther, "team racing user %d has already has team : %d",
                        userAct.getUserId(), userAct.getTeamId());

                TeamRacingTeamInfo myTeamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
                Assertion.isTrue(myTeamInfo != null, RPCErrorType.ErrorDataError, "team racing user %d no team : %d",
                        userAct.getUserId(), userAct.getTeamId());

                TeamRacingJoinRequest req = TeamRacingService.instance.getApplyReqByTidAndUid(userAct.getTeamId(), reqUserId, state.getActivityId());
                if (TeamRacingService.instance.getTeamApplyNum(userAct.getTeamId(), state.getActivityId()) == conf.getTeamMemberNum()) {
                    syncErr(user.getId());
                } else {
                    Assertion.isTrue(TeamRacingService.instance.isTeamLeader(state, userAct), RPCErrorType.ErrorDataError, "team has no leader");
                    Assertion.isTrue(req != null, RPCErrorType.ErrorTeamRacingAddedOther, "team racing req not exists, uid:{}", user.getId());
                    if (req == null) {
                        // 申请已被删除,什么都不用处理
                        LoggerService.debug("team racing req {} {} not exists", userAct.getTeamId(), reqUserId);
                    } else {
                        if (reqUserAct.getTeamId() != 0) {
                            // 玩家已经已被删除,什么都不用处理
                            TeamRacingService.instance.deleteRequest(req);
                            LoggerService.debug("team racing req {} {} joined other team", req.getTeamId(), reqUserId);
                        } else {
                            reqUserAct.setTeamId(userAct.getTeamId());
                            reqUserAct.setTeamRank(0);
                            TeamRacingService.instance.updateUserActivity(reqUserAct);

                            //本操作仅为了同步删除缓存里面的数据
                            TeamRacingService.instance.deleteRequest(req);
                            //直接操作
                            List<TeamRacingJoinRequest> myReqs = TeamRacingService.instance.getApplyRequestListByUid(reqUserAct.getUserId(), state.getActivityId());
                            for (TeamRacingJoinRequest tmpReq : myReqs) {
                                long teamId = tmpReq.getTeamId();
                                TeamRacingService.instance.deleteRequest(tmpReq);
                                reqChangeNotifyLeader(state, teamId);
                            }

                            TeamRacingService.instance.refreshHangUpTeam(state, true, reqUserId);
                            TeamRacingService.instance.delMemberNumApplyChanged(myTeamInfo, conf, true);
                            //处理队伍满的情形
                            if (myTeamInfo.getMemberNum() == conf.getTeamMemberNum()) {
                                List<TeamRacingJoinRequest> myTeamReqs = TeamRacingService.instance.getApplyRequestByTid(myTeamInfo.getId(), state.getActivityId());
                                for (TeamRacingJoinRequest tmpReq : myTeamReqs) {
                                    TeamRacingService.instance.deleteRequest(tmpReq);
                                    CommonResponse.getMessage(tmpReq.getUserId()).getUpdate().myApplyLists = this.getMyViewTeamRacingRequests(state, tmpReq.getUserId());
                                }
                            }

                            //通知加入队伍的人刷新ui
                            LoggerService.debug("ALLOW_APPLY has no team - synTeamInfoToMembers, uid:{}", user.getId());

                            //更新team的总资质和总等级
                            TeamRacingService.instance.refreshTeamTotalProp(state, myTeamInfo, 0l, reqUserAct.getUserId());

                            synTeamInfoToMembers(state, userAct, myTeamInfo, null, reqUserAct, 0l);
                        }
                    }
                    resp.team = TeamRacingService.instance.transferTeamInfoToView(state, myTeamInfo, reqUserAct, 0l);
                }
            }
            break;

            case DENY_APPLY: {
                long applyUserId = Long.parseLong(request.value1);
                long teamLongId = Long.parseLong(request.value2);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());

                Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");

                TeamRacingJoinRequest myR = TeamRacingService.instance.getApplyReqByTidAndUid(userAct.getTeamId(), applyUserId, state.getActivityId());
                TeamRacingService.instance.deleteRequest(myR);

                CommonResponse.getMessage(applyUserId).getUpdate().myApplyLists = this.getMyViewTeamRacingRequests(state, applyUserId);
            }
            break;
            case TRANSFER_LEADER: {
                long newLeaderUserId = Long.parseLong(request.value1);
                long teamLongId = Long.parseLong(request.value2);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());

                Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");
                Assertion.isTrue(userAct.getTeamRank() == 1, RPCErrorType.ErrorDataError, "team racing userId %d is not team %d  leader", userAct.getUserId(), userAct.getTeamId());

                UserTeamRacingAct newLeaderUserAct = TeamRacingService.instance.getUserActByUid(newLeaderUserId);

                Assertion.isTrue(newLeaderUserAct.getTeamId() == userAct.getTeamId(), RPCErrorType.ErrorDataError, "team racing user %d is %d , user %d is " +
                        "%d", userAct.getUserId(), userAct.getTeamId(), newLeaderUserAct.getUserId(), newLeaderUserAct.getTeamId());

                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(newLeaderUserId);
                TeamRacingTeamInfo myTeamInfo = TeamRacingService.instance.getTeamInfoByTid(newLeaderUserAct.getTeamId(), state.getActivityId());
                if (myTeamInfo != null && worldUser != null && worldUser.getLanguage().id() != myTeamInfo.getLanguage().id()) {
                    myTeamInfo.setLanguage(worldUser.getLanguage());
                    TeamRacingService.instance.updateTeam(myTeamInfo);
                }

                newLeaderUserAct.setTeamRank(1);
                userAct.setTeamRank(0);

                TeamRacingService.instance.updateUserActivity(userAct);
                TeamRacingService.instance.updateUserActivity(newLeaderUserAct);
                myTeamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
                ViewTeamRacingTeam teamView = TeamRacingService.instance.transferTeamInfoToView(state, myTeamInfo, null, 0l);
                for (ViewTeamUserSimple userView : teamView.members) {
                    if (userView.id == userAct.getUserId()) {
                        userView.teamRacingRole = userAct.getTeamRank();
                    } else if (userView.id == newLeaderUserAct.getUserId()) {
                        userView.teamRacingRole = newLeaderUserAct.getTeamRank();
                    }
                }
                LoggerService.debug("TRANSFER_LEADER has no team - synTeamInfoToMembers, uid:{}", user.getId());
                synTeamInfoToMembers(state, userAct, null, teamView, null, 0l);

                //注意此处可能需要换掉内存里面的数据,而不是从数据库重新捞取
                resp.team = teamView;
            }
            break;
            case KICK_ONE: {
                long kickUserId = Long.parseLong(request.value1);
                long teamLongId = Long.parseLong(request.value2);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());

                Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");
                Assertion.isTrue(userAct.getTeamRank() == 1, RPCErrorType.ErrorDataError, "team racing userId %d is not team %d  leader", userAct.getUserId(),
                        userAct.getTeamId());

                UserTeamRacingAct kickUserAct = TeamRacingService.instance.getUserActByUid(kickUserId);
                Assertion.isTrue(userAct.getTeamId() == kickUserAct.getTeamId(), RPCErrorType.ErrorDataError, "team racing user %d team %s kick user %d not exists",
                        user.getId(), userAct.getTeamId(), kickUserId);

                kickUserAct.setTeamId(0);
                kickUserAct.setTeamRank(0);

                TeamRacingService.instance.updateUserActivity(kickUserAct);

                TeamRacingService.instance.refreshHangUpTeam(state, false, kickUserId);

                TeamRacingTeamInfo myTeamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());

                TeamRacingService.instance.delMemberNumApplyChanged(myTeamInfo, conf, false);

                ViewTeamRacingTeam teamView = TeamRacingService.instance.transferTeamInfoToView(state, myTeamInfo, null, 0l);
                List<ViewTeamUserSimple> leftMembers = Lists.newArrayList();
                for (ViewTeamUserSimple userView : teamView.members) {
                    if (userView.id != kickUserId) {
                        leftMembers.add(userView);
                    }
                }
                teamView.members = leftMembers;
                teamView.limitColor = myTeamInfo.getLimitColor();
                teamView.limitLevel = myTeamInfo.getLimitLv();
                resp.team = teamView;

                //通知被踢出的人
                CommonResponse.getMessage(kickUserId).getUpdate().teamRacingTeamOption = false;
                LoggerService.debug("KICK_ONE has no team - synTeamInfoToMembers, uid:{}", user.getId());

                //更新team的总资质和总等级
                TeamRacingService.instance.refreshTeamTotalProp(state, myTeamInfo, kickUserId, 0l);

                synTeamInfoToMembers(state, userAct, myTeamInfo, null, null, kickUserId);
            }
            break;
            case RELEASE_TEAM:
                break;

            case UPDATE_LANG: {
                long teamLongId = Long.parseLong(request.value2);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());
                Assertion.isTrue(userAct.getTeamRank() == 1, RPCErrorType.ErrorDataError, "team racing team has no leader");

                TeamRacingTeamInfo newTeam = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
                Assertion.isTrue(newTeam != null, RPCErrorType.ErrorDataError, "team racing team %d has no exist", userAct.getTeamId());
                if (!Strings.isNullOrEmpty(request.value1)) {
                    String newName = request.value1.trim();
                    checkTeamName(user, newName);

                    newTeam.setName(newName);
                }

                if (!Strings.isNullOrEmpty(request.value2)) {
                    GameEnums.GameLanguage newLanguage = IdEnum.get(GameEnums.GameLanguage.class, Integer.parseInt(request.value2));
                    newTeam.setLanguage(newLanguage);
                }
                TeamRacingService.instance.updateTeam(newTeam);
            }
            break;
            case IGNORE_REQ: {
                long teamLongId = Long.parseLong(request.value2);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());


                Assertion.isTrue(userAct.getTeamRank() == 1, RPCErrorType.ErrorDataError, "team racing team has no leader");

                List<TeamRacingJoinRequest> reqs = TeamRacingService.instance.getApplyRequestByTid(userAct.getTeamId(), state.getActivityId());
                for (TeamRacingJoinRequest tmpReq : reqs) {
                    TeamRacingService.instance.deleteRequest(tmpReq);
                    CommonResponse.getMessage(tmpReq.getUserId()).getUpdate().myApplyLists = this.getMyViewTeamRacingRequests(state, tmpReq.getUserId());
                }
            }
            break;
            case ONE_LEAVE: {
                long teamLongId = Long.parseLong(request.value2);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());
                //this.lockTeamLeader(OptionEnum.ONE_LEAVE, state, userAct.getTeamId(), user.getId());
                Assertion.isTrue(teamLongId > 0 && teamLongId == userAct.getTeamId(), RPCErrorType.ErrorDataError, "team racing user no team leave, uid:{}",
                        user.getId());
                TeamRacingTeamInfo myTeamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
                Assertion.isTrue(state.getMatchTimeLeft() > 0, RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");
                Assertion.isTrue(userAct.getTeamRank() == 0 || (userAct.getTeamRank() == 1 && myTeamInfo.getMemberNum() == 1),
                        RPCErrorType.ErrorTeamRacingHasMember, "team racing team  has other member , teamId:%d", userAct.getTeamId());
                Assertion.isTrue(userAct.getTeamId() > 0, RPCErrorType.ErrorDataError, "team racing team has no leader");

                if (myTeamInfo.getMemberNum() == 1) {
                    //当且仅当是对长时做这个操作
                    if (userAct.getTeamRank() == 1) {
                        List<TeamRacingJoinRequest> reqs = TeamRacingService.instance.getApplyRequestByTid(userAct.getTeamId(), state.getActivityId());
                        for (TeamRacingJoinRequest tmpReq : reqs) {
                            TeamRacingService.instance.deleteRequest(tmpReq);
                        }
                        userAct.setTeamId(0L);
                        userAct.setTeamRank(0);
                        TeamRacingService.instance.deleteTeam(myTeamInfo);
                        TeamRacingService.instance.refreshHangUpTeam(state, false, user.getId());

                        //TeamRacingActivityManager.instance.getCrossTeamInfoMap().remove(String.format("%s-%s", ConstantConfig.server_id, teamLongId));
                    }
                } else {
                    TeamRacingService.instance.delMemberNumApplyChanged(myTeamInfo, conf, false);

                    LoggerService.debug("ONE_LEAVE has no team - synTeamInfoToMembers, uid:{}", user.getId());
                    synTeamInfoToMembers(state, userAct, myTeamInfo, null, null, userAct.getUserId());

                    userAct.setTeamRank(0);
                    userAct.setTeamId(0);
                    TeamRacingService.instance.refreshHangUpTeam(state, false, user.getId());

                    //更新team的总资质和总等级
                    TeamRacingService.instance.refreshTeamTotalProp(state, myTeamInfo, user.getId(), 0l);


                }

                TeamRacingService.instance.updateUserActivity(userAct);

            }
            break;

            case SET_LIMIT:
                long teamLongId = Long.parseLong(request.value2);
                WorldTeamLockManager.getInstance().lockTeam(teamLongId);

                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

                TeamRacingService.instance.refreshAct(user);
                TeamRacingService.instance.refreshHangUpCnt(user.getId());
                Assertion.isTrue(teamLongId > 0 && teamLongId == userAct.getTeamId(), RPCErrorType.ErrorDataError, "team racing user no team leave, uid:{}",
                        user.getId());
                TeamRacingTeamInfo myTeamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
                Assertion.isTrue(state.getMatchTimeLeft() > 0, RPCErrorType.ErrorTeamRacingMatchEnd, "team racing state not in match stage");
                Assertion.isTrue(userAct.getTeamId() > 0, RPCErrorType.ErrorDataError, "team racing team has no leader");

                List<Integer> targetColorAndLv = GameUtility.convertStringToList(request.value1, Integer.class);

                Assertion.isTrue(targetColorAndLv.size() == 2, RPCErrorType.ErrorDataError, "team racing set limit color and lv param error:{}", request.value1);
                int targetLimitColor = targetColorAndLv.get(0);
                int targetLimitLv = targetColorAndLv.get(1);

                Assertion.isTrue(targetLimitColor <= 3 && targetLimitColor >= 0, RPCErrorType.ErrorDataError, "team racing limit color error:{}", targetLimitColor);
                Assertion.isTrue(targetLimitLv <= conf.getMaxMotorConfLvl() && targetLimitColor >= 0, RPCErrorType.ErrorDataError, "team racing limit color error:{}",
                        targetLimitColor);


                myTeamInfo.setLimitColor(targetLimitColor);
                myTeamInfo.setLimitLv(targetLimitLv);

                TeamRacingService.instance.updateTeam(myTeamInfo);

                break;

            default:
                LoggerService.debug("team racing No team option matched:");
                break;
        }

        return resp;
    }

    private void reqChangeNotifyLeader(TeamRacingActivityState state, long teamId) {
        Map<Long, UserTeamRacingAct> userActMap = TeamRacingService.instance.getUserActMapByTeamId(teamId, state.getActivityId());
        UserTeamRacingAct applyTeamLeader = TeamRacingService.instance.findTeamLeader(state, userActMap);
        if (applyTeamLeader != null) {
            TeamRacingTeamInfo leaderTeam = TeamRacingService.instance.getTeamInfoByTid(applyTeamLeader.getTeamId(), state.getActivityId());
            if (leaderTeam != null) {
                CommonResponse.getMessage(applyTeamLeader.getUserId()).getUpdate().applyMyTeamUsers = TeamRacingService.instance.getApplyRequestByTidActId(state,
                        leaderTeam, 0L);
            }
        }
    }

    private List<ViewTeamRacingRequest> getMyViewTeamRacingRequests(TeamRacingActivityState state, long removeUid) {
        List<TeamRacingJoinRequest> myReqs = TeamRacingService.instance.getApplyRequestListByUid(removeUid, state.getActivityId());
        List<ViewTeamRacingRequest> pushResult = Lists.newArrayList();
        for (TeamRacingJoinRequest r : myReqs) {
            ViewTeamRacingRequest rv = new ViewTeamRacingRequest();
            rv.id = r.getId();
            rv.activityId = r.getActivityId();
            rv.reqTime = r.getReqTime();
            rv.teamId = r.getTeamId();
            rv.userId = r.getUserId();
            pushResult.add(rv);
        }
        return pushResult;
    }

    /**
     * 锁队长,和操作的玩家的坐标点
     */
    private void lockTeamLeader(OptionEnum op, long... userIds) {
        Set<Long> lockNodes = Sets.newHashSet();
        for (long userId : userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null && user.isLocalUser()) {
                lockNodes.add(MapNode.toId(user.getRealX(), user.getRealY()));
            }
        }
        LoggerService.debug("team transfer normal locks nodesLop:{}:{}", op, lockNodes.toArray(new Long[0]));
        MapNodeManager.getInstance().lockNodes(lockNodes.toArray(new Long[0]));
    }


    private static void checkTeamName(UserInfo user, String teamName) {
        for (char c : teamName.toCharArray()) {
            Assertion.isTrue(Character.isLetterOrDigit(c), RPCErrorType.ErrorTeamRacingName, "teamName %s only allows letter or digit", teamName);
        }
        Assertion.isTrue(3 <= teamName.length() && teamName.length() <= 6, RPCErrorType.ErrorTeamRacingName, "team name %s length limit", teamName);
        BadWordManager.instance.checkInvalidName(user.getId(), teamName);
    }

    @RPCMethodAnnotation
    public RPCTransferFormMotor.Response transferFormMotor(RequestContext context, RPCTransferFormMotor.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());
        Assertion.isTrue(state.isMatch() || state.isFight(), RPCErrorType.ErrorTeamRacingFightEnd, "user {} activity {} end", user.getId(),
                state.getActivityId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        int lvl = request.lvl;
        int cnt = request.cnt;

        RandomElementFactory<Integer> critFac = new RandomElementFactory<Integer>();
        for (int i = 0; i < conf.getCrits().size(); i += 2) {
            critFac.add(conf.getCrits().get(i), conf.getCrits().get(i + 1));
        }
        int crit = critFac.get();

        UserTeamRacingMotor motor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), state.getActivityId());
        Assertion.notNull(motor, RPCErrorType.ErrorDataError, "team racing user %d has no pet in use", user.getId());

        int oldLevel = motor.getLevel();
        int newLevel = TeamRacingMotorService.instance.updateMotor(conf, cnt, crit, motor);
        RewardService.getInstance().pay(user, conf.getExpGid(), cnt, lvl);


        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCTransferFormMotor.Response resp = new RPCTransferFormMotor.Response();
        resp.upgradeItemNum = conf.getExpItemNum(user.getId());
        resp.motor = motor.toView();
        resp.crit = crit;
        resp.lvlRwds = TeamRacingService.instance.getLvlRwdsView(user.getId(), conf);

        if (oldLevel != newLevel) {
            UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
            if (userAct != null) {

                if (userAct.getTeamId() == 0) {
                    List<TeamRacingJoinRequest> myReqs = TeamRacingService.instance.getApplyRequestListByUid(user.getId(), state.getActivityId());
                    if (myReqs.size() > 0) {
                        for (TeamRacingJoinRequest req : myReqs) {
                            reqChangeNotifyLeader(state, req.getTeamId());
                        }
                    }
                } else {
                    TeamRacingTeamInfo teamInfo = null;
                    if (SystemConfigService.instance.getTeamRacingLoadCrossTeamOnAndOff()) {
                        WorldTeamLockManager.getInstance().lockTeam(userAct.getTeamId());

                        teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());
                        TeamRacingService.instance.refreshTeamTotalProp(state, teamInfo, 0l, 0l);
                    } else {
                        teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());
                    }
                    LoggerService.debug("transferFormMotor has no team - synTeamInfoToMembers, uid:{}", user.getId());
                    synTeamInfoToMembers(state, userAct, teamInfo, null, null, 0L);
                }
            } else {
                LoggerService.debug("team racing user {} has no act data", user.getId());
            }
        }
        return resp;
    }


    @RPCMethodAnnotation
    public RPCQueryTeamRacingMotor.Response queryTeamRacingMotor(RequestContext context, RPCQueryTeamRacingMotor.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        UserTeamRacingAct curAct = TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        List<UserTeamRacingMotor> motors = TeamRacingMotorService.instance.getMotorListByUidAndActid(user.getId(), state.getActivityId());

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCQueryTeamRacingMotor.Response resp = new RPCQueryTeamRacingMotor.Response();
        for (UserTeamRacingMotor motor : motors) {
            resp.list.add(motor.toView());
        }
        resp.hangUpCur = curAct.getHangUpCnt();
        resp.hangUpTimeLeft = TeamRacingService.instance.getHangUpTimeLeft(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryTeamRacingTeamRank.Response queryTeamRacingGlobalRank(RequestContext context, RPCQueryTeamRacingTeamRank.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        List<TeamRacingGlobalScore> scoreList = TeamRacingActivityManager.instance.getTeamRanks(state.getActivityId(), state.getGroupId());
        List<ViewTeamRacingTeam> teamRanks = TeamRacingActivityManager.instance.transferScoreViewList(scoreList, user.getId());
        RPCQueryTeamRacingTeamRank.Response resp = new RPCQueryTeamRacingTeamRank.Response();
        int myTeamRank = -1;
        UserTeamRacingAct userTeamRacingAct = TeamRacingService.instance.getUserActByUid(user.getId());
        int size = scoreList.size();

        for (int idx = 0; idx < size; idx++) {
            TeamRacingGlobalScore s = scoreList.get(idx);
            if (userTeamRacingAct == null) {
                break;
            }
            if (userTeamRacingAct.getTeamId() == s.getTeamId() && ConstantConfig.server_id == s.getServerId()) {
                myTeamRank = idx + 1;
                break;
            }
        }
        resp.teamRanks = teamRanks;
        resp.teamSelfRank = myTeamRank;
        return resp;
    }


    @RPCMethodAnnotation
    public RPCQueryTeamRacingReward.Response queryTeamRacingReward(RequestContext context, RPCQueryTeamRacingReward.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        RPCQueryTeamRacingReward.Response resp = new RPCQueryTeamRacingReward.Response();
        for (TeamRacingRankRewardConf l : conf.getTeamRewardConfs()) {
            resp.teamRewards.add(l.toView());
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryUserTeamRacingRewardConf.Response queryUserTeamRacingReward(RequestContext context, RPCQueryUserTeamRacingRewardConf.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        RPCQueryUserTeamRacingRewardConf.Response resp = new RPCQueryUserTeamRacingRewardConf.Response();
        resp.rankRewards = conf.getUserScoreRankRewardConfs();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSearchTeamForJoin.Response searchTeamInfoForJoin(RequestContext context, RPCSearchTeamForJoin.Request request) {
        RPCSearchTeamForJoin.Response resp = new RPCSearchTeamForJoin.Response();

        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "user %d activity team racing must in match stage", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        //客户端已经浏览过的队伍IDs
        List<Long> clientTeamIds = request.teamIds == null ? Lists.newArrayList() : request.teamIds;

        //添加自己的队伍Id手动过滤掉
        addSelfTeamIdInt(user, state, clientTeamIds);

        List<TeamRacingJoinRequest> myReqList = TeamRacingService.instance.getApplyRequestListByUid(user.getId(), state.getActivityId());

        for (TeamRacingJoinRequest req : myReqList) {
            clientTeamIds.add(req.getTeamId());
            TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(req.getTeamId(), state.getActivityId());
            if (teamInfo == null) {
                LoggerService.debug("team racing no found team info  {} when add already req team, user :{}", req.getTeamId(), user.getId());
                continue;
            }
            //添加已经申请的队伍信息到结果信息中
            resp.list.add(TeamRacingService.instance.transferTeamInfoToView(state, teamInfo, null, 0l));
        }

        //选中的队伍
        List<TeamRacingTeamInfo> allTeams = Lists.newArrayList();
        int remainNum = 0;
        if (!StringUtil.isNullOrTrimEmpty(request.keyword)) {
            //如果有关键字,先按照关键字检索
            List<TeamRacingTeamInfo> keywordsTeams = TeamRacingService.instance.searchTeamByKeywordForShow(state.getActivityId(), conf.getTeamMemberNum(), request.keyword);
            int num = 0;
            if (keywordsTeams.size() > 0) {
                for (TeamRacingTeamInfo tmpInfo : keywordsTeams) {
                    if (!clientTeamIds.contains(tmpInfo.getId())) {
                        allTeams.add(tmpInfo);
                        clientTeamIds.add(tmpInfo.getId());
                        num++;
                        if (num >= 10) {
                            break;
                        }
                    }
                }
            }
        } else {

            //.同联盟队伍
            remainNum = 10 - allTeams.size();
            if (remainNum > 0) {
                List<TeamRacingTeamInfo> sameAlliTeams = TeamRacingService.instance.searchTeamOfOurAllianceForShow(user, state.getActivityId(),
                        conf.getTeamMemberNum());
                for (TeamRacingTeamInfo tmpInfo : sameAlliTeams) {
                    if (!clientTeamIds.contains(tmpInfo.getId())) {
                        allTeams.add(tmpInfo);
                        clientTeamIds.add(tmpInfo.getId());
                    }
                }
            }

            //.同语言队伍;
            remainNum = 10 - allTeams.size();
            if (remainNum > 0) {
                List<TeamRacingTeamInfo> sameLangTeams = TeamRacingService.instance.searchTeamForShow(user, state.getActivityId(), conf.getTeamMemberNum());
                for (TeamRacingTeamInfo tmpInfo : sameLangTeams) {
                    if (!clientTeamIds.contains(tmpInfo.getId())) {
                        allTeams.add(tmpInfo);
                        clientTeamIds.add(tmpInfo.getId());
                        remainNum--;
                        if (remainNum == 0) {
                            break;
                        }
                    }
                }
            }


            //.其他队伍;
            remainNum = 10 - allTeams.size();
            if (remainNum > 0) {
                List<TeamRacingTeamInfo> otherTeams = TeamRacingService.instance.searchOtherTeamForShow(state.getActivityId(), conf.getTeamMemberNum());
                if (otherTeams.size() > 0) {
                    for (TeamRacingTeamInfo tmpInfo : otherTeams) {
                        if (!clientTeamIds.contains(tmpInfo.getId())) {
                            allTeams.add(tmpInfo);
                            clientTeamIds.add(tmpInfo.getId());
                            remainNum--;
                            if (remainNum == 0) {
                                break;
                            }
                        }
                    }
                }
            }
        }

        //添加新随机出来的队伍信息
        for (TeamRacingTeamInfo finalTeam : allTeams) {
            resp.list.add(TeamRacingService.instance.transferTeamInfoToView(state, finalTeam, null, 0l));
        }

        return resp;
    }

    @RPCMethodAnnotation
    public RPCTeamRacingTeamsForShow.Response queryTeamInfoForShow(RequestContext context, RPCTeamRacingTeamsForShow.Request request) {
        RPCTeamRacingTeamsForShow.Response resp = new RPCTeamRacingTeamsForShow.Response();

        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        Assertion.isTrue(state.isMatch(), RPCErrorType.ErrorTeamRacingMatchEnd, "user %d activity team racing must in match stage", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());
        List<String> uploadStr = request.teamIds;

        //客户端已经浏览过的队伍IDs
        List<String> clientTeamIds = uploadStr;

        //添加自己的队伍Id手动过滤掉
        addSelfTeamId(user, state, clientTeamIds);

        //选中的队伍
        List<TeamRacingTeamInfo> allTeams = Lists.newArrayList();
        if (!StringUtil.isNullOrTrimEmpty(request.keyword)) {
            //如果有关键字,先按照关键字检索
            List<TeamRacingTeamInfo> keywordsTeams = TeamRacingService.instance.searchTeamByKeywordJustForShow(state.getActivityId(), request.keyword);
            if (keywordsTeams.size() > 0) {
                for (TeamRacingTeamInfo tmpInfo : keywordsTeams) {
                    String key = String.format("%s-%s", tmpInfo.getServerId(), tmpInfo.getId());
                    if (!clientTeamIds.contains(key)) {
                        allTeams.add(tmpInfo);
                        clientTeamIds.add(key);

                    }
                }
            }
        } else {
            List<TeamRacingTeamInfo> allTeamInfos = Lists.newArrayList();
            allTeamInfos.addAll(TeamRacingActivityManager.instance.getCrossTeamInfos());
            allTeamInfos.addAll(TeamRacingActivityManager.instance.getSelfTeamInfos());

            Collections.sort(allTeamInfos, new Comparator<TeamRacingTeamInfo>() {
                @Override
                public int compare(TeamRacingTeamInfo o1, TeamRacingTeamInfo o2) {
                    return o1.compareTo(o2);
                }
            });

            int num = 0;
            if (allTeamInfos.size() > 0) {
                for (TeamRacingTeamInfo tmpInfo : allTeamInfos) {
                    String key = String.format("%s-%s", tmpInfo.getServerId(), tmpInfo.getId());
                    if (!clientTeamIds.contains(key)) {
                        allTeams.add(tmpInfo);
                        clientTeamIds.add(key);
                        num++;
                        if (num >= 10) {
                            break;
                        }
                    }
                }
            }
        }

        //添加新随机出来的队伍信息
        for (TeamRacingTeamInfo t : allTeams) {
            if (t.getServerId() == ConstantConfig.server_id) {
                resp.list.add(TeamRacingService.instance.transferTeamInfoToView(state, t, null, 0l));
            } else {
                resp.list.add(TeamRacingService.instance.transferCrossUserTeamRacingTeam(t));
            }
        }

        return resp;
    }

    private void addSelfTeamId(UserInfo user, TeamRacingActivityState state, List<String> clientTeamIds) {
        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
        TeamRacingTeamInfo myTeam = TeamRacingService.instance.getTeamInfoByTid(userAct != null ? userAct.getTeamId() : 0l, state.getActivityId());
        String myTeamStr = myTeam != null ? String.format("%s-%s", ConstantConfig.server_id, myTeam.getId()) : "1-1";
        clientTeamIds.add(myTeamStr);
    }

    private void addSelfTeamIdInt(UserInfo user, TeamRacingActivityState state, List<Long> clientTeamIds) {
        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
        TeamRacingTeamInfo myTeam = TeamRacingService.instance.getTeamInfoByTid(userAct != null ? userAct.getTeamId() : 0l, state.getActivityId());
        clientTeamIds.add(myTeam != null ? myTeam.getId() : 0);
    }

    @RPCMethodAnnotation
    public RPCSeeTeamInfoSimple.Response seeTeamInfoSimpleByTid(RequestContext context, RPCSeeTeamInfoSimple.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        RPCSeeTeamInfoSimple.Response resp = new RPCSeeTeamInfoSimple.Response();
        resp.list = TeamRacingService.instance.seeTeamMembersInfoByTid(request.id, state);

        return resp;
    }


    @RPCMethodAnnotation
    public RPCSeeNewTeamRacingMotor.Response seeNewTeamRacingMotor(RequestContext context, RPCSeeNewTeamRacingMotor.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        RPCSeeNewTeamRacingMotor.Response resp = new RPCSeeNewTeamRacingMotor.Response();
        List<UserTeamRacingMotor> motors = TeamRacingMotorService.instance.getMotorListByUidAndActid(user.getId(), state.getActivityId());
        for (UserTeamRacingMotor um : motors) {
            um.setNew(false);
            TeamRacingMotorService.instance.updateMotor(um);
            resp.list.add(um.toView());
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }


    @RPCMethodAnnotation
    public RPCGetTeamRacingLvlRwd.Response getTeamRacingMotorLvlRwd(RequestContext context, RPCGetTeamRacingLvlRwd.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
        Assertion.isFalse(userAct.hasRewardLvl(request.lvl), RPCErrorType.ErrorDataError, "user %d state %d already reward %d", user.getId(), state.getActivityId(), request.lvl);

        int maxLvl = TeamRacingMotorService.instance.getUserMotorMaxLvl(user.getId(), state.getActivityId());
        Assertion.isTrue(maxLvl >= request.lvl, RPCErrorType.ErrorDataError, "user %d state %d max lvl %d", user.getId(), state.getActivityId(), maxLvl);

        userAct.takeRewardLvl(request.lvl);
        TeamRacingService.instance.updateUserActivity(userAct);

        Assertion.isTrue(conf.getLevelRewardConfs().containsKey(request.lvl), RPCErrorType.ErrorDataError, "user %d state %d conf %d error", user.getId(), state.getActivityId(), request.lvl);
        RewardService.getInstance().giveRewards(user, conf.getLevelRewardConfs().get(request.lvl).getRwds());
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCGetTeamRacingLvlRwd.Response resp = new RPCGetTeamRacingLvlRwd.Response();
        resp.lvlRwds = TeamRacingService.instance.getLvlRwdsView(user.getId(), conf);
        resp.clientShowRewards = conf.getLevelRewardConfs().get(request.lvl).getRwds();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetTeamRacingTeamScoreRwd.Response getTeamRacingTeamScoreRwd(RequestContext context, RPCGetTeamRacingTeamScoreRwd.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
        Assertion.isTrue(!userAct.hasTeamScoreReward(request.score), RPCErrorType.ErrorDataError, "user %d state %d already reward %d", user.getId(),
                state.getActivityId(), request.score);

        TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());
        Assertion.isTrue(teamInfo != null && teamInfo.getScore() >= request.score, RPCErrorType.ErrorDataError, "user %d state %d team", user.getId(),
                conf.getBase().getId());

        userAct.takeTeamScoreReward(request.score);
        TeamRacingService.instance.updateUserActivity(userAct);

        Assertion.isTrue(conf.getTeamScoreRewardConfs().containsKey(request.score), RPCErrorType.ErrorDataError, "user %d state %d conf %d error", user.getId(),
                state.getActivityId(), request.score);
        RewardService.getInstance().giveRewards(user, conf.getTeamScoreRewardConfs().get(request.score));
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCGetTeamRacingTeamScoreRwd.Response resp = new RPCGetTeamRacingTeamScoreRwd.Response();
        resp.teamScoreRwds = TeamRacingService.instance.getTeamScoreRwdsView(userAct, conf);
        resp.clientShowRewards = conf.getTeamScoreRewardConfs().get(request.score);
        return resp;
    }


    @RPCMethodAnnotation
    public RPCGetTeamRacingHangUpRwd.Response getTeamRacingHangUpRwd(RequestContext context, RPCGetTeamRacingHangUpRwd.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        UserTeamRacingAct userAct = TeamRacingService.instance.refreshAct(user);
        TeamRacingService.instance.refreshHangUpCnt(user.getId());

        Assertion.isTrue(userAct.getHangUpCnt() > 0, RPCErrorType.ErrorDataError, "user {} hang up is 0", user.getId());
        Reward rwd = new Reward(conf.getExpGid(), 0, userAct.getHangUpCnt());
        RewardService.getInstance().giveReward(user, rwd);
        userAct.setHangUpCnt(0);
        TeamRacingService.instance.updateUserActivity(userAct);

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCGetTeamRacingHangUpRwd.Response resp = new RPCGetTeamRacingHangUpRwd.Response();
        resp.hangUpCur = userAct.getHangUpCnt();
        resp.clientShowRewards.add(rwd);
        resp.hangUpTimeLeft = TeamRacingService.instance.getHangUpTimeLeft(user.getId());
        resp.goodsCount = conf.getExpItemNum(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryUserTeamRacingScoreHistory.Response getUserTeamRacingHistoryScoreLogList(RequestContext context, RPCQueryUserTeamRacingScoreHistory.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        UserTeamRacingAct userAct = TeamRacingService.instance.refreshAct(user);
        Assertion.isTrue(userAct != null, RPCErrorType.ErrorDataError, "user team racing acf{} hang up is 0", user.getId());

        List<UserTeamRacingScoreLog> userTeamRacingScoreLogList = TeamRacingService.instance.getUserTeamRacingScoreLogsByOrder(userAct);
        RPCQueryUserTeamRacingScoreHistory.Response resp = new RPCQueryUserTeamRacingScoreHistory.Response();
        for (UserTeamRacingScoreLog scoreLog : userTeamRacingScoreLogList) {
            ViewTeamRacingScoreHistory view = new ViewTeamRacingScoreHistory();
            view.runIdx = scoreLog.getRunIdx();
            view.runScore = scoreLog.getRunScore();
            resp.scoreHistories.add(view);
        }

        return resp;
    }

    @RPCMethodAnnotation
    public RPCTeamRacingGetOneTeamInfo.Response getOneTemInfo(RequestContext context, RPCTeamRacingGetOneTeamInfo.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.notNull(state, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d activity team racing not exists", user.getId());

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());

        Assertion.isTrue(worldUser.getCityLevel() > conf.getCityLevelLimit(), RPCErrorType.ErrorCityLevelLimit, "team racing has city limit;%d-%d",
                user.getId(), worldUser.getCityLevel());

        UserTeamRacingAct userAct = TeamRacingService.instance.refreshAct(user);
        Assertion.isTrue(userAct != null, RPCErrorType.ErrorDataError, "user team racing acf %d hang up is 0", user.getId());

        TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(request.teamId, state.getActivityId());
        Assertion.isTrue(teamInfo != null, RPCErrorType.ErrorDataError, "team racing team %d no exists", request.teamId);

        ViewTeamRacingTeamSimple viewTeam = TeamRacingService.instance.transferTeamInfoToViewSimple(state, teamInfo);

        RPCTeamRacingGetOneTeamInfo.Response reponse = new RPCTeamRacingGetOneTeamInfo.Response();

        reponse.view = viewTeam;
        return reponse;
    }


    private void syncErr(final long userId) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                RPCVoidResponse ret = new RPCVoidResponse();
                ret.success = false;
                ret.error = RPCErrorType.ErrorTeamRacingTeamFull.id();
                WorldMessageManager.instance.send(userId, ret);
            }
        });
    }

    @RPCMethodAnnotation
    public RPCQueryTeamRacingGetUserScoreList.Response getUserTeamRacingScoreRankingList(RequestContext context, RPCQueryTeamRacingGetUserScoreList.Request request) {
        UserInfo user = context.getUser();

        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityEnded, "user %d activity team racing conf not exists", user.getId());

        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        Assertion.isTrue(state != null, RPCErrorType.ErrorActivityEnded, "user %d activity team racing state not exists", user.getId());

        List<ViewUserSimple> viewTeamUserSimpleList = TeamRacingActivityManager.instance.getUserTeamRacingGlobalScoreList(conf);


        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());

        int curUserScoreRank = TeamRacingService.instance.getUserScoreRankNum(userAct, conf);

        RPCQueryTeamRacingGetUserScoreList.Response response = new RPCQueryTeamRacingGetUserScoreList.Response();

        response.viewList = viewTeamUserSimpleList;
        response.curUserScoreRank = curUserScoreRank;
        response.myUserData = TeamRacingActivityManager.instance.getMyUserTeamRacingGlobalScoreData(user, conf);

        return response;
    }


}
