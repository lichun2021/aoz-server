package com.camelgames.doomsdayserver.service.activity.common.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.teamracing.*;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.teamracing.TeamRacingRankRewardMail;
import com.camelgames.doomsdayserver.bean.mail.teamracing.TeamRacingUntakeRewardMail;
import com.camelgames.doomsdayserver.bean.mail.teamracing.UserTeamRacingRankRewardMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingRankRewardConf;
import com.camelgames.doomsdayserver.configs.teamracing.UserScoreRankRewardConf;
import com.camelgames.doomsdayserver.cross.bean.teamracing.TeamRacingGlobalScore;
import com.camelgames.doomsdayserver.cross.bean.teamracing.UserTeamRacingGlobalScore;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewPersonalTeamRacingBroadcast;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamUserSimple;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.teamracing.*;
import com.camelgames.doomsdayserver.service.*;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.effects.IconBoxEffect19Processor;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingMotorService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import org.jboss.netty.util.internal.ConcurrentHashMap;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;


/**
 * @Title: TeamRacingActivityManager
 * @ClassName: com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager.java
 * @Description: 组队竞赛活动管理器
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-09
 */
public class TeamRacingActivityManager extends ActivityManager implements ActivityItemInterface {

    public static TeamRacingActivityManager instance;

    public TeamRacingActivityManager() {
        instance = this;
    }

    public static final int CURRENT_ACTIVITY_CACHE_RANK_COUNT = 300;//当前活动排名列表显示的数量

    public static final int CURRENT_CACHE_USER_SCORE_RANK_NUM = 300;//当前活动排名用户列表显示的数量

    private static int isSendToOnline = 0;

    public static boolean isNeedClearAll = true;

    public static boolean isInit = false;
    public static LocalDateTime tickStartDateTime;

    protected TeamRacingActivityConf currentActivity;

    protected TeamRacingActivityState curActivityState;//全服唯一标识活动状态数据

    private static boolean isLoadHisActIds = false;

    public static boolean isNeedCheck = true;

    private List<Long> hisActIds = Lists.newArrayList();

    ConcurrentHashMap<Long, List<TeamRacingGlobalScore>> rankCacheMap = new ConcurrentHashMap<>();
    private long lastRankRefreshTime = 0;

    private final List<TeamRacingTeamInfo> crossTeamInfos = new ArrayList<>();

    private final List<TeamRacingTeamInfo> selfTeamInfos = Lists.newArrayList();

    public List<TeamRacingTeamInfo> getCrossTeamInfos() {
        return crossTeamInfos;
    }

    public List<TeamRacingTeamInfo> getSelfTeamInfos() {
        return selfTeamInfos;
    }

    private boolean checkRefreshInterval() {
        long refreshInterval = SystemConfigService.instance.getTeamRacingLoadRangingIntervalSecond() * Time.Second;
        long now = Time.nowLong();
        if (now - lastRankRefreshTime <= refreshInterval) {
            return true;
        }
        lastRankRefreshTime = now;
        return false;
    }

    ConcurrentHashMap<Long, List<UserTeamRacingGlobalScore>> userRankCacheMap = new ConcurrentHashMap<>();
    private long lastUserRankRefreshTime = 0;

    private boolean checkUserScoreRankRefreshInterval() {
        long refreshInterval = SystemConfigService.instance.getTeamRacingLoadRangingIntervalSecond() * Time.Second;
        long now = Time.nowLong();
        if (now - lastUserRankRefreshTime <= refreshInterval) {
            return true;
        }
        lastUserRankRefreshTime = now;
        return false;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.TeamRacing;
    }

