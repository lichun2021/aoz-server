package com.camelgames.doomsdayserver.service.teamracing;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingBroadcastS;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingJoinRequest;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingMemberBeanOfGlobal;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingAct;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingScoreLog;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.teamracing.TeamRacingTop10Mail;
import com.camelgames.doomsdayserver.bean.mail.teamracing.UserTeamRacingTop10Mail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingLvRewardConf;
import com.camelgames.doomsdayserver.cross.bean.teamracing.UserTeamRacingGlobalScore;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSetTeamRacingMaxScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingBroadcast;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingLvlRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeamSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamScoreRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamUserSimple;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingClearOutOfDateGlobalScoreEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * @Title: TeamRacingService
 * @ClassName: com.camelgames.doomsdayserver.service.teamracing.TeamRacingService.java
 * @Description: 组队竞赛的服务实现
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-10
 */
public class TeamRacingService {

    public static TeamRacingService instance;

    public TeamRacingService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void updateUserActivity(UserTeamRacingAct activity) {
        this.storageManager.update(activity);
    }

    public void updateActivityState(TeamRacingActivityState activityState) {
        this.storageManager.update(activityState);
    }

    public void updateTeam(TeamRacingTeamInfo teamInfo) {
        this.storageManager.update(teamInfo);
    }

    public void createActivityState(TeamRacingActivityState state) {
        this.storageManager.create(state);
    }

    public void createTeam(TeamRacingTeamInfo teamInfo) {
        this.storageManager.create(teamInfo);
    }

    public void createApplyRequest(TeamRacingJoinRequest request) {
        this.storageManager.create(request);
    }

    public void deleteTeam(TeamRacingTeamInfo teamInfo) {
        this.getStorageManager().delete(teamInfo);
    }

    public void deleteRequest(TeamRacingJoinRequest req) {
        this.getStorageManager().delete(req);
    }

    public List<UserTeamRacingMotor> getMotorList(long userId) {
        return this.getStorageManager().query(UserTeamRacingMotor.class, userId);
    }

    public TeamRacingActivityState getActivityState(long activityId) {
        TeamRacingActivityState state = this.storageManager.get(TeamRacingActivityState.class, activityId);
        return state;
    }