    private void addClearOutOfDateEvent(ActivityBaseConf newConf) {
        long now = Time.nowLong();
        long delay = Math.max(0, newConf.getEndTime() * Time.Second - now + 1 * Time.Minute);
        if (delay > 0L) {
            LoggerService.debug("team racing clear after act finish 1 minute ,auto clear local data set , now is :{}, delay is :{}", LocalDateTime.now(), delay);
            ScheduleEventManager.instance.submit(new TeamRacingClearOutOfDateLocalScoreEvent(newConf.getId(), delay));
        }
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        TeamRacingActivityConf activityConf = new TeamRacingActivityConf(newConf);
        currentActivity = activityConf;
        if (!isLoadHisActIds) {
            loadHisActIds();
            isLoadHisActIds = true;
        }
        LoggerService.debug("team racing add activity out of date act, actId :{}, newConf.getEndTime():{},Time.nowInt():{}", newConf.getId(),newConf.getEndTime(), Time.nowInt());
        if (newConf.getEndTime() > Time.nowInt()) {
            addClearOutOfDateEvent(newConf);
        }
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (currentActivity != null && currentActivity.getId() == activityConfId) {
            LoggerService.debug("team racing remove out of date act, actId :{}", activityConfId);
            currentActivity = null;
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        TeamRacingActivityConf activityConf = new TeamRacingActivityConf(newConf);
        currentActivity = activityConf;
        LoggerService.debug("team racing add out of date act, actId :{}", newConf.getId());
        if (newConf.getEndTime() > Time.nowInt()) {
            addClearOutOfDateEvent(newConf);
        }
        return true;
    }


    @Override
    public boolean isExpiredTime(int itemGid) {
        if (itemGid == GlobalType.TeamRacingExpItem.getId() || itemGid == GlobalType.TeamRacingNormalKey.getId() || itemGid == GlobalType.TeamRacingPackageKey.getId()) {
            TeamRacingActivityConf actConf = getCurActConf();
            TeamRacingActivityState state = null;
            if (actConf != null) {
                state = getCurrentState();
            }
            LoggerService.debug("team racing act conf is {}, finish state is : {}", actConf != null ? actConf.getId() : null, actConf != null ? actConf.getBase().isFinished() : "no act conf");
            return actConf == null || (state != null && state.isSendRewardPeriod()) || actConf.getBase().isFinished();
        } else {
            return false;
        }
    }

    @Override
    public ViewItemExtra getActivityItemType(int itemGid) {
        if (itemGid != GlobalType.TeamRacingExpItem.getId()) {
            return ViewItemExtra.of(GameEnums.ItemViewType.unknownItem);
        }
        TeamRacingActivityConf currentConf = getCurActConf();
        if (currentConf == null) {
            return ViewItemExtra.of(GameEnums.ItemViewType.TeamRacing);
        }
        return ViewItemExtra.of(GameEnums.ItemViewType.TeamRacing, currentConf.getBase().getId(), currentConf.getBase().getEndTime());
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public ActivityExhibitionItem getValidActivityExhibitionItem(GameLanguage language, Long userId) {

        long actId = currentActivity != null ? currentActivity.getId() : 0L;
        TeamRacingActivityState state = TeamRacingService.instance.getActivityState(actId);
        if (state != null && currentActivity != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return null;
            } else if (worldUser.getCityLevel() > currentActivity.getCityLevelLimit()) {
                ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
                if (item != null) {
                    if (state.isFight()) {
                        item.teamRacingState = 2;
                        item.teamRacingEndTimestamp = state.getEndFightTimeSecond();
                        item.endTime = state.getEndFightTimeSecond();
                    } else if (state.isSendRewardPeriod()) {
                        return null;
                    } else if (state.isMatch()) {
                        item.teamRacingState = 1;
                        item.teamRacingEndTimestamp = state.getEndMatchTimeSecond();
                        item.endTime = state.getEndFightTimeSecond();
                    }
                    return item;
                }
            }
        }

        return null;
    }

    @Override
    public void checkStatus() {
        if (currentActivity == null || !currentActivity.getBase().isEnable() ) {
            LoggerService.debug("team racing current actConf is :{}", currentActivity == null ? "actConf is none" : "actConf is " + currentActivity.getId());
            return;
        }

        LoggerService.debug("team racing cur actId is :{}", currentActivity.getId());

        TeamRacingActivityState activityState = getCurActivityState();
        activityState = checkActivityOpenState(activityState);
        //更新内存中的数据
        curActivityState = activityState;

        // 活动进行中
        if (curActivityState.isFight()) {
            if (isSendToOnline == 0 || isSendToOnline == 3) {
                syncAct();
                isSendToOnline = 1;
            }

            if (curActivityState.getIsClearApplyRequest() == 0) {
                TeamRacingService.instance.clearApplyRequests();
                curActivityState.setIsClearApplyRequest(1);
                TeamRacingService.instance.updateActivityState(curActivityState);
            }

            //检查进度中广播
            checkInProgressBroadcast(currentActivity);
        } else if (activityState.isSendRewardPeriod() && !activityState.isSendRankRewardFinish()) {
            if (isSendToOnline == 1 || isSendToOnline == 0) {
                syncAct();
                isSendToOnline = 2;
            }

            int oldGroupId = activityState.getGroupId();
            long delay = SystemConfigService.instance.isDebugOpen() ? 5000L : (long) (Math.random() * 10 * Time.Minute);
            ScheduleEventManager.instance.submit(new TeamRacingSendRankRewardEvent(activityState.getActivityId(), delay, oldGroupId));
            LoggerService.debug("team racing send reward delay :{} ms", delay);

            //执行用户未领取奖励事件
            delay = SystemConfigService.instance.isDebugOpen() ? 5000L : Time.Second * 30;
            ScheduleEventManager.instance.submit(new TeamRacingSendUnTakeRewardEvent(activityState.getActivityId(), delay));
            LoggerService.debug("team racing send untake rewards delay :{} ms", delay);

            //只要执行过了就更新全部发送完成了奖励,具体单独的奖励是不是发送依赖具体的事件成功与否
            activityState.setIsSendRewardAllSuccess(1);
            TeamRacingService.instance.updateActivityState(activityState);
        } else if(activityState.isMatch()){//活动在等待中
            if (isSendToOnline == 2 || isSendToOnline == 0 || isSendToOnline == 1) {
                syncAct();
                isSendToOnline = 3;
            }
            checkWillOpenBroadcast();
            LoggerService.debug("team racing act is :{}, actId:{}", activityState.isMatch() ? "Match State" : activityState.isSendRewardPeriod() ? "Show State" : "Fight State", curActivityState.getActivityId());

        }else{
            LoggerService.debug("team racing act is :{}, not open state",activityState.getActivityId());
        }

    }

    private void checkWillOpenBroadcast() {
        List<Integer> tickerTimes = currentActivity.getTickerTimes();
        int remainSeconds = this.curActivityState.getEndMatchTimeSecond() - Time.nowInt();
        for (Integer time : tickerTimes) {
            if (remainSeconds >= time && remainSeconds < time + 60) {
                broadcastPrepareTeamRacing(remainSeconds);
                break;
            }

        }

        if (SystemConfigService.instance.isDebugOpen()) {
            LoggerService.debug("team racing prepare join team broadcast debug open, now is :{}, remainSec:{}", LocalDateTime.now(), remainSeconds);
            broadcastPrepareTeamRacing(remainSeconds);
        }
    }

    public TeamRacingActivityState createActivityState(long actId, int beginTime, int groupId, int matchSeconds, int fightSeconds, int showSeconds) {
        TeamRacingActivityState state = new TeamRacingActivityState();
        state.setActivityId(actId);
        state.setStartTimeSecond(beginTime);
        state.setGroupId(groupId);
        state.setEndMatchTimeSecond(state.getStartTimeSecond() + matchSeconds);
        state.setEndFightTimeSecond(state.getEndMatchTimeSecond() + fightSeconds);
        state.setEndShowTimeSecond(state.getEndFightTimeSecond() + showSeconds);
        state.setUpdateTime(Time.nowInt());
        TeamRacingService.instance.createActivityState(state);
        return state;
    }

    public void broadcastPrepareTeamRacing(int remainSeconds) {
        TeamRacingActivityState activityState = TeamRacingActivityManager.instance.getCurActivityState();
        if (activityState == null) {
            LoggerService.debug("team racing broadcast the activity is null, ");
            return;
        }

        if (remainSeconds > 0) {
            LoggerService.debug("team racing broadcast prepare :{} ", Time.nowInt());
            TickerNoticeService.instance.addTeamRacingPrepareTicker(String.valueOf(remainSeconds));
        }

    }

    public TeamRacingActivityConf getCurActConf() {
        return currentActivity;
    }

    public long getCurrentActivityId() {
        return currentActivity != null ? currentActivity.getId() : -1L;
    }

    public TeamRacingActivityState getCurrentState() {
        if (getCurActConf() == null || !getCurActConf().getBase().isEnable()) {
            LoggerService.debug("team racing current act is null:{}", getCurActConf());
            return null;
        }

        if (curActivityState != null) {
            return curActivityState;
        }

        return null;
    }

    private List<TeamRacingGlobalScore> queryRankFromDb(long activityId, int groupId, int count) {
        JdbcDBTool dbtool = null;
        String sql = "";
        Object[] params = null;

        sql = "select * from " + TeamRacingGlobalScore.EntryTableName + " where activity_id=?  and group_id=? and score > 0 order by score desc, add_time asc";
        params = new Object[]{activityId, groupId};
        dbtool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        if (count > 0) {
            sql = sql + " limit " + count;
        }


        List<TeamRacingGlobalScore> scores = dbtool.queryList(sql, TeamRacingGlobalScore.class, params);
        return scores;
    }

    public boolean isActive() {
        TeamRacingActivityState state = getCurrentState();
        if (state == null) {
            return false;
        } else {
            int nowInt = Time.nowInt();
            return nowInt >= state.getStartTimeSecond() && nowInt < currentActivity.getBase().getEndTime() / 1000;
        }
    }

    public List<ViewTeamRacingTeam> transferScoreViewList(List<TeamRacingGlobalScore> scoreList, long userId) {
        List<ViewTeamRacingTeam> viewTeamRacingTeams = Lists.newArrayList();
        int rank = 1;
        for (TeamRacingGlobalScore score : scoreList) {
            ViewTeamRacingTeam oneTeamView = getViewUserTeamRacingTeam(score);
            oneTeamView.teamRankIndex = rank;
            viewTeamRacingTeams.add(oneTeamView);
            rank++;
        }
        return viewTeamRacingTeams;
    }

    private ViewTeamRacingTeam getViewUserTeamRacingTeam(TeamRacingGlobalScore globalScore) {
        ViewTeamRacingTeam view = new ViewTeamRacingTeam();
        List<TeamRacingMemberBeanOfGlobal> userViewList = globalScore.getMembers();
        for (TeamRacingMemberBeanOfGlobal member : userViewList) {
            ViewTeamUserSimple memberUserView = createViewUser(member);
            view.members.add(memberUserView);
        }
        view.teamId = globalScore.getTeamId();
        view.teamName = "(#" + globalScore.getServerId() + ")" + globalScore.getTeamName();
        view.teamScore = globalScore.getScore();
        return view;
    }

    public ViewTeamUserSimple createViewUser(TeamRacingMemberBeanOfGlobal member) {
        ViewTeamUserSimple userActView = new ViewTeamUserSimple();
        userActView.id = member.getUserId();
        userActView.name = member.getName();
        userActView.teamRacingMotorColor = member.getColor();
        userActView.teamRacingMotorLevel = member.getmLevel();
        userActView.teamRacingMotorMaxScore = member.getMaxScore();
        userActView.teamRacingRole = member.getUserRank();
        userActView.icon = member.getIconId();
        userActView.customIcon = member.getCustomIconId();
        userActView.allianceFullName = member.getAlliName();
        userActView.iconBox = member.getIconBox();
        userActView.allianceShortName = member.getAllShortName();
        userActView.teamRacingMvp = member.getMvp();
        userActView.serverId = member.getServerId();
        return userActView;
    }


    public TeamRacingActivityState checkActivityOpenState(TeamRacingActivityState state) {
        TeamRacingActivityConf actConf = this.getCurActConf();
        if (state == null) {
            state = new TeamRacingActivityState();
            state.setActivityId(actConf.getId());
            state.setStartTimeSecond(actConf.getBase().getBeginTime());
            state.setGroupId(actConf.getGroupId());
            state.setEndMatchTimeSecond(state.getStartTimeSecond() + actConf.getMatchSeconds());
            state.setEndFightTimeSecond(state.getEndMatchTimeSecond() + actConf.getFightSeconds());
            state.setEndShowTimeSecond(state.getEndFightTimeSecond() + actConf.getShowSeconds());
            state.setUpdateTime(Time.nowInt());
            TeamRacingService.instance.createActivityState(state);
            return state;
        }
        return state;
    }

    public void syncAct() {
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            ActivityExhibitionItem item = this.getValidActivityExhibitionItem(worldUser.getLanguage(), userId);
            CommonResponse.addUpdateView(userId, item);
        }
    }

    public void sendRankingMail() {
        TeamRacingActivityConf actConf = this.getCurActConf();
        List<TeamRacingGlobalScore> scoreList = /*rankCacheMap.get(actConf.getId());*/queryRankFromDb(actConf.getId(), actConf.getGroupId(),
                CURRENT_ACTIVITY_CACHE_RANK_COUNT);

        scoreList = scoreList.size() <= 10 ? scoreList : scoreList.subList(0, 10);
        String[] datas = new String[30];

        for (int i = 0; i < 30; i += 3) {
            if (scoreList != null && i / 3 < scoreList.size()) {
                TeamRacingGlobalScore score = scoreList.get(i / 3);
                List<TeamRacingMemberBeanOfGlobal> users = score.getMembers();
                int userSize = users.size();
                StringBuilder msb = new StringBuilder();
                StringBuilder mvpsb = new StringBuilder();
                for (int userIndex = 0; userIndex < userSize; userIndex++) {
                    TeamRacingMemberBeanOfGlobal userData = users.get(userIndex);
                    String alliShortName = StringUtil.isNullOrTrimEmpty(userData.getAllShortName()) ? "" : "(" + userData.getAllShortName() + ") ";
                    if (userData.getMvp() != 1) {
                        msb.append(alliShortName).append(userData.getName()).append((userIndex == userSize - 1 ? "   " : ",   "));
                    } else {
                        mvpsb.append(alliShortName).append(userData.getName());
                    }
                }

                datas[i] = "(#" + score.getServerId() + ") " + score.getTeamName();
                datas[i + 1] = mvpsb.toString();
                datas[i + 2] = msb.toString();
            } else {
                datas[i] = "";
                datas[i + 1] = "";
                datas[i + 2] = "";
            }
        }
        TeamRacingService.instance.top10BroadcastMail(actConf, datas);
    }