    public UserTeamRacingAct refreshAct(UserInfo user) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            return null;
        }

        UserTeamRacingAct userTeamRacingAct = this.getUserActByUid(user.getId());
        if (userTeamRacingAct == null) {
            userTeamRacingAct = new UserTeamRacingAct();
            userTeamRacingAct.setUserId(user.getId());
            userTeamRacingAct.setActivityId(state.getActivityId());
            userTeamRacingAct.setEnterTime(Time.nowLong());
            this.storageManager.create(userTeamRacingAct);
        }

        //玩家第一次进入的时候创建默认的绿车
        List<UserTeamRacingMotor> motors = TeamRacingMotorService.instance.getMotorListByUidAndActid(user.getId(), state.getActivityId());

        if (motors.isEmpty()) {
            TeamRacingMotorService.instance.createMotor(user.getId(), TeamRacingActivityManager.instance.getCurActConf(), 0, 1, true, false);
        }

        if (!Time.isSameDay(Time.nowLong(), userTeamRacingAct.getRefeshTimeInt() * 1000L)) {
            userTeamRacingAct.setRefeshTimeInt(Time.nowInt());
            userTeamRacingAct.setDailyLowTrap(0);
            userTeamRacingAct.setDailyMojoTrap(0);
            userTeamRacingAct.setDailyHigTrap(0);

            //添加第二天重置战斗次数
            userTeamRacingAct.setFightNum(0);
            //添加第二天重置试玩次数,不做战斗期&战斗期的限制
            userTeamRacingAct.setDailyTryTimes(0);

            this.updateUserActivity(userTeamRacingAct);
        }

        //如果处于战斗期没有加入队伍的玩家自动补充队伍逻辑
        if (state.isFight() && userTeamRacingAct.getTeamId() == 0) {
            String teamName = UUID.randomUUID().toString();

            TeamRacingTeamInfo newTeamInfo = new TeamRacingTeamInfo();
            newTeamInfo.setLanguage(user.getLanguage());
            newTeamInfo.setName(teamName);
            newTeamInfo.setMemberNum(1);
            newTeamInfo.setUpdateTime(Time.nowLong());

            if (user.hasAlliance()) {
                newTeamInfo.setAlliId(user.getAllianceId());
            }
            userTeamRacingAct.setTeamRank(1);
            newTeamInfo.setActivityId(state.getActivityId());
            setTotolTeamPropWhenCreate(userTeamRacingAct, state, newTeamInfo);
            this.createTeam(newTeamInfo);
            newTeamInfo.setName(String.format("team%d", newTeamInfo.getId()));
            userTeamRacingAct.setTeamId(newTeamInfo.getId());
            userTeamRacingAct.setActivityId(state.getActivityId());
            userTeamRacingAct.setEnterTime(Time.nowLong());

            //开始记录玩家的初始车辆品质和等级备统计查询用
            userTeamRacingAct.setIsRecordUsedMotor(2);
            userTeamRacingAct.setMotorColorWhenFight(userTeamRacingAct.getUsedMotorColor());
            userTeamRacingAct.setMotorLevelWhenFight(userTeamRacingAct.getUsedMotorLevel());
            this.updateTeam(newTeamInfo);
            this.updateUserActivity(userTeamRacingAct);
        }
        return userTeamRacingAct;
    }

    public UserTeamRacingAct getUserActByUid(long userId) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        List<UserTeamRacingAct> userTeamRacingActs = this.storageManager.query(UserTeamRacingAct.class, userId);
        for (UserTeamRacingAct act : userTeamRacingActs) {
            if (act.getActivityId() == state.getActivityId()) {
                return act;
            }
        }
        return null;
    }

    public UserTeamRacingAct getUserActByUid(long userId, long actId) {
        List<UserTeamRacingAct> userTeamRacingActs = this.storageManager.query(UserTeamRacingAct.class, userId);
        for (UserTeamRacingAct act : userTeamRacingActs) {
            if (act.getActivityId() == actId && act.getUserId() == userId) {
                return act;
            }
        }
        return null;
    }

    public void setTotolTeamPropWhenCreate(UserTeamRacingAct userAct, TeamRacingActivityState state, TeamRacingTeamInfo teamInfo) {
        UserTeamRacingMotor userMotor = TeamRacingMotorService.instance.getMotorInUse(userAct.getUserId(), state.getActivityId());
        Assertion.isTrue(userMotor != null, RPCErrorType.ErrorDataError, "team racing create team user {} has no motor in use", userAct.getUserId());

        teamInfo.setTotalColor(userMotor.getGrowOil() + userMotor.getGrowSpeed());
        teamInfo.setTotalLevel(userMotor.getLevel() + 1);

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userAct.getUserId());
        String userName = worldUser.getName();
        long allianceId = worldUser.getAllianceId();
        String allianceShortName = null;
        if (worldUser.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (alliance != null) {
                allianceShortName = alliance.getShortName();
            }
        }

        TeamRacingMemberBeanOfGlobal oneMember = new TeamRacingMemberBeanOfGlobal();
        oneMember.setAllShortName(allianceShortName);
        oneMember.setServerId(ConstantConfig.server_id);
        oneMember.setName(userName);
        oneMember.setColor(userMotor.getColor());
        oneMember.setIconId(worldUser.getSystemIcon());
        oneMember.setIconBox(worldUser.getIconBox());
        oneMember.setCustomIconId(worldUser.getCustomIcon());
        oneMember.setMaxScore(userAct.getMaxScore());
        oneMember.setUserId(worldUser.getId());
        oneMember.setUserRank(userAct.getTeamRank());
        oneMember.setMvp(userAct.getMvp());
        oneMember.setmLevel(userMotor.getLevel());
        teamInfo.getMembers().add(oneMember);
        teamInfo.setServerId(ConstantConfig.server_id);
    }

    public UserTeamRacingAct getLeaderByTid(long teamId) {
        List<UserTeamRacingAct> userActs = getActUsersByTid(teamId);
        for (UserTeamRacingAct userAct : userActs) {
            if (userAct.getTeamRank() == 1) {
                return userAct;
            }
        }
        return null;
    }

    public List<UserTeamRacingAct> getActUsersByTid(long teamId) {
        String sql = "select * from " + UserTeamRacingAct.EntryTableName + " where team_id = ?";
        List<UserTeamRacingAct> userActs = this.storageManager.getDbTool().queryList(sql, UserTeamRacingAct.class, new Object[]{teamId});
        return userActs;
    }

    public void refreshHangUpCnt(long userId) {
        TeamRacingActivityState currentState = TeamRacingActivityManager.instance.getCurrentState();
        if (currentState == null || currentState.isSendRewardPeriod()) {
            return;
        }
        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        UserTeamRacingAct userTeamRacingAct = this.getUserActByUid(userId);
        long now = Time.nowLong();
        if (userTeamRacingAct.getHangUpTime() == 0) {
            return;
        }
        int cnt = (int) ((now - userTeamRacingAct.getHangUpTime()) / 1000D / conf.getTeamExpSecNum());
        if (cnt == 0) {
            checkFightTakeHangupCnt(userId, currentState, conf, userTeamRacingAct);
            this.updateUserActivity(userTeamRacingAct);
            return;
        }
        if (userTeamRacingAct.getHangUpCnt() + cnt <= conf.getTeamExpCntLimit()) {
            userTeamRacingAct.setHangUpCnt(userTeamRacingAct.getHangUpCnt() + cnt);
            userTeamRacingAct.setHangUpTime(userTeamRacingAct.getHangUpTime() + cnt * conf.getTeamExpSecNum() * 1000L);
        } else {
            userTeamRacingAct.setHangUpCnt(conf.getTeamExpCntLimit());
            userTeamRacingAct.setHangUpTime(Time.nowLong());
        }
        checkFightTakeHangupCnt(userId, currentState, conf, userTeamRacingAct);
        this.updateUserActivity(userTeamRacingAct);
    }

    private void checkFightTakeHangupCnt(long userId, TeamRacingActivityState currentState, TeamRacingActivityConf conf, UserTeamRacingAct userTeamRacingAct) {
        if (currentState.isFight() && userTeamRacingAct.getHangUpCnt() > 0) {
            Reward rwd = new Reward(conf.getExpGid(), 0, userTeamRacingAct.getHangUpCnt());
            UserInfo user = AccountService.instance.getUserInfo(userId);
            RewardService.getInstance().giveReward(user, rwd);
            LoggerService.debug("uid {} team racing auto collect hang up reward when fight:{}", userId, userTeamRacingAct.getHangUpCnt());
            userTeamRacingAct.setHangUpCnt(0);
            userTeamRacingAct.setHangUpTime(0);
        }
    }

    public void refreshHangUpTeam(TeamRacingActivityState activityState, boolean joinTeam, long... userIds) {
        if (activityState == null || !activityState.isMatch()) {
            return;
        }

        for (long userId : userIds) {
            UserTeamRacingAct userTeamRacingAct = this.getUserActByUid(userId);
            if (userTeamRacingAct == null) {
                continue;
            }
            if (joinTeam) {
                if (userTeamRacingAct.getHangUpTime() == 0) {
                    userTeamRacingAct.setHangUpTime(Time.nowLong());
                    this.updateUserActivity(userTeamRacingAct);
                }
            } else {
                userTeamRacingAct.setHangUpTime(0);
                this.updateUserActivity(userTeamRacingAct);
            }
        }
    }

    public void refreshTeamTotalProp(TeamRacingActivityState activityState, TeamRacingTeamInfo teamInfo, long kickUid, long addUid) {
        Map<Long, UserTeamRacingAct> userActMap = this.getUserActMapByTeamId(teamInfo.getId(), activityState.getActivityId());
        double totalColor = 0d;
        int totalLv = 0;
        boolean isAdd = true;

        List<TeamRacingMemberBeanOfGlobal> memberDatas = Lists.newArrayList();
        for (UserTeamRacingAct tmpUserAct : userActMap.values()) {
            if (kickUid == tmpUserAct.getUserId()) {
                LoggerService.debug("team racing cal total prop uid:{} be kicked", kickUid);
                continue;
            }
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(tmpUserAct.getUserId());
            String userName = worldUser.getName();
            long allianceId = worldUser.getAllianceId();
            String allianceShortName = null;
            if (worldUser.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                if (alliance != null) {
                    allianceShortName = alliance.getShortName();
                }
            }

            UserTeamRacingMotor oneMemberMotor = TeamRacingMotorService.instance.getMotorInUse(worldUser.getId(), teamInfo.getActivityId());

            if (oneMemberMotor != null) {
                totalColor += oneMemberMotor.getGrowOil() + oneMemberMotor.getGrowSpeed();
                totalLv += oneMemberMotor.getLevel() + 1;
            } else {
                LoggerService.debug("team racing cal total prop ,motor is no exist, uid = {}", tmpUserAct.getUserId());
            }

            if (addUid == 0 || addUid == tmpUserAct.getUserId()) {
                isAdd = false;
            }

            TeamRacingMemberBeanOfGlobal oneMember = new TeamRacingMemberBeanOfGlobal();
            oneMember.setAllShortName(allianceShortName);
            oneMember.setServerId(ConstantConfig.server_id);
            oneMember.setName(userName);
            oneMember.setColor(oneMemberMotor != null ? oneMemberMotor.getColor() : 0);
            oneMember.setIconId(worldUser.getSystemIcon());
            oneMember.setIconBox(worldUser.getIconBox());
            oneMember.setCustomIconId(worldUser.getCustomIcon());
            oneMember.setMaxScore(tmpUserAct.getMaxScore());
            oneMember.setUserId(worldUser.getId());
            oneMember.setUserRank(tmpUserAct.getTeamRank());
            oneMember.setMvp(tmpUserAct.getMvp());
            oneMember.setmLevel(oneMemberMotor != null ? oneMemberMotor.getLevel() : 0);
            memberDatas.add(oneMember);
        }


        if (isAdd && addUid != 0) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(addUid);
            String userName = worldUser.getName();
            long allianceId = worldUser.getAllianceId();
            String allianceShortName = null;
            if (worldUser.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                if (alliance != null) {
                    allianceShortName = alliance.getShortName();
                }
            }
            UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(addUid);
            UserTeamRacingMotor oneMemberMotor = TeamRacingMotorService.instance.getMotorInUse(addUid, activityState.getActivityId());
            if (oneMemberMotor != null) {
                totalColor += oneMemberMotor.getGrowOil() + oneMemberMotor.getGrowSpeed();
                totalLv += oneMemberMotor.getLevel() + 1;
            } else {
                LoggerService.debug("team racing cal total prop ,motor is no exist, uid = {}", addUid);
            }
            if (userAct != null) {
                TeamRacingMemberBeanOfGlobal oneMember = new TeamRacingMemberBeanOfGlobal();
                oneMember.setAllShortName(allianceShortName);
                oneMember.setServerId(ConstantConfig.server_id);
                oneMember.setName(userName);
                oneMember.setColor(oneMemberMotor.getColor());
                oneMember.setIconId(worldUser.getSystemIcon());
                oneMember.setIconBox(worldUser.getIconBox());
                oneMember.setCustomIconId(worldUser.getCustomIcon());
                oneMember.setMaxScore(userAct.getMaxScore());
                oneMember.setUserId(worldUser.getId());
                oneMember.setUserRank(userAct.getTeamRank());
                oneMember.setMvp(userAct.getMvp());
                oneMember.setmLevel(oneMemberMotor.getLevel());
                memberDatas.add(oneMember);
            }
        }

        teamInfo.setTotalLevel(totalLv);
        teamInfo.setTotalColor(totalColor);
        teamInfo.setMembers(memberDatas);

        this.updateTeam(teamInfo);
    }

    public ViewTeamRacingTeam transferTeamInfoToView(TeamRacingActivityState state, TeamRacingTeamInfo teamInfo, UserTeamRacingAct userAct, long removeUid) {
        ViewTeamRacingTeam view = new ViewTeamRacingTeam();
        view.teamId = teamInfo.getId();
        view.serverId = teamInfo.getServerId();
        view.teamName = teamInfo.getName();
        view.lang = teamInfo.getLanguage().id();
        view.teamScore = teamInfo.getScore();
        view.teamRankIndex = TeamRacingActivityManager.instance.queryTeamRank(teamInfo.getScore(), teamInfo.getUpdateTime(),
                TeamRacingActivityManager.instance.getCurActConf());

        view.members = getMemberInfos(state, teamInfo, userAct, removeUid);
        view.limitColor = teamInfo.getLimitColor();
        view.limitLevel = teamInfo.getLimitLv();

        List<ViewTeamUserSimple> applyUsers = getApplyRequestByTidActId(state, teamInfo, 0L);
        view.applyUser = applyUsers;
        return view;

    }

    public ViewTeamRacingTeam transferCrossUserTeamRacingTeam(TeamRacingTeamInfo teamInfo) {
        ViewTeamRacingTeam view = new ViewTeamRacingTeam();
        List<TeamRacingMemberBeanOfGlobal> userViewList = teamInfo.getMembers();
        for (TeamRacingMemberBeanOfGlobal member : userViewList) {
            ViewTeamUserSimple memberUserView = TeamRacingActivityManager.instance.createViewUser(member);
            view.members.add(memberUserView);
        }
        view.teamId = teamInfo.getId();
        view.serverId = teamInfo.getServerId();
        view.teamName = /*"(#" + teamInfo.getServerId() + ")" + */teamInfo.getName();
        view.lang = teamInfo.getLanguage().id();
        return view;
    }


    private List<ViewTeamUserSimple> getMemberInfos(TeamRacingActivityState state, TeamRacingTeamInfo teamInfo, UserTeamRacingAct userAct, long removeUid) {
        List<ViewTeamUserSimple> members = Lists.newArrayList();
        Map<Long, UserTeamRacingAct> userActMap = this.getUserActMapByTeamId(userAct != null ? userAct.getTeamId() : teamInfo.getId(), state.getActivityId());
        //创建组队的时候没有入库查询不到的时候返回数据手动添加当前用户数据
        if (userAct != null && !userActMap.containsKey(userAct.getUserId()) && userAct.getTeamId() == teamInfo.getId()) {
            userActMap.put(userAct.getUserId(), userAct);
        }
        ViewTeamUserSimple member = null;
        for (UserTeamRacingAct tmpUserAct : userActMap.values()) {
            if (removeUid == tmpUserAct.getUserId()) {
                continue;
            }
            member = getTeamMeberInfo(state, tmpUserAct);
            if (member != null) {
                members.add(member);
            }
        }
        return members;
    }

    private ViewTeamUserSimple getTeamMeberInfo(TeamRacingActivityState state, UserTeamRacingAct tmpUserAct) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(tmpUserAct.getUserId());
        if (worldUser == null || !worldUser.isLocalUser()) {
            LoggerService.debug("team racing world user is not exist or not local;");
            return null;
        }

        ViewTeamUserSimple viewTeamUserSimple = new ViewTeamUserSimple();
        if (worldUser.getAllianceId() > 0L) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
            if (worldAlliance != null) {
                viewTeamUserSimple.allianceFullName = worldAlliance.getName();
                viewTeamUserSimple.allianceShortName = worldAlliance.getShortName();
            }
        }
        viewTeamUserSimple.id = tmpUserAct.getUserId();
        viewTeamUserSimple.teamRacingRole = tmpUserAct.getTeamRank();
        viewTeamUserSimple.icon = worldUser.getSystemIcon();
        viewTeamUserSimple.customIcon = worldUser.getCustomIcon();
        viewTeamUserSimple.name = worldUser.getName();
        viewTeamUserSimple.teamRacingMotorMaxScore = tmpUserAct.getMaxScore();
        UserTeamRacingMotor curMotor = TeamRacingMotorService.instance.getMotorInUse(tmpUserAct.getUserId(), state.getActivityId());
        viewTeamUserSimple.teamRacingRoleOilRate = curMotor.getGrowOil();
        viewTeamUserSimple.teamRacingRoleSpeedRate = curMotor.getGrowSpeed();
        viewTeamUserSimple.teamRacingMotorLevel = curMotor.getLevel();
        viewTeamUserSimple.teamRacingMotorColor = curMotor.getColor();
        viewTeamUserSimple.iconBox = worldUser.getIconBox();
        viewTeamUserSimple.teamRacingMvp = tmpUserAct.getMvp();
        return viewTeamUserSimple;
    }

    public List<ViewTeamUserSimple> seeTeamMembersInfoByTid(long tid, TeamRacingActivityState state) {
        TeamRacingTeamInfo teamInfo = this.getTeamInfoByTid(tid, state.getActivityId());
        Assertion.isTrue(teamInfo != null, RPCErrorType.ErrorDataError, "team racing tid:{} , actId:{} not exist", tid, state.getActivityId());
        return getMemberInfos(state, teamInfo, null, 0L);
    }

    public ViewTeamRacingTeamSimple transferTeamInfoToViewSimple(TeamRacingActivityState state, TeamRacingTeamInfo teamInfo) {
        ViewTeamRacingTeamSimple viewSimple = new ViewTeamRacingTeamSimple();
        viewSimple.teamId = teamInfo.getId();
        viewSimple.teamName = teamInfo.getName();
        viewSimple.lang = teamInfo.getLanguage().id();

        viewSimple.members = getMemberInfos(state, teamInfo, null, 0L);
        viewSimple.teamScore = teamInfo.getScore();
        viewSimple.colorLimit = teamInfo.getLimitColor();
        return viewSimple;
    }

    public List<ViewTeamUserSimple> getApplyRequestByTidActId(TeamRacingActivityState state, TeamRacingTeamInfo teamInfo, long removeUid) {
        List<ViewTeamUserSimple> applyUsers = Lists.newArrayList();
        List<TeamRacingJoinRequest> applyList = TeamRacingService.instance.getApplyRequestByTid(teamInfo.getId(), state.getActivityId());
        for (TeamRacingJoinRequest req : applyList) {
            if (req.getUserId() == removeUid) {
                continue;
            }
            UserTeamRacingAct applyUserAct = TeamRacingService.instance.getUserActByUid(req.getUserId());
            if (applyUserAct == null) {
                LoggerService.debug("team racing act data not found:{}", req.getUserId());
                continue;
            }
            ViewTeamUserSimple applyUser = createViewUser(applyUserAct, state.getActivityId());
            applyUsers.add(applyUser);
        }
        return applyUsers;
    }

    public ViewTeamUserSimple createViewUser(UserTeamRacingAct userAct, long actId) {
        ViewTeamUserSimple userActView = new ViewTeamUserSimple();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userAct.getUserId());
        if (user == null)
            return null;
        ViewUserSimple message = new ViewUserSimple();
        message.id = user.getId();
        message.icon = user.getSystemIcon();
        message.customIcon = user.getCustomIcon();
        UserTeamRacingMotor motor = TeamRacingMotorService.instance.getMotorInUse(userAct.getUserId(), actId);
        if (motor == null) {
            LoggerService.debug("error , user {} motor {} no found", userAct.getUserId());
            return null;
        }
        userActView.id = userAct.getUserId();
        userActView.name = user.getName();
        userActView.teamRacingMotorColor = motor.getColor();
        userActView.teamRacingMotorLevel = motor.getLevel();
        userActView.teamRacingRole = userAct.getTeamRank();
        userActView.teamRacingMvp = userAct.getMvp();
        userActView.teamRacingRoleOilRate = motor.getGrowOil();
        userActView.teamRacingRoleSpeedRate = motor.getGrowSpeed();
        userActView.customIcon = user.getCustomIcon();
        userActView.icon = user.getSystemIcon();

        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if (allianceInfo != null) {
            userActView.allianceFullName = allianceInfo.getName();
            userActView.allianceShortName = allianceInfo.getShortName();
        }
        return userActView;
    }

    public int getFightNum(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserTeamRacingAct userAct = this.refreshAct(user);
        return userAct == null ? 0 : userAct.getFightNum();
    }

    public List<ViewTeamRacingTeam> getApplyViewTeamListByMyUid(TeamRacingActivityState state, long userId) {
        List<ViewTeamRacingTeam> list = Lists.newArrayList();
        List<TeamRacingJoinRequest> applyList = this.getApplyRequestListByUid(userId, state.getActivityId());
        for (TeamRacingJoinRequest applyReq : applyList) {
            TeamRacingTeamInfo teamInfo = getTeamInfoByTid(applyReq.getTeamId(), state.getActivityId());
            if (teamInfo == null) {
                LoggerService.debug("team racing uid {} get applyList team {} no exist", userId, applyReq.getTeamId());
                continue;
            }
            ViewTeamRacingTeam teamView = this.transferTeamInfoToView(state, teamInfo, null, 0l);
            if (teamView != null) {
                list.add(teamView);
            }
        }
        return list;
    }

    public Map<Long, UserTeamRacingAct> getUserActMapByTeamId(long teamId, long activityId) {
        Map<Long, UserTeamRacingAct> map = Maps.newHashMap();
        String sql = "select * from " + UserTeamRacingAct.EntryTableName + " where team_id = ? and activity_id = ?";
        List<UserTeamRacingAct> userActList = this.storageManager.getDbTool().queryList(sql, UserTeamRacingAct.class, new Object[]{teamId, activityId});
        for (UserTeamRacingAct userAct : userActList) {
            List<UserTeamRacingAct> userTeamRacingActs = this.storageManager.query(UserTeamRacingAct.class, userAct.getUserId());
            for (UserTeamRacingAct tmpUserAct : userTeamRacingActs) {
                if (tmpUserAct.getActivityId() == activityId) {
                    map.put(tmpUserAct.getUserId(), tmpUserAct);
                    break;
                }
            }
            /*if (userTeamRacingAct == null) {
                //处理玩家跳服后找不到用户活动数据的情况
                LoggerService.debug("team racing getUserActMapByTeamId error! can not find UserTeamRacingAct info! teamId={}, activityId={}, uid={}", teamId,
                        activityId, userAct.getUserId());
            } else {
                map.put(userTeamRacingAct.getUserId(), userTeamRacingAct);
            }*/
        }
        return map;
    }

    public UserTeamRacingAct findTeamLeader(TeamRacingActivityState act, Map<Long, UserTeamRacingAct> userActMap) {
        for (UserTeamRacingAct t : userActMap.values()) {
            if (t.getTeamRank() == 1) {
                return t;
            }
        }
        //这个一般在此就找到了leader了
        /*if (!act.isMatch()) {
            for (UserTeamRacingAct t : userActMap.values()) {
                return t;
            }
        }*/
        return null;
    }

    public UserTeamRacingAct getLeader(TeamRacingActivityState state, Collection<UserTeamRacingAct> userActs) {
        for (UserTeamRacingAct userAct : userActs) {
            if (userAct.getTeamRank() == 1) {
                return userAct;
            }
        }
        //同上面的方法实现
        /*for (UserTeamRacingAct m : userActs) {
            if (!state.isMatch()) {
                return m;
            }
        }*/
        return null;
    }

    public int getTeamApplyNum(long userId, long activityId) {
        String sql = "select * from " + TeamRacingJoinRequest.EntryTableName + " where user_id = ? and activity_id = ?";
        List<TeamRacingJoinRequest> requests = this.storageManager.getDbTool().queryList(sql, TeamRacingJoinRequest.class, new Object[]{userId, activityId});
        return requests.size();
    }

    public boolean getTeamApplyFlayByUidAndTid(long userId, long activityId, long teamId) {
        String sql = "select * from " + TeamRacingJoinRequest.EntryTableName + " where user_id = ? and activity_id = ?";
        List<TeamRacingJoinRequest> requests = this.storageManager.getDbTool().queryList(sql, TeamRacingJoinRequest.class, new Object[]{userId, activityId});
        for (TeamRacingJoinRequest request : requests) {
            if (request.getTeamId() == teamId) {
                return false;
            }
        }
        return true;
    }

    public TeamRacingJoinRequest getApplyReqByTidAndUid(long teamId, long userId, long activityId) {
        List<TeamRacingJoinRequest> requests = this.storageManager.query(TeamRacingJoinRequest.class, userId);
        for (TeamRacingJoinRequest req : requests) {
            if (req.getTeamId() == teamId && req.getActivityId() == activityId) {
                return req;
            }
        }

        /*String sql = "select * from " + TeamRacingJoinRequest.EntryTableName + " where team_id = ? and user_id = ? and activity_id = ?";
        List<TeamRacingJoinRequest> requests = this.storageManager.getDbTool().queryList(sql, TeamRacingJoinRequest.class, new Object[]{teamId, userId, activityId});*/
        return /*requests.size() > 0 ? requests.get(0) :*/ null;
    }

    public List<TeamRacingJoinRequest> getApplyRequestListByUid(long userId, long activityId) {
        List<TeamRacingJoinRequest> requests = this.storageManager.query(TeamRacingJoinRequest.class, userId);
        List<TeamRacingJoinRequest> rets = Lists.newArrayList();
        for (TeamRacingJoinRequest req : requests) {
            if (req.getActivityId() == activityId) {
                rets.add(req);
            }
        }
        return rets;
        /*String sql = "select * from " + TeamRacingJoinRequest.EntryTableName + " where user_id = ? and activity_id = ?";
        List<TeamRacingJoinRequest> requests = this.storageManager.getDbTool().queryList(sql, TeamRacingJoinRequest.class, new Object[]{userId, activityId});
        return requests;*/
    }

    public List<TeamRacingJoinRequest> getApplyRequestByTid(long teamId, long activityId) {
        String sql = "select * from " + TeamRacingJoinRequest.EntryTableName + " where team_id = ? and activity_id = ?";
        return this.storageManager.getDbTool().queryList(sql, TeamRacingJoinRequest.class, new Object[]{teamId, activityId});
    }

    public boolean isTeamLeader(TeamRacingActivityState state, UserTeamRacingAct userAct) {
        if (state.isMatch() || state.isFight()) {
            return userAct.getTeamRank() == 1;
        }
        return false;
    }

    public TeamRacingTeamInfo getTeamInfoByTid(long teamId, long activityId) {
        return this.storageManager.get(TeamRacingTeamInfo.class, teamId, null);
    }

    public List<TeamRacingTeamInfo> getTeamInfosScoreBigThanBaseScore(long activityId) {
        String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where activity_id  = ?";
        return this.storageManager.getDbTool().queryList(sql, TeamRacingTeamInfo.class, new Object[]{activityId});
    }

    public TeamRacingTeamInfo getTeamInfoByName(String name, long activityId) {
        String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where activity_id = ? and name = ?";
        List<TeamRacingTeamInfo> requests = this.storageManager.getDbTool().queryList(sql, TeamRacingTeamInfo.class, new Object[]{activityId, name});
        return requests.size() > 0 ? requests.get(0) : null;
    }

    public int getHangUpTimeLeft(long userId) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || !state.isMatch()) {
            return -1;
        }
        TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
        UserTeamRacingAct userAct = this.getUserActByUid(userId);
        if (userAct.getHangUpTime() == 0) {
            return -1;
        }
        return (int) Math.max(0, (userAct.getHangUpTime() + conf.getHangUpTime() / conf.getHangUpCnt() - Time.nowLong()) / Time.Second);
    }


    public int getTrapMojo(UserInfo user) {
        int trapMojo = 0;
        UserTeamRacingAct userAct = TeamRacingService.instance.refreshAct(user);
        if (userAct != null) {
            TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
            if (conf != null) {
                trapMojo = conf.getCatchConfs().get(2).getCost(userAct.getDailyMojoTrap()).getCount();
            }
        }
        return trapMojo;
    }

    public List<UserTeamRacingAct> getUserActsByActId(long activityId) {
        String sql = "select * from " + UserTeamRacingAct.EntryTableName + " where activity_id = ?";
        List<UserTeamRacingAct> allUserActs = this.storageManager.getDbTool().queryList(sql, UserTeamRacingAct.class, new Object[]{activityId});
        return allUserActs;
    }

    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList();
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            return list;
        }
        TeamRacingActivityConf activityConf = TeamRacingActivityManager.instance.getCurActConf();
        if(!activityConf.getBase().isValid()){
            return list;
        }
        UserTeamRacingAct userAct = this.getUserActByUid(user.getId());
        if (userAct == null) {
            return list;
        }
        if (userAct.getHangUpCnt() > 0) {
            if(state.isMatch()) {
                list.add(state.getActivityId());
                list.add(1l);
                LoggerService.debug("uid {} team racing add hang up reward", user.getId());
            }
            return list;
        } else {
            TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
            List<ViewTeamRacingLvlRwd> lvlRewards = TeamRacingService.instance.getLvlRwdsView(user.getId(), actConf);
            for (ViewTeamRacingLvlRwd lvlR : lvlRewards) {
                if (lvlR.status == 1) {
                    list.add(state.getActivityId());
                    list.add(1l);
                    LoggerService.debug("uid {} team racing add motor lvl reward", user.getId());

                    return list;
                }
            }
            TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());
            if (actConf == null || teamInfo == null) {
                return list;
            }


            List<ViewTeamScoreRwd> scoreRewards = TeamRacingService.instance.getTeamScoreRwdsView(userAct, actConf);
            for (ViewTeamScoreRwd lvlR : scoreRewards) {
                if (lvlR.status == 1) {
                    list.add(state.getActivityId());
                    list.add(1l);
                    LoggerService.debug("uid {} team racing add team score lvl reward", user.getId());

                    return list;
                }
            }
        }
        return list;
    }
    //********************************************************************以下为记录用户的积分获得log**********************************
    public void recoredScoreLog(UserTeamRacingAct userAct, int score) {
        List<UserTeamRacingScoreLog> curList = getUserTeamRacingScoreLogs(userAct);
        UserTeamRacingScoreLog scoreLog = new UserTeamRacingScoreLog();
        scoreLog.setActivityId(userAct.getActivityId());
        scoreLog.setRunIdx(curList.size() + 1);
        scoreLog.setRunScore(score);
        scoreLog.setUserId(userAct.getUserId());
        this.storageManager.create(scoreLog);
    }

    private List<UserTeamRacingScoreLog> getUserTeamRacingScoreLogs(UserTeamRacingAct userAct) {
        List<UserTeamRacingScoreLog> scoreList = this.storageManager.query(UserTeamRacingScoreLog.class, userAct.getUserId());
        List<UserTeamRacingScoreLog> curList = Lists.newArrayList();
        for (UserTeamRacingScoreLog scoreLog : scoreList) {
            if (scoreLog.getActivityId() == userAct.getActivityId()) {
                curList.add(scoreLog);
            }
        }
        return curList;
    }

    public List<UserTeamRacingScoreLog> getUserTeamRacingScoreLogsByOrder(UserTeamRacingAct userAct) {
        String sql = "select * from " + UserTeamRacingScoreLog.EntryTableName + " where user_id = ? and activity_id = ? order by run_idx asc";
        List<UserTeamRacingScoreLog> scoreLogs = this.storageManager.getDbTool().queryList(sql, UserTeamRacingScoreLog.class, new Object[]{userAct.getUserId(),
                userAct.getActivityId()});
        return scoreLogs;
    }

    //********************************************************************以上为记录用户的积分获得log**********************************

    //********************************************************************以下 后续队伍操作***************************************************
    public void delMemberNumApplyChanged(TeamRacingTeamInfo myTeamInfo, TeamRacingActivityConf actConf, boolean isAdd) {
        myTeamInfo.setMemberNum(myTeamInfo.getMemberNum() + (isAdd ? 1 : -1));
        TeamRacingService.instance.updateTeam(myTeamInfo);
    }
    //********************************************************************以上 后续队伍操作***************************************************


    //********************************************************************以下为搜索推荐加入的部分********************************************
    public List<TeamRacingTeamInfo> searchTeamOfOurAllianceForShow(UserInfo user, long actId, int num) {
        long alliId = user.getAllianceId();
        if (alliId > 0) {
            String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where activity_id = ? and member_num < ? and alli_id = ? order by " +
                    " total_color desc, total_lv desc,member_num desc ";
            return this.storageManager.getDbTool().queryList(sql, TeamRacingTeamInfo.class, new Object[]{actId, num, alliId});
        }
        return Lists.newArrayList();
    }

    public List<TeamRacingTeamInfo> searchTeamForShow(UserInfo user, long actId, int num) {
        String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where  activity_id = ? and member_num < ? and language= ?  order by  " +
                "total_color desc, total_lv desc,member_num desc";
        List<TeamRacingTeamInfo> teams = this.storageManager.getDbTool().queryList(sql, TeamRacingTeamInfo.class, new Object[]{actId, num,
                user.getLanguage().id()});
        return teams;
    }

    public List<TeamRacingTeamInfo> searchOtherTeamForShow(long actId, int num) {
        String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where activity_id = ? and member_num < ? order by total_color desc, " +
                "total_lv desc,member_num desc ";
        List<TeamRacingTeamInfo> teams = this.storageManager.getDbTool().queryList(sql, TeamRacingTeamInfo.class, new Object[]{actId, num});
        return teams;
    }

    public List<TeamRacingTeamInfo> searchTeamByKeywordForShow(long actId, int num, String keyword) {
        String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where  activity_id = ? and member_num < ? and name like '%" + keyword
                + "%' order by total_color desc, total_lv desc, member_num desc ";
        List<TeamRacingTeamInfo> teams = this.storageManager.getDbTool().queryList(sql, TeamRacingTeamInfo.class, new Object[]{actId,
                num});
        return teams;
    }

    public List<TeamRacingTeamInfo> searchTeamByKeywordJustForShow(long actId, String keyword) {
        String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where  activity_id = ? and name like '%" + keyword + "%' order by member_num desc ";
        List<TeamRacingTeamInfo> teams = this.storageManager.getDbTool().queryList(sql, TeamRacingTeamInfo.class, new Object[]{actId});
        return teams;
    }
    //********************************************************************以上为搜索推荐加入的部分********************************************

    //********************************************************************以下为奖励检测发邮件部分********************************************
    public void checkRewardUnTake() {
        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf == null) {
            LoggerService.debug("team racing act not open");
            return;
        }

        List<UserTeamRacingAct> userActs = this.getUserActsByActId(actConf.getId());
        LoggerService.debug("UserTeamRacingAct size is {}", userActs.size());
        List<TeamRacingTeamInfo> teamInfos = this.getTeamInfosScoreBigThanBaseScore(actConf.getId());
        Map<Long, TeamRacingTeamInfo> teamMap = Maps.newHashMap();

        long beginScore = actConf.getTeamScoreRewardConfs().firstKey();
        LoggerService.debug("team racing check team score reward first conf value:{}", beginScore);
        for (TeamRacingTeamInfo tmpTeamInfo : teamInfos) {
            if (tmpTeamInfo.getScore() >= beginScore) {
                teamMap.put(tmpTeamInfo.getId(), tmpTeamInfo);
            }
        }

        Map<Long, Integer> uidMaxMotorLvMap = TeamRacingMotorService.instance.getUidMaxMotorLvMap(actConf.getId());
        for (UserTeamRacingAct userAct : userActs) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userAct.getUserId());
            if (worldUser == null) {
                LoggerService.debug("team racing send untake reward error, user is null");
                continue;
            }
            checkUntakeAndTake(userAct, actConf, teamMap, uidMaxMotorLvMap);
        }

    }

    /**
     * 单用户发送部分
     *
     * @param userAct
     * @param actConf
     */
    public void checkUntakeAndTake(UserTeamRacingAct userAct, TeamRacingActivityConf actConf,
                                   Map<Long, TeamRacingTeamInfo> teamMap, Map<Long, Integer> uidMaxMotorLvMap) {
        if (actConf != null && userAct != null) {
            Integer maxLvl = uidMaxMotorLvMap.get(userAct.getUserId());
            List<Reward> rwds = Lists.newArrayList();
            boolean needUpdateUserAct = false;
            if (maxLvl != null) {
                //处理等级里程碑未领奖励
                for (int lvl : actConf.getLevelRewardConfs().keySet()) {
                    if (lvl <= maxLvl) {
                        if (!userAct.hasRewardLvl(lvl)) {
                            userAct.takeRewardLvl(lvl);
                            needUpdateUserAct = true;
                            for (Reward rwd : actConf.getLevelRewardConfs().get(lvl).getRwds()) {
                                RewardUtil.combine(rwds, rwd.clone());
                            }
                        }
                    } else {
                        break;
                    }
                }
            }

            if (teamMap.get(userAct.getTeamId()) != null) {
                //处理队伍积分里程碑未领奖励
                List<ViewTeamScoreRwd> scoreRwds = TeamRacingService.instance.getTeamScoreRwdsView(userAct, teamMap.get(userAct.getTeamId()).getScore(),
                        actConf);
                for (ViewTeamScoreRwd scoreRwd : scoreRwds) {
                    if (scoreRwd.status == 1) {
                        userAct.takeTeamScoreReward(scoreRwd.score);
                        needUpdateUserAct = true;
                        for (Reward rwd : scoreRwd.rwds) {
                            RewardUtil.combine(rwds, rwd.clone());
                        }
                    }
                }
            }
            if (needUpdateUserAct) {
                TeamRacingService.instance.updateUserActivity(userAct);
                LoggerService.debug("user {} send team racing untake rewards {}", userAct.getUserId(), rwds);
                TeamRacingActivityManager.sendTeamRacingUntakeRewardMail(userAct.getUserId(), actConf, "110", "111", Lists.newArrayList(), rwds);
            }
        }
    }
    //********************************************************************以上为奖励检测发邮件部分********************************************

    //********************************************************************以下为top10邮件部分********************************************

    /**
     * 生成标本邮件
     *
     * @param conf
     * @param datas
     */
    public void top10BroadcastMail(TeamRacingActivityConf conf, String[] datas) {
        BroadcastMail broadcast = new BroadcastMail();
        //以下Id仅为了占位
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(conf.getBase().getEndTime()+ conf.getShowSeconds());
        broadcast.setMailType(GameEnums.MailType.TeamRacingTop10Mail);

        Map<String, String> extData = new HashMap<>();
        extData.put("aid", String.valueOf(conf.getBase().getId()));
        extData.put("datas", JsonUtils.toString(datas));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    /**
     * 真实对用户的发送操作
     *
     * @param user
     * @param extraData
     */
    public static void sendRankMail(UserInfo user, Map<String, String> extraData) {
        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf == null || extraData == null || extraData.get("datas") == null) {
            LoggerService.debug("team racing act not exists or something is null");
            return;
        }
        String dataStr = extraData.get("datas");
        List<String> datas = (List<String>) JsonUtils.fromStringToList(dataStr);
        if (datas.size() < 30) {
            LoggerService.debug("team racing rank data not enough");
            return;
        }
        String title = actConf.getBase().getl10nTextNull(TeamRacingActivityConf.top10TitleId, user.getLanguage());
        String content = actConf.getBase().getl10nTextNull(TeamRacingActivityConf.top10ContentId, user.getLanguage(), datas.get(0), datas.get(1), datas.get(2),
                datas.get(3), datas.get(4), datas.get(5),
                datas.get(6), datas.get(7), datas.get(8), datas.get(9), datas.get(10), datas.get(11), datas.get(12), datas.get(13), datas.get(14), datas.get(15), datas.get(16), datas.get(17), datas.get(18), datas.get(19),
                datas.get(20), datas.get(21), datas.get(22), datas.get(23), datas.get(24), datas.get(25), datas.get(26), datas.get(27), datas.get(28),
                datas.get(29));

        TeamRacingTop10Mail mail = new TeamRacingTop10Mail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(GameEnums.MailType.TeamRacingTop10Mail);
        mail.setActivityId(actConf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createNewMail(mail);
    }


    public void top10UserBroadcastMail(TeamRacingActivityConf conf, String[] datas) {
        BroadcastMail broadcast = new BroadcastMail();
        //以下Id仅为了占位
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(conf.getBase().getEndTime() + conf.getShowSeconds());
        broadcast.setMailType(GameEnums.MailType.UserTeamRacingTop10Mail);

        Map<String, String> extData = new HashMap<>();
        extData.put("aid", String.valueOf(conf.getBase().getId()));
        extData.put("datas", JsonUtils.toString(datas));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    public static void sendUserGlobalTop10Mail(UserInfo user, Map<String, String> extraData) {
        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf == null || extraData == null || extraData.get("datas") == null) {
            LoggerService.debug("user team racing act not exists or something is null");
            return;
        }
        String dataStr = extraData.get("datas");
        List<String> datas = (List<String>) JsonUtils.fromStringToList(dataStr);
        if (datas.size() < 10) {
            LoggerService.debug("user team racing rank data not enough");
            return;
        }
        String title = actConf.getBase().getl10nTextNull("210", user.getLanguage());
        String content = actConf.getBase().getl10nTextNull("211", user.getLanguage(), datas.get(0), datas.get(1), datas.get(2),
                datas.get(3), datas.get(4), datas.get(5),
                datas.get(6), datas.get(7), datas.get(8), datas.get(9));

        UserTeamRacingTop10Mail mail = new UserTeamRacingTop10Mail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(GameEnums.MailType.UserTeamRacingTop10Mail);
        mail.setActivityId(actConf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createNewMail(mail);
    }


    //********************************************************************以上为top10邮件部分********************************************

    //********************************************************************以下为打点需求************************************************************************

    /**
     * 跑车日志
     *
     * @param userAct
     * @param state
     * @param score   activityid	组队付费活动id	value1
     *                serverid	玩家服务器id	数据库的服号
     *                user_id	玩家uid	user_id
     *                ts	时间戳	timestamp
     *                points	积分	value2
     */
    public void addFightLog(UserTeamRacingAct userAct, TeamRacingActivityState state, long score, UserTeamRacingMotor userMotor) {
        try {
            RewardLog log = new RewardLog(0, userMotor.getLevel(), userMotor.getColor(), String.valueOf(userAct.getActivityId()),
                    String.valueOf(score), String.valueOf(userMotor.getOil()), String.valueOf(userMotor.getSpeed()));
            log.setLogName("team_racing_running");
            RequestContext.addRewardLog(userAct.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add team racing running score error!");
        }
    }

    /**
     * 抽到车辆的日志
     * @param userAct
     * @param motor   activityid	组队付费活动id	value1
     *                serverid	玩家服务器id	数据库的服号
     *                user_id	玩家uid	user_id
     *                type	抽奖类型（高级抽/普通抽/黄金抽）	gid
     *                confId 抽到的对应品质的ID
     *                ts	时间戳	timestamp
     *                times	抽奖次数	value2
     *                quality	产出的车辆品质(S/A/B/C/M/O）	value3
     *                count	产出的对应quality的物品数量	value4
     */
    public void addTrapMotorGetLog(UserTeamRacingAct userAct, UserTeamRacingMotor motor, int type, int confId) {
        try {
            RewardLog log = new RewardLog(type, 0, confId, String.valueOf(userAct.getActivityId()), String.valueOf(1), String.valueOf(motor.getColor()),
                    String.valueOf(1));
            log.setLogName("team_racing_trap_motor_get");
            RequestContext.addRewardLog(userAct.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add team racing trap motor get error!");
        }
    }

    /**
     * @param actId
     * @param motor
     * @param type
     * @param confId
     */
    public void addTrapMotorDecomposeLog(long actId, UserTeamRacingMotor motor, int type, int confId) {
        try {
            RewardLog log = new RewardLog(type, 0, confId, String.valueOf(actId), String.valueOf(1), String.valueOf(motor.getColor()),
                    String.valueOf(1));
            log.setLogName("team_racing_trap_motor_decompose");
            RequestContext.addRewardLog(motor.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add team racing trap motor decompose error!");
        }
    }

    /**
     * 用户发奖的日志,仅记录名次等关键数据
     * @param userAct
     * @param rankNum
     * @param memberNum
     * @param score     activityid	组队付费活动id	value1
     *                  serverid	玩家服务器id	数据库的服号
     *                  user_id	玩家uid	user_id
     *                  teamID	队伍id	value2
     *                  number	队伍成员数量	value3
     *                  points	队伍积分	value4
     *                  rank	队伍排名	count:排名数
     */
    public void addRankRewardLog(UserTeamRacingAct userAct, int rankNum, int memberNum, long score) {
        try {
            RewardLog log = new RewardLog(0, 0, rankNum, String.valueOf(userAct.getActivityId()), String.valueOf(userAct.getTeamId()), String.valueOf(memberNum),
                    String.valueOf(score));
            log.setLogName("team_racing_rank_reward");
            RequestContext.addRewardLog(userAct.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add team racing rank reward get error!");
        }
    }

    public void addUserScoreRankRewardLog(long userId, long activityId, int rankNum, long score) {
        try {
            RewardLog log = new RewardLog(0, 0, rankNum, String.valueOf(activityId), String.valueOf(score));
            log.setLogName("user_team_racing_rank_reward");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add user team racing rank reward get error!");
        }
    }

    //********************************************************************以上为打点需求************************************************************************

    //********************************************************************以下等级奖励,队伍分值奖励**************************************************************

    /**
     * 针对用户最高车辆等级的阶段里程碑奖励
     *
     * @param userId
     * @param conf
     * @return
     */
    public List<ViewTeamRacingLvlRwd> getLvlRwdsView(long userId, TeamRacingActivityConf conf) {
        int maxPetLvl = TeamRacingMotorService.instance.getUserMotorMaxLvl(userId, conf.getId());
        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(userId);
        List<ViewTeamRacingLvlRwd> list = Lists.newArrayList();
        for (Map.Entry<Integer, TeamRacingLvRewardConf> ent : conf.getLevelRewardConfs().entrySet()) {
            ViewTeamRacingLvlRwd view = new ViewTeamRacingLvlRwd();
            view.lvl = ent.getKey();
            TeamRacingLvRewardConf rewardConf = ent.getValue();
            view.icon = rewardConf.getIcon();
            view.rwds = rewardConf.getRwds();
            view.isNew = rewardConf.isNew();
            view.status = 0;
            if (maxPetLvl >= ent.getKey()) {
                view.status = 1;
            }
            if (userAct.hasRewardLvl(ent.getKey())) {
                view.status = 2;
            }
            list.add(view);
        }
        return list;
    }

    public List<ViewTeamScoreRwd> getTeamScoreRwdsView(UserTeamRacingAct userAct, TeamRacingActivityConf conf) {
        TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), userAct.getActivityId());
        long teamScore = teamInfo != null ? teamInfo.getScore() : 0;
        List<ViewTeamScoreRwd> list = Lists.newArrayList();
        for (Map.Entry<Integer, List<Reward>> ent : conf.getTeamScoreRewardConfs().entrySet()) {
            ViewTeamScoreRwd view = new ViewTeamScoreRwd();
            view.score = ent.getKey();
            view.rwds = ent.getValue();
            view.status = 0;
            if (teamScore >= ent.getKey()) {
                view.status = 1;
            }
            if (userAct.hasTeamScoreReward(ent.getKey())) {
                view.status = 2;
            }
            list.add(view);
        }
        return list;
    }

    public List<ViewTeamScoreRwd> getTeamScoreRwdsView(UserTeamRacingAct userAct, long teamScore, TeamRacingActivityConf conf) {

        List<ViewTeamScoreRwd> list = Lists.newArrayList();
        for (Map.Entry<Integer, List<Reward>> ent : conf.getTeamScoreRewardConfs().entrySet()) {
            ViewTeamScoreRwd view = new ViewTeamScoreRwd();
            view.score = ent.getKey();
            view.rwds = ent.getValue();
            view.status = 0;
            if (teamScore >= ent.getKey()) {
                view.status = 1;
            }
            if (userAct.hasTeamScoreReward(ent.getKey())) {
                view.status = 2;
            }
            list.add(view);
        }
        return list;
    }

    //********************************************************************以上等级奖励,队伍分值奖励**************************************************************

    public RPCGmSetTeamRacingMaxScore.Response setUserMxoScore(long userId, long score) {
        RPCGmSetTeamRacingMaxScore.Response response = new RPCGmSetTeamRacingMaxScore.Response();
        response.success = true;
        LoggerService.debug("team racing set user max score uid:{} score:{}", userId, score);
        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf == null) {
            LoggerService.error("team racing no found act, time :{}", LocalDateTime.now());
            response.message = "活动不存在";
            response.success = false;
            return response;
        }
        TeamRacingActivityState state = this.getActivityState(actConf.getId());

        if (state == null) {
            LoggerService.error("team racing no found act state, time :{}, actId:{}", LocalDateTime.now(), actConf.getId());
            response.message = "活动状态不存在";
            response.success = false;
            return response;
        }
        UserTeamRacingAct userTeamRacingAct = this.getUserActByUid(userId);
        if (userTeamRacingAct == null) {
            LoggerService.error("team racing no found user act data, time :{}, actId:{}, userId:{}", LocalDateTime.now(), state.getActivityId(), userId);
            response.message = "用户的活动不存在";
            response.success = false;
            return response;
        }

        userTeamRacingAct.setMaxScore(score);
        userTeamRacingAct.setGameScore(score);

        updateUserActivity(userTeamRacingAct);

        TeamRacingTeamInfo teamInfo = this.getTeamInfoByTid(userTeamRacingAct.getTeamId(), userTeamRacingAct.getActivityId());
        Map<Long, UserTeamRacingAct> userActMap = this.getUserActMapByTeamId(userTeamRacingAct.getTeamId(), userTeamRacingAct.getActivityId());
        List<UserTeamRacingAct> userActs = Lists.newArrayList();
        for (UserTeamRacingAct tmpAct : userActMap.values()) {
            userActs.add(tmpAct);
        }

        int size = userActMap.size();
        long mvpScore = 0L;
        long mvpUid = 0L;
        for (int i = 0; i < size; i++) {
            UserTeamRacingAct userAct = userActs.get(i);
            if (i == 0) {
                mvpScore = userAct.getMaxScore();
                mvpUid = userAct.getUserId();
                userAct.setMvp(1);
                teamInfo.setMvpScore((int) userAct.getMaxScore());
                updateUserActivity(userAct);
            }
            if (userAct.getMaxScore() > mvpScore) {
                UserTeamRacingAct tmpAct = this.getUserActByUid(mvpUid);
                tmpAct.setMvp(0);
                updateUserActivity(tmpAct);
                userAct.setMvp(1);
                teamInfo.setMvpScore((int) userAct.getMaxScore());
                mvpUid = userAct.getUserId();
                updateUserActivity(userAct);
            }
        }

        updateTeam(teamInfo);

        TeamRacingActivityManager.instance.refreshGlobalScoreToCross(userId);

        LoggerService.debug("team racing set user max score finished uid:{} score:{}", userId, score);

        response.message = "设置成功";
        response.success = true;
        return response;

    }
    //********************************************************************以下:清理申请*************************************************************************

    public void clearApplyRequests() {
        this.storageManager.getDbTool().executeUpdate("delete from " + TeamRacingJoinRequest.EntryTableName, new Object[]{});
    }

    //********************************************************************以上:清理申请*************************************************************************

    //********************************************************************以下:跨服广播******************************************************************************
    public void synBroadcastToGlobal(long actId, int groupId, int sid, String value) {
        TeamRacingBroadcastS ts = new TeamRacingBroadcastS();
        ts.setActivityId(actId);
        ts.setSid(ConstantConfig.server_id);
        ts.setValue(value);
        ts.setAddTime(Time.nowInt());
        ts.setGroupId(groupId);
        this.storageManager.getWriteCrossMineDbTool().save(ts);
    }

    public List<ViewTeamRacingBroadcast> getRecentTs(long actId, int groupId) {
        List<TeamRacingBroadcastS> tss = this.storageManager.getReadCrossMineDbTool().queryList("select * from " + TeamRacingBroadcastS.EntryTableName + " " +
                        "where activity_id = ? and group_id = ? order by add_time desc " +
                        "limit 10",
                TeamRacingBroadcastS.class, new Object[]{actId, groupId});
        List<ViewTeamRacingBroadcast> res = Lists.newArrayList();
        for (TeamRacingBroadcastS ts : tss) {
            ViewTeamRacingBroadcast b = new ViewTeamRacingBroadcast();
            b.sid = ts.getSid();
            b.userName = ts.getValue();
            res.add(b);
        }

        return res;
    }

    //********************************************************************以上:跨服广播******************************************************************************
    //********************************************************************以下:查询新加排行**************************************************************************
    public List<UserTeamRacingGlobalScore> queryUserScoreRankFromDb(long activityId, int groupId, int count) {
        JdbcDBTool dbtool = null;
        String sql = "";
        Object[] params = null;

        sql = "select * from " + UserTeamRacingGlobalScore.EntryTableName + " where activity_id=?  and group_id=? and score > 0 order by score desc, add_time asc";
        params = new Object[]{activityId, groupId};
        dbtool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        if (count > 0) {
            sql = sql + " limit " + count;
        }

        List<UserTeamRacingGlobalScore> scores = dbtool.queryList(sql, UserTeamRacingGlobalScore.class, params);
        return scores;
    }

    public List<UserTeamRacingGlobalScore> getUserGlobalScores(long userId, long activityId) {
        JdbcDBTool readDbTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        List<UserTeamRacingGlobalScore> list = readDbTool.queryList("select * from " + UserTeamRacingGlobalScore.EntryTableName + " where user_id=? and activity_id=?",
                UserTeamRacingGlobalScore.class, new Object[]{userId, activityId});
        return list;
    }

    public void saveOrUpdateUserTeamRacingGlobalScore(boolean update, UserTeamRacingGlobalScore scoreRecord) {
        JdbcDBTool writeDbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
        if (update) {
            writeDbTool.update(scoreRecord);
        } else {
            writeDbTool.save(scoreRecord);
        }
    }

    public void updateActivityUserScoreRankStateWhenSuccess() {
        TeamRacingActivityState actState = getActivityState(TeamRacingActivityManager.instance.getCurrentActivityId());
        if (actState == null) {
            LoggerService.debug("team racing {} act state is not exist.", TeamRacingActivityManager.instance.getCurrentActivityId());
        } else {
            actState.setIsSendUserScoreRankRwds(1);
            actState.setUpdateTime(Time.nowInt());
            updateActivityState(actState);
        }
    }

    public int getUserScoreRankNum(UserTeamRacingAct userAct, TeamRacingActivityConf actConf) {
        if (userAct == null || userAct.getMaxScore() < actConf.getPersonRankMinScore()) {
            return -1;
        }

        String sql = "select count(*) from " + UserTeamRacingGlobalScore.EntryTableName + " where activity_id=? and group_id=? and (score > ? or (score = ? and add_time < ?)) ";
        JdbcDBTool dbtool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        int rank = dbtool.getJdbcTemplate().queryForInt(sql, new Object[]{actConf.getBase().getId(), actConf.getGroupId(), userAct.getMaxScore(), userAct.getMaxScore(), userAct.getRefeshTimeInt()});

        rank += 1;

        LoggerService.debug("User team racing score:select count(*) from {} where activity_id={} and group_id={} and (score > {} or (score = {} and add_time < {})) ,result = {}",
                UserTeamRacingGlobalScore.EntryTableName, actConf.getBase().getId(), actConf.getGroupId(), userAct.getMaxScore(), userAct.getMaxScore(),
                userAct.getRefeshTimeInt(), rank);
        return rank;
    }
    //*********************************************************************以上:查询新加排行**************************************************************************

    //********************************************************************以下为测试接口,请不要主动调用***********************************************************
    public void testDeleteActivityState(TeamRacingActivityState state) {
        this.storageManager.delete(state);
        TeamRacingActivityManager.instance.setCurActivityState(null);
    }

    private void testDeleteAllGetLvlRewardRecords() {
        String sql = "update " + UserTeamRacingAct.EntryTableName + " set lvl_rwds = '',team_score_rwds = ''";
        this.storageManager.getDbTool().executeUpdate(sql, new Object[]{});
    }

    public void testDeleteActivitySendRewardState(TeamRacingActivityState state, int type) {
        switch (type) {
            case 1:
                state.setIsSendReward(0);
                state.setIsSendRewardAllSuccess(0);
                break;
            case 2:
                state.setIsSendUserScoreRankRwds(0);
                state.setIsSendRewardAllSuccess(0);
                break;
            case 3:
                state.setIsSendRewardAllSuccess(0);
                testDeleteAllGetLvlRewardRecords();
                state.setIsSendLvlReward(0);
                break;
            default:
                break;
        }
        TeamRacingActivityManager.instance.setCurActivityState(state);
        TeamRacingService.instance.updateActivityState(state);
    }

    public int testSetMotorExp(long userId, int targetExp) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            return -1;
        }
        UserTeamRacingMotor motor = TeamRacingMotorService.instance.getMotorInUse(userId, state.getActivityId());

        motor.setXp(targetExp);

        return TeamRacingMotorService.instance.updateMotor(TeamRacingActivityManager.instance.getCurActConf(), targetExp, 1, motor);
    }
    //********************************************************************以上为测试接口,请不要主动调用***********************************************************

    //********************************************************************以下 活动数据清理相关************************************************/

    public void onBootstrap() {
        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf != null) {
            if (actConf.getExecClearCrossServerId() == ConstantConfig.server_id) {
                ScheduleEventManager.instance.submitWithFixedDelay(new TeamRacingClearOutOfDateGlobalScoreEvent(), 0, Time.Minute);
                LoggerService.debug("team racing auto clear event started , server sid is :{}, actId is :{}", ConstantConfig.server_id, actConf.getId());
            } else {
                LoggerService.debug("team racing auto clear event not start , server sid is :{}, require sid is :{}, actId is :{}", ConstantConfig.server_id, actConf.getExecClearCrossServerId(),
                        actConf.getId());
            }
        }

    }

    public List<Long> getCurActIds() {
        String sql = "select * from " + TeamRacingActivityState.EntryTableName;
        List<TeamRacingActivityState> actStates = this.storageManager.getDbTool().queryList(sql, TeamRacingActivityState.class, new Object[]{});
        List<Long> actIds = Lists.newArrayList();
        for (TeamRacingActivityState state : actStates) {
            if (!actIds.contains(state.getActivityId())) {
                actIds.add(state.getActivityId());
            }
        }
        Collections.sort(actIds);
        return actIds;
    }

    public void delOutOfDateUserData(long minActId, long maxActId) {
        String whereParams = " where activity_id >= " + minActId + " and activity_id < " + maxActId;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        String sql = "delete from " + UserTeamRacingAct.EntryTableName + whereParams;
        int delNum = dbTool.executeUpdate(sql, new Object[]{});

        String delMotor = "delete from " + UserTeamRacingMotor.EntryTableName + whereParams;
        int delMotorNum = dbTool.executeUpdate(delMotor, new Object[]{});

        String delTeam = "delete from " + TeamRacingTeamInfo.EntryTableName + whereParams;
        int delTeamNum = dbTool.executeUpdate(delTeam, new Object[]{});

        String delScoreLog = "delete from " + UserTeamRacingScoreLog.EntryTableName + whereParams;
        int delLogNum = dbTool.executeUpdate(delScoreLog, new Object[]{});

        String delStateLog = "delete from " + TeamRacingActivityState.EntryTableName + whereParams;
        int delStateNum = dbTool.executeUpdate(delStateLog, new Object[]{});

        LoggerService.debug("team racing clear out of date local data deal nums, act:{}, motor:{}, team:{}, log:{},delStateNum:{}", delNum, delMotorNum, delTeamNum, delLogNum, delStateNum);
    }


    //********************************************************************以上 活动数据清理相关************************************************/
}