    public void sendActualRankReward() {
        TeamRacingActivityConf actConf = this.getCurActConf();
        List<TeamRacingGlobalScore> scoreList = queryRankFromDb(currentActivity.getId(), actConf.getGroupId(), actConf.getTeamScoreRankNum());
        LoggerService.debug("team racing send team rank reward size:{}, actual size:{}", actConf.getTeamScoreRankNum(), scoreList.size());
        sendActualRankReward(currentActivity.getId(), scoreList);
    }


    private void sendActualRankReward(long activityId, List<TeamRacingGlobalScore> scoreList) {
        TeamRacingActivityConf actConf = this.getCurActConf();
        List<TeamRacingRankRewardConf> confs = actConf.getTeamRewardConfs();
        LoggerService.debug("send team racing rank reward!id={}, usercount={}, confcount={}", activityId, scoreList.size(), confs.size());

        for (int index = 0, confIndex = 0; index < scoreList.size() && confIndex < confs.size(); index++) {
            TeamRacingGlobalScore score = scoreList.get(index);
            long teamId = score.getTeamId();
            LoggerService.debug("Insert team racing ranking reward mail , teamId is {}", teamId);
            int rankNumber = index;
            while (confIndex < confs.size() && !confs.get(confIndex).inRank(rankNumber + 1)) {
                confIndex++;
            }
            if (confIndex < confs.size()) {
                List<Reward> leaderRewards = confs.get(confIndex).getMvpRewards();
                List<Reward> memberRewards = confs.get(confIndex).getMemberRewards();
                //只对本服账号发送邮件
                if (score.getServerId() == ConstantConfig.server_id) {
                    Map<Long, UserTeamRacingAct> userActMap = TeamRacingService.instance.getUserActMapByTeamId(score.getTeamId(), activityId);
                    for (UserTeamRacingAct userActData : userActMap.values()) {
                        List<String> rankDatas = Lists.newArrayList();
                        rankDatas.add(String.valueOf(rankNumber + 1));
                        if (userActData.getMvp() == 1) {
                            //发送头像框
                            sendBoxIcon(actConf, leaderRewards, userActData);
                            //发放实际奖励
                            sendTeamRacingRewardMail(userActData.getUserId(), actConf, "100", "101", rankDatas, excludeIconBox(leaderRewards));
                            //记录排行发奖日志
                            TeamRacingService.instance.addRankRewardLog(userActData, rankNumber, userActMap.size(), score.getScore());
                        } else {
                            //发送头像框
                            sendBoxIcon(actConf, memberRewards, userActData);
                            //发送事件奖励
                            sendTeamRacingRewardMail(userActData.getUserId(), actConf, "100", "101", rankDatas, excludeIconBox(memberRewards));
                            //记录排行发奖日志
                            TeamRacingService.instance.addRankRewardLog(userActData, rankNumber, userActMap.size(), score.getScore());
                        }
                    }
                }
            }
        }
    }

    private List<Reward> excludeIconBox(List<Reward> rewards) {
        List<Reward> rewardsExcludeInconBox = Lists.newArrayList();
        for (Reward reward : rewards) {
            if (reward.getId() != GlobalType.itemIconBoxEffect19.id()) {
                rewardsExcludeInconBox.add(reward);
            }
        }
        return rewardsExcludeInconBox;
    }

    private void sendBoxIcon(TeamRacingActivityConf actConf, List<Reward> memberRewards, UserTeamRacingAct userActData) {
        for (Reward reward : memberRewards) {
            if (reward.getId() == GlobalType.itemIconBoxEffect19.id()) {
                directUseIconBox(userActData.getUserId(), reward);
                LoggerService.debug("team racing send ranking box icon:actId:{}, uid:{}", actConf.getBase().getId(), userActData.getUserId());
                break;
            }
        }
    }

    private void directUseIconBox(long userId, Reward reward) {
        AbsIconBoxSkinProcessor processor = new IconBoxEffect19Processor();
        processor.directUse(userId, reward.getLevel());
        RewardLog rewardLog = new RewardLog(processor.type().getId(), reward.getLevel(), 1);
        rewardLog.setLogName("team_racing_icon_get");
        RequestContext.addRewardLog(userId, rewardLog);
    }

    public TeamRacingActivityState getCurActivityState() {
        LoggerService.debug("Server has not refresh current activity state , need load from db");
        curActivityState = TeamRacingService.instance.getActivityState(currentActivity.getId());

        if (curActivityState != null && (currentActivity.getBase().getBeginTime() != curActivityState.getStartTimeSecond())) {
            curActivityState.setStartTimeSecond(currentActivity.getBase().getBeginTime());
            curActivityState.setEndMatchTimeSecond(curActivityState.getStartTimeSecond() + currentActivity.getMatchSeconds());
            curActivityState.setEndFightTimeSecond(curActivityState.getEndMatchTimeSecond() + currentActivity.getFightSeconds());
            curActivityState.setEndShowTimeSecond(curActivityState.getEndFightTimeSecond() + currentActivity.getShowSeconds());
            curActivityState.setUpdateTime(Time.nowInt());
            TeamRacingService.instance.updateActivityState(curActivityState);
            LoggerService.debug("team racing modify act time, actId:{}", curActivityState.getActivityId());
        }
        return curActivityState;
    }

    public void setCurActivityState(TeamRacingActivityState curActivityState) {
        this.curActivityState = curActivityState;
    }

    public void refreshGlobalScoreToCross(long userId) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                TeamRacingActivityConf actConf = getCurActConf();
                long activityId = actConf.getBase().getId();

                TeamRacingActivityState state = TeamRacingService.instance.getActivityState(actConf.getBase().getId());
                UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(userId);
                Assertion.isTrue(userAct != null, RPCErrorType.ErrorDataError, "user:%d has no member data ", userId);

                Map<Long, UserTeamRacingAct> userActMap = TeamRacingService.instance.getUserActMapByTeamId(userAct.getTeamId(), state.getActivityId());
                TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
                int teamScore = 0;
                int teamMemberNum = 0;
                List<TeamRacingMemberBeanOfGlobal> memberForGlobals = Lists.newArrayList();
                String leaderName = "";
                String leaderAllianceShortName = "";
                for (UserTeamRacingAct tmpUserAct : userActMap.values()) {
                    teamScore += tmpUserAct.getMaxScore();
                    teamMemberNum += 1;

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

                    if (tmpUserAct.getTeamRank() == 1) {
                        leaderName = userName;
                        leaderAllianceShortName = allianceShortName;

                    }
                    UserTeamRacingMotor oneMemberMotor = TeamRacingMotorService.instance.getMotorInUse(worldUser.getId(), state.getActivityId());

                    TeamRacingMemberBeanOfGlobal oneMember = new TeamRacingMemberBeanOfGlobal();
                    oneMember.setAllShortName(allianceShortName);
                    oneMember.setServerId(ConstantConfig.server_id);
                    oneMember.setName(userName);
                    oneMember.setColor(oneMemberMotor.getColor());
                    oneMember.setIconId(worldUser.getSystemIcon());
                    oneMember.setIconBox(worldUser.getIconBox());
                    oneMember.setCustomIconId(worldUser.getCustomIcon());
                    oneMember.setMaxScore(tmpUserAct.getMaxScore());
                    oneMember.setUserId(worldUser.getId());
                    oneMember.setUserRank(tmpUserAct.getTeamRank());
                    oneMember.setMvp(tmpUserAct.getMvp());
                    oneMember.setmLevel(oneMemberMotor.getLevel());
                    memberForGlobals.add(oneMember);
                }

                long curTimeMill = System.currentTimeMillis();

                TeamRacingGlobalScore scoreRecord = /*update ? list.get(0) :*/ new TeamRacingGlobalScore();
                scoreRecord.setScore(userAct.getTeamId());
                scoreRecord.setActivityId(activityId);
                scoreRecord.setGroupId(state.getGroupId());
                scoreRecord.setTeamName(teamInfo.getName());
                scoreRecord.setTeamId(userAct.getTeamId());
                scoreRecord.setScore(teamScore);
                scoreRecord.setAddTime(curTimeMill);
                scoreRecord.setServerId(ConstantConfig.server_id);
                scoreRecord.setMemberNum(teamMemberNum);
                scoreRecord.setMembers(memberForGlobals);
                scoreRecord.setLeaderName(leaderName);
                scoreRecord.setLeaderAlliShortName(leaderAllianceShortName);

                TeamRacingBatchUpdateScoreEvent.addRecord(scoreRecord);


                teamInfo.setScore(teamScore);
                teamInfo.setUpdateTime(curTimeMill);
                TeamRacingService.instance.updateTeam(teamInfo);
            }
        });
    }

    public Integer queryTeamRank(long score, long updateTime, TeamRacingActivityConf conf) {
        if (score == 0) {
            return -1;
        }
        JdbcDBTool dbtool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        int rank = dbtool.getJdbcTemplate().queryForInt(
                "select count(*) from " + TeamRacingGlobalScore.EntryTableName
                        + " where activity_id=? and group_id=? and (score > ? or (score = ? and add_time < ?)) ",
                new Object[]{conf.getBase().getId(), conf.getGroupId(), score, score, updateTime});

        rank += 1;
        return rank;
    }

    /**
     * 因为每期的活动数据重置,所以不存在额外的活动id存在的情况,如果保留历史的话需要传递对应活动id
     *
     * @param actId
     * @param groupId
     * @return
     */
    public List<TeamRacingGlobalScore> getTeamRanks(long actId, int groupId) {
        List<TeamRacingGlobalScore> scores = null;
        if (checkRefreshInterval()) {
            scores = rankCacheMap.get(actId);
        } else {
            scores = queryRankFromDb(actId, groupId, CURRENT_ACTIVITY_CACHE_RANK_COUNT);
            rankCacheMap.put(actId, scores);
        }
        return scores;
    }

    public static void sendTeamRacingRewardMail(long userId, TeamRacingActivityConf conf, String titleId, String contentId, List<String> contentParams, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        TeamRacingRankRewardMail mail = new TeamRacingRankRewardMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(GameEnums.MailType.TeamRacingRankingRewardMail);
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getContent3(titleId, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        String content = conf.getBase().getl10nTextNull("101", user.getLanguage(), contentParams.get(0));
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        if (rewards != null && !rewards.isEmpty()) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        MailService.instance.createRewardMail(mail);
    }

    public static void sendTeamRacingUntakeRewardMail(long userId, TeamRacingActivityConf conf, String titleId, String contentId, List<String> contentParams,
                                                      List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        TeamRacingUntakeRewardMail mail = new TeamRacingUntakeRewardMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(GameEnums.MailType.TeamRacingUntakeReward);
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getContent3(titleId, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        String content = MessageFormat.format(conf.getBase().getContent3(contentId, user.getLanguage()), contentParams.toArray(new String[0]));
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        if (rewards != null && !rewards.isEmpty()) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        MailService.instance.createRewardMail(mail);
    }

    private List<Long> loadHisActIds() {
        List<Long> actIds = TeamRacingService.instance.getCurActIds();
        hisActIds.clear();
        hisActIds = actIds;
        LoggerService.debug("team racing actIds is :{}", actIds);
        return actIds;
    }

    public List<Long> getHisActIds() {
        return hisActIds;
    }

    public int queryExecSercerId(long actId) {
        String sql = "select server.server_id as sid from activity act,activity_server server  where server.activity_id=act.id and act.id = " + actId + " and server.enable =  1 and server.server_id > 0 order by server" +
                ".server_id asc limit 1";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        int sid = (Integer) dbTool.getJdbcTemplate().query(sql, new Object[]{},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getInt("sid");
                        }
                        return Integer.valueOf(-1);
                    }
                });
        return sid;
    }

    /*********************************************************************************************2022.03.04 新增加的个人组队排行**********************************************************/

    public void refreshUserTeamRacingGlobalScoreToCross(long userId, long score, UserTeamRacingMotor userMotor) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                TeamRacingActivityConf actConf = getCurActConf();

                long activityId = actConf.getBase().getId();
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                String userName = user.getName();
                long allianceId = user.getAllianceId();
                String allianceShortName = null;
                String allianceFullName = null;
                if (user.hasAlliance()) {
                    WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                    if (alliance != null) {
                        allianceShortName = alliance.getShortName();
                        allianceFullName = alliance.getName();
                    }
                }

                List<UserTeamRacingGlobalScore> list = TeamRacingService.instance.getUserGlobalScores(userId, activityId);
                boolean update = list.size() > 0;

                UserTeamRacingGlobalScore scoreRecord = update ? list.get(0) : new UserTeamRacingGlobalScore();
                scoreRecord.setCurMotorColor(userMotor.getColor());
                scoreRecord.setCurMotorLv(userMotor.getLevel());
                scoreRecord.setUserId(userId);
                scoreRecord.setActivityId(activityId);
                scoreRecord.setGroupId(actConf.getGroupId());
                scoreRecord.setUserName(userName);
                scoreRecord.setAllianceId(allianceId);
                scoreRecord.setAllianceShortName(allianceShortName);
                scoreRecord.setAlliFullName(allianceFullName);
                scoreRecord.setScore(score);
                scoreRecord.setAddTime(System.currentTimeMillis());
                scoreRecord.setServerId(ConstantConfig.server_id);

                TeamRacingService.instance.saveOrUpdateUserTeamRacingGlobalScore(update, scoreRecord);
            }
        });
    }

    public List<UserTeamRacingGlobalScore> getUserTeamRacingScoreRanks(long actId, int groupId) {
        List<UserTeamRacingGlobalScore> scores = null;
        if (checkUserScoreRankRefreshInterval()) {
            scores = userRankCacheMap.get(actId);
        } else {
            scores = TeamRacingService.instance.queryUserScoreRankFromDb(actId, groupId, CURRENT_CACHE_USER_SCORE_RANK_NUM);
            userRankCacheMap.put(actId, scores);
        }
        return scores;
    }


    public void sendUserActualRankReward() {
        TeamRacingActivityConf actConf = this.getCurActConf();
        List<UserTeamRacingGlobalScore> userScoreList = TeamRacingService.instance.queryUserScoreRankFromDb(currentActivity.getId(), actConf.getGroupId(), actConf.getUserMaxScoreRankRewardNum());
        LoggerService.debug("team racing send user rankreward size:{}, actual size:{}",actConf.getUserMaxScoreRankRewardNum(), userScoreList.size());
        sendUserActualRankReward(currentActivity.getId(), userScoreList);
    }


    private void sendUserActualRankReward(long activityId, List<UserTeamRacingGlobalScore> scoreList) {
        TeamRacingActivityConf actConf = this.getCurActConf();
        List<UserScoreRankRewardConf> confs = actConf.getUserScoreRankRewardConfs();
        LoggerService.debug("send team racing user global score rank reward!id={}, usercount={}, confcount={}", activityId, scoreList.size(), confs.size());

        for (int index = 0, confIndex = 0; index < scoreList.size() && confIndex < confs.size(); index++) {
            UserTeamRacingGlobalScore userScore = scoreList.get(index);
            long userId = userScore.getUserId();
            LoggerService.debug("Insert team racing ranking reward mail , userId is {}", userId);
            int rankNumber = index;
            while (confIndex < confs.size() && !confs.get(confIndex).inRank(rankNumber + 1)) {
                confIndex++;
            }
            if (confIndex < confs.size()) {
                List<Reward> rewards = confs.get(confIndex).getRwds();
                //只对本服账号发送邮件
                if (userScore.getServerId() == ConstantConfig.server_id) {
                    List<String> rankDatas = Lists.newArrayList();
                    rankDatas.add(String.valueOf(rankNumber + 1));
                    sendUserTeamRacingRewardMail(userId, actConf, "200", "201", rankDatas, excludeIconBox(rewards));
                    //记录排行发奖日志
                    TeamRacingService.instance.addUserScoreRankRewardLog(userId, userScore.getActivityId(), rankNumber, userScore.getScore());
                }
            }
        }
    }

    public static void sendUserTeamRacingRewardMail(long userId, TeamRacingActivityConf conf, String titleId, String contentId, List<String> contentParams, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        UserTeamRacingRankRewardMail mail = new UserTeamRacingRankRewardMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(GameEnums.MailType.UserTeamRacingRankRewardMail);
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getContent3(titleId, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        String content = conf.getBase().getl10nTextNull("201", user.getLanguage(), contentParams.get(0));
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        if (rewards != null && !rewards.isEmpty()) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        MailService.instance.createRewardMail(mail);
    }

    public void sendUserScoreRankingMail() {
        TeamRacingActivityConf actConf = this.getCurActConf();
        List<UserTeamRacingGlobalScore> scoreList = getUserTeamRacingScoreRanks(actConf.getId(), actConf.getGroupId());

        scoreList = scoreList.size() <= 10 ? scoreList : scoreList.subList(0, 10);
        String[] datas = new String[10];

        for (int i = 0; i < 10; i++) {
            if (scoreList != null && i < scoreList.size()) {
                UserTeamRacingGlobalScore userScoreData = scoreList.get(i);
                String alliShortName = StringUtil.isNullOrTrimEmpty(userScoreData.getAllianceShortName()) ? " " : " (" + userScoreData.getAllianceShortName() + ") ";
                datas[i] = "#" + userScoreData.getServerId() + alliShortName + userScoreData.getUserName();
            } else {
                datas[i] = "";
            }
        }
        TeamRacingService.instance.top10UserBroadcastMail(actConf, datas);
    }

    private void checkInProgressBroadcast(TeamRacingActivityConf conf) {
        if (!isInit) {
            int hour = LocalDateTime.now().getHour();
            //保证半点发送ticker，可能会在29
            LocalTime startTime = LocalTime.of(hour, 30);
            LocalDateTime beginTime = LocalDateTime.of(LocalDate.now(), startTime);

            if (beginTime.isAfter(LocalDateTime.now())) {
                tickStartDateTime = beginTime.minusHours(1);
            } else {
                tickStartDateTime = beginTime;
            }
            isInit = true;
        }
        LocalDateTime nowLocalTime = LocalDateTime.now();
        if (Duration.between(tickStartDateTime, nowLocalTime).getSeconds() >= 3600) {
            broadcastInprocessUserFirstFive(conf.getBase().getId(), 5);
            tickStartDateTime = tickStartDateTime.plusHours(1);
        }

        if (SystemConfigService.instance.isDebugOpen()) {
            LoggerService.debug("team racing broadcast team in progress, now is :{}, remainSec:", LocalDateTime.now());
            broadcastInprocessUserFirstFive(conf.getBase().getId(), 5);
        }
    }

    public void broadcastInprocessUserFirstFive(long actId, int num) {
        LoggerService.debug("Team racing progress broadcast : {}", LocalDateTime.now());
        //活动主面板中广播播放
        List<String> userNameList = getTeamRacingBroadCastUserName(actId, num);
        if (userNameList.size() == num) {
            TickerNoticeService.instance.addTeamRacingUserScoreListBroadcast(userNameList);
        }
    }

    public List<String> getTeamRacingBroadCastUserName(long actId, int num) {
        TeamRacingActivityState activityState = TeamRacingActivityManager.instance.getCurActivityState();
        if (activityState == null) {
            LoggerService.debug("team racing broadcast the activity is null, actId = {}", actId);
            return Lists.newArrayList();
        }

        List<UserTeamRacingGlobalScore> userTeamRacingGlobalScoreList = getUserTeamRacingScoreRanks(actId, activityState.getGroupId());
        if (userTeamRacingGlobalScoreList == null || userTeamRacingGlobalScoreList.size() < num) {
            LoggerService.debug("team racing user score list,Current rank size is not enough for bradcasr :{}", userTeamRacingGlobalScoreList == null ? "NULL" : userTeamRacingGlobalScoreList.size());
            return Lists.newArrayList();
        }

        return userTeamRacingGlobalScoreList.stream()
                .limit(num)
                .map(scoreData -> {
                    return String.format("#%s %s %s", scoreData.getServerId(),
                            StringUtil.isNullOrTrimEmpty(scoreData.getAllianceShortName()) ? "" : "(" + scoreData.getAllianceShortName() + ")",
                            scoreData.getUserName());
                }).collect(Collectors.toList());

    }

    public ViewPersonalTeamRacingBroadcast getPersonalBroadcast(long actId, int num) {
        List<String> userNameList = getTeamRacingBroadCastUserName(actId, num);
        if (userNameList.size() == num) {
            ViewPersonalTeamRacingBroadcast b = new ViewPersonalTeamRacingBroadcast();
            b.userNameList = userNameList;
            return b;
        }
        return null;
    }

    public List<ViewUserSimple> getUserTeamRacingGlobalScoreList(TeamRacingActivityConf actConf) {
        List<UserTeamRacingGlobalScore> userTeamRacingGlobalScoreList = getUserTeamRacingScoreRanks(actConf.getId(), actConf.getGroupId());
        List<ViewUserSimple> views = Lists.newArrayList();
        int allNum = userTeamRacingGlobalScoreList.size();
        for (int i = 0; i < allNum; ++i) {
            UserTeamRacingGlobalScore score = userTeamRacingGlobalScoreList.get(i);
            ViewUserSimple viewUser = new ViewUserSimple();
            viewUser.id = score.getUserId();
            viewUser.name = score.getUserName();
            viewUser.allianceId = score.getAllianceId();
            viewUser.allianceShortName = score.getAllianceShortName();
            viewUser.serverId = score.getServerId();
            viewUser.commonRankIndex = i + 1;
            viewUser.commnRankScore = score.getScore();
            getUserIcon(score.getUserId(), viewUser);

            viewUser.allianceFullName = score.getAlliFullName();

            viewUser.teamRacingMotorLevel = score.getCurMotorLv();
            viewUser.teamRacingMotorColor = score.getCurMotorColor();

            viewUser.cnServerId = score.getServerId();
            views.add(viewUser);
            if (viewUser.commonRankIndex >= 100) {
                break;
            }
        }

        return views;
    }

    private void getUserIcon(long userId, ViewUserSimple viewUser) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null) {
            viewUser.icon = worldUser.getSystemIcon();
            viewUser.customIcon = worldUser.getCustomIcon();
            viewUser.iconBox = worldUser.getIconBox();
        } else {
            LoggerService.debug("team racing get user global score no found world user.uid = {}", userId);
        }
    }

    public ViewUserSimple getMyUserTeamRacingGlobalScoreData(UserInfo user, TeamRacingActivityConf actConf) {
        UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId(), actConf.getId());
        ViewUserSimple viewUser = new ViewUserSimple();
        if (userAct != null && userAct.getMaxScore() >= actConf.getPersonRankMinScore()) {
            viewUser.id = userAct.getUserId();
            viewUser.name = user.getName();
            if (user.getAllianceId() > 0) {
                viewUser.allianceId = user.getAllianceId();
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                viewUser.allianceShortName = worldAlliance != null ? worldAlliance.getShortName() : null;
                viewUser.allianceFullName = worldAlliance != null ? worldAlliance.getName() : null;
            }
            getUserIcon(user.getId(), viewUser);
            viewUser.serverId = ConstantConfig.server_id;
            viewUser.commnRankScore = userAct.getMaxScore();
            return viewUser;
        }
        return null;
    }


}
