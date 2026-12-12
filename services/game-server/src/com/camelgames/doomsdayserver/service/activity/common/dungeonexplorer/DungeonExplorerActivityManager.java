package com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.dungeonexplorer.DungeonExplorerActivityConf;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityServerGroup;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityState;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerActivity;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerRankingRewardConf;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerActivityCrossState;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerAttackZombieMosterGlobalScore;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerAttackZombieMosterMaxGlobalScore;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerAutoGroupFlag;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerGlobalScore;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCQueryDungeonExplorerAttackZombieMonsterRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCQueryDungeonExplorerRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHandOfMidasBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerRank;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.DungeonExplorerSendRankRewardEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.jboss.netty.util.internal.ConcurrentHashMap;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * @Title: DungeonExplorerActivityManager
 * @ClassName: com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager.java
 * @Description: 地牢探索活动管理器
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-07-21
 */
public class DungeonExplorerActivityManager extends ActivityManager {

    public static DungeonExplorerActivityManager instance;

    public DungeonExplorerActivityManager() {
        instance = this;
    }

    /**
     * 标记是不是向在线玩家推送了活动变更
     */
    private static int isSendToOnline = 0;

    /**
     * 地图长宽
     */
    public static final int xWidth = 4;
    /**
     * 地图宽度,要求y的长度值大于等于x值
     */
    public static final int yWidth = 6;

    /**
     * 当前活动排名列表显示的数量
     */
    public static final int CURRENT_ACTIVITY_CACHE_RANK_COUNT = 100;
    /**
     * 历史活动排名列表显示的数量
     */
    public static final int HISTORY_ACTIVITY_CACHE_RANK_COUNT = 10;

    public static int idToX(long id) {
        return (int) (id / yWidth);
    }

    public static int idToY(long id) {
        return (int) (id % yWidth);
    }

    public static int getIdByXy(int x, int y) {
        return x * yWidth + y;
    }

    protected DungeonExplorerActivityConf currentActivity;

    /**
     * 全服唯一标识活动状态数据
     */
    protected DungeonExplorerActivityState curActivityState;

    ConcurrentHashMap<Integer, List<DungeonExplorerGlobalScore>> rankCacheMap = new ConcurrentHashMap<>();
    private long lastRankRefreshTime = 0;

    private boolean checkRefreshInterval() {
        long refreshInterval = SystemConfigService.instance.getDungeonLoadRangingIntervalSecond() * Time.Second;
        long now = Time.nowLong();
        if (now - lastRankRefreshTime <= refreshInterval) {
            return true;
        }
        lastRankRefreshTime = now;
        return false;
    }

    ConcurrentHashMap<Integer, List<DungeonExplorerAttackZombieMosterGlobalScore>> attackZombieMonsterCacheMap = new ConcurrentHashMap<>();

    private long lastAttackZombieMonsterRankRefreshTime = 0;

    private boolean checkAttackZombieSoldierRefreshInterval() {
        long refreshInterval = SystemConfigService.instance.getDungeonLoadRangingIntervalSecond() * Time.Second;
        long now = Time.nowLong();
        if (now - lastAttackZombieMonsterRankRefreshTime <= refreshInterval) {
            return true;
        }
        lastAttackZombieMonsterRankRefreshTime = now;
        return false;
    }

    ConcurrentHashMap<Integer, List<DungeonExplorerAttackZombieMosterMaxGlobalScore>> attackZombieMonsterMaxCacheMap = new ConcurrentHashMap<>();

    private long lastAttackZombieMonsterMaxRankRefreshTime = 0;

    private boolean checkRefreshAttackZombieSoldierMaxInterval() {
        long refreshInterval = SystemConfigService.instance.getDungeonLoadRangingIntervalSecond() * Time.Second;
        long now = Time.nowLong();
        if (now - lastAttackZombieMonsterMaxRankRefreshTime <= refreshInterval) {
            return true;
        }
        lastAttackZombieMonsterMaxRankRefreshTime = now;
        return false;
    }

    public boolean needInitGroup(long activityId) {
        DungeonExplorerActivityCrossState state = queryLatestCrossState(activityId);
        return state == null ? true : !Time.isSameWeek(state.getInitGroupTime(), Time.nowLong());
    }

    private void createCrossState(long activityId, int period) {
        DungeonExplorerActivityCrossState state = new DungeonExplorerActivityCrossState();
        state.setActivityId(activityId);
        state.setPeriod(period);
        state.setInitGroupTime(Time.nowLong());
        GameStorageManager.getInstance().getWriteCrossMineDbTool().save(state);
        LoggerService.debug("create dungeon activity {} period {} cross state.", activityId, period);
    }

    public DungeonExplorerActivityCrossState queryLatestCrossState(long acitvityId) {
        String sql = "SELECT * FROM " + DungeonExplorerActivityCrossState.EntryTableName + " WHERE activity_id = ? ORDER BY period DESC LIMIT ?";
        Object[] params = { acitvityId, 1 };
        List<DungeonExplorerActivityCrossState> states = GameStorageManager.getInstance().getReadCrossMineDbTool().queryList(sql, DungeonExplorerActivityCrossState.class, params);
        return states.isEmpty() ? null : states.get(0);
    }

    private List<DungeonExplorerGlobalScore> queryRankFromDb(long activityId, int groupId, int count, int period, boolean isLocal) {
        JdbcDBTool dbtool = null;
        String sql = "";
        Object[] params = null;
        if (isLocal) {
            sql = "select * from " + DungeonExplorerGlobalScore.EntryTableName + " where activity_id= ? and period = ? order by score desc, add_time asc ";
            params = new Object[]{activityId, period};
            dbtool = GameStorageManager.getInstance().getDbTool();
        } else {
            sql = "select * from " + DungeonExplorerGlobalScore.EntryTableName + " where activity_id=?  and group_id=? and period = ? order by score desc, add_time asc ";
            params = new Object[]{activityId, groupId, period};
            dbtool = GameStorageManager.getInstance().getReadCrossMineDbTool();
            if (count > 0) {
                sql = sql + " limit " + count;
            }
        }

        List<DungeonExplorerGlobalScore> scores = dbtool.queryList(sql, DungeonExplorerGlobalScore.class, params);
        rankCacheMap.put(period, scores);
        return scores;
    }

    private List<DungeonExplorerAttackZombieMosterGlobalScore> queryAttackZombieMonsterRankFromDb(long activityId, int groupId, int count, int period) {
        String sql = "select * from " + DungeonExplorerAttackZombieMosterGlobalScore.EntryTableName + " where activity_id=?  and group_id=? and period = ? order by score desc, add_time asc ";
        Object[] params = new Object[]{activityId, groupId, period};
        JdbcDBTool dbtool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        if (count > 0) {
            sql = sql + " limit " + count;
        }


        List<DungeonExplorerAttackZombieMosterGlobalScore> scores = dbtool.queryList(sql, DungeonExplorerAttackZombieMosterGlobalScore.class, params);
        attackZombieMonsterCacheMap.put(period, scores);
        return scores;
    }

    private List<DungeonExplorerAttackZombieMosterMaxGlobalScore> queryAttackZombieMonsterMaxRankFromDb(int groupId, int count) {

        String sql = "select * from " + DungeonExplorerAttackZombieMosterMaxGlobalScore.EntryTableName + " where  group_id=? order by score desc, add_time asc ";
        Object[] params = new Object[]{groupId};
        JdbcDBTool dbtool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        if (count > 0) {
            sql = sql + " limit " + count;
        }

        List<DungeonExplorerAttackZombieMosterMaxGlobalScore> scores = dbtool.queryList(sql, DungeonExplorerAttackZombieMosterMaxGlobalScore.class, params);
        attackZombieMonsterMaxCacheMap.put(1, scores);
        return scores;
    }

    private void clearData(long activityId, int period, boolean isLocal) {
        JdbcDBTool dbtool = isLocal ? GameStorageManager.getInstance().getDbTool() : GameStorageManager.getInstance().getWriteCrossMineDbTool();
        String sql = "delete from " + DungeonExplorerGlobalScore.EntryTableName + " where activity_id=? and period < ?  ";
        dbtool.executeUpdate(sql, new Object[]{activityId, period});

        if (!isLocal) {
            String clearZombieMonster = "delete from " + DungeonExplorerAttackZombieMosterGlobalScore.EntryTableName + " where activity_id=? and period < ?  ";
            dbtool.executeUpdate(clearZombieMonster, new Object[]{activityId, period});
        }
    }


    @Override
    public ActivityType getType() {
        return ActivityType.DungeonExplorer;
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        DungeonExplorerActivityConf activityConf = new DungeonExplorerActivityConf(newConf);
        if (activityConf.getBase().isValid()) {
            currentActivity = activityConf;
        }
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (currentActivity != null && currentActivity.getId() == activityConfId) {
            currentActivity = null;
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        DungeonExplorerActivityConf activityConf = new DungeonExplorerActivityConf(newConf);
        if (activityConf.getBase().isValid()) {
            currentActivity = activityConf;
        }
        return true;
    }


    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public ActivityExhibitionItem getValidActivityExhibitionItem(GameLanguage language, Long userId) {
        ActivityExhibitionItem activityExhibitionItem = null;
        long actId = currentActivity != null ? currentActivity.getId() : 0L;
        DungeonExplorerActivityState state = DungeonExplorerService.instance.getActivityState(actId);
        if (state != null && currentActivity != null) {

            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return activityExhibitionItem;
            } else if (worldUser.getCityLevel() >= this.getCurrentActivity().getNeedMainCityLevel()) {
                activityExhibitionItem = currentActivity.getBase().toExhibitonItem(language);
                if (activityExhibitionItem != null) {
                    activityExhibitionItem.startTime = state.getStartTime();
                    activityExhibitionItem.endTime = state.getStartTime() + currentActivity.getLastHour() * 3600;
                    return activityExhibitionItem;
                }
            }
        }
        return activityExhibitionItem;
    }

    public DungeonExplorerActivityConf getCurrentActivity() {
        return currentActivity;
    }

    public long getCurrentActivityId() {
        return currentActivity != null ? currentActivity.getId() : -1L;
    }

    public int getCurrentActivityNum() {
        if (currentActivity == null) {
            return -1;
        }
        DungeonExplorerActivityState state = DungeonExplorerService.instance.getActivityState(currentActivity.getId());
        return state != null ? state.getPeriod() : -1;
    }

    public DungeonExplorerActivityState getCurrentState() {
        if (getCurrentActivity() == null || !getCurrentActivity().getBase().isEnable() || !getCurrentActivity().getBase().isValid()) {
            return null;
        }

        return this.getCurActivityState();
    }

    public boolean isActive() {
        DungeonExplorerActivityState state = getCurrentState();
        if (state == null) {
            return false;
        } else {
            int nowInt = Time.nowInt();
            return nowInt >= state.getStartTime() && nowInt < state.getStartTime() + currentActivity.getLastHour() * 3600;
        }
    }

    public long getCurrentEndTime() {
        DungeonExplorerActivityState state = getCurrentState();
        return state != null ? (state.getStartTime() + currentActivity.getLastHour() * 3600) * Time.Second : 0;
    }

    @Override
    public void checkStatus() {
        try {
            LoggerService.debug("DungeonExplorerActivityManager check status.");
            runGenServerGroup(Lists.newArrayList(), Lists.newArrayList(), Lists.newArrayList(), false);
        } catch (Exception e) {
            LoggerService.error("Run Auto group server fatal error happend:", e);
        }


        if (currentActivity == null || !currentActivity.getBase().isEnable() || !currentActivity.getBase().isValid()) {
            return;
        }

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(currentActivity.getId());
        activityState = checkActivityOpenState(activityState);
        if (activityState == null) return;


        //更新内存中的数据
        curActivityState = activityState;

        int nowInt = Time.nowInt();
        // 活动进行中
        if (nowInt >= activityState.getStartTime() && nowInt < activityState.getStartTime() + currentActivity.getLastHour() * 3600) {
            int period = activityState.getPeriod();

            checkLocalHistoryRank(activityState.getActivityId(), currentActivity.getGroupId(), period - 1);

            //检查广播类型的处理
            checkBroadcast(currentActivity);

            if (isSendToOnline == 2) {
                syncAct();
                isSendToOnline = 1;
            }
            // 活动在某次调度中结束了，设置下次开始时间,在正常走时间的时候提前设置1分钟，让数据不会产生错乱

        } else if (nowInt > activityState.getStartTime() + currentActivity.getLastHour() * 3600) {

            int oldPeriod = activityState.getPeriod();
            int oldGroupId = currentActivity.getGroupId();

            long delay = (long) (Math.random() * 10 * Time.Minute);
            ScheduleEventManager.instance.submit(new DungeonExplorerSendRankRewardEvent(currentActivity.getId(), delay, oldPeriod, oldGroupId));
            LoggerService.debug("Dungeon Explorer send reward delay :{} ms", delay);
            prepareNext(activityState);


            if (isSendToOnline < 2) {
                syncAct();
                isSendToOnline = 1;
            }
            //活动在等待中
        } else {
            int num = activityState.getPeriod();
            if (num > 0) {
                checkLocalHistoryRank(activityState.getActivityId(), currentActivity.getGroupId(), num);
            }

            if (isSendToOnline < 2) {
                syncAct();
                isSendToOnline = 2;
            }
            LocalDateTime now = LocalDateTime.now();
            if (now.getDayOfWeek() == DayOfWeek.SUNDAY && now.getHour() == 12) {
                currentActivity.updateGroup();
            }

            //保底使用，没有数据更新时本操作没有实际意义，但是会刷新
            if (now.getDayOfWeek() == DayOfWeek.SUNDAY && now.getHour() == 23) {
                currentActivity.updateGroup();
            }

        }

    }

    public DungeonExplorerActivityState checkActivityOpenState(DungeonExplorerActivityState activityState) {
        if (activityState == null) {
            int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
            if (serverOpenTime > 0 && Time.nowInt() > serverOpenTime + currentActivity.getProtectTime()) {
                activityState = new DungeonExplorerActivityState();
                activityState.setActivityId(getCurrentActivity().getId());
                activityState.setStartTime(getNextStartTime(System.currentTimeMillis()));
                int currentNum = getMaxPeriodFromGroupServer(currentActivity.getId());
                LoggerService.debug("after protect time init: dungeon activity period : {}, getCorssMineGlobalHistoryMaxPeriod():{}", activityState.getPeriod(),
                        currentNum);
                activityState.setPeriod(currentNum);
                LoggerService.debug("after protect time inited: dungeon activity period : {}, getCorssMineGlobalHistoryMaxPeriod():{}",
                        activityState.getPeriod(),
                        currentNum);
                DungeonExplorerService.instance.createDungeonExplorerState(activityState);

            } else {
                //保护期完成活动状态检查
                return null;
            }
        }
        return activityState;
    }

    private void saveHistoryRank(int oldPeriod, int oldGroupId) {
        List<DungeonExplorerGlobalScore> scoreList = queryRankFromDb(curActivityState.getActivityId(), oldGroupId,
                DungeonExplorerActivityManager.HISTORY_ACTIVITY_CACHE_RANK_COUNT, oldPeriod, false);

        for (DungeonExplorerGlobalScore score : scoreList) {
            DungeonExplorerService.instance.createLocalRankScore(score);
        }
    }

    public void syncAct() {
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            ActivityExhibitionItem item = this.getValidActivityExhibitionItem(worldUser.getLanguage(), userId);
            CommonResponse.addUpdateView(userId, item);
        }
    }

    private void checkBroadcast(DungeonExplorerActivityConf conf) {
        LocalDateTime nowLocalTime = LocalDateTime.now();
        if (nowLocalTime.getMinute() == 29) {
            LoggerService.debug("XXXXXX begin broadcast:{}", nowLocalTime.getMinute());
            broadcast(conf.getBase().getId());
        }
    }

    private int getNextStartTime(long now) {
        long currentWeekStartTime = Time.startOfWeek(now) + getCurrentActivity().getEventDay() * Time.Day;
        if (now >= currentWeekStartTime) {
            currentWeekStartTime += Time.Week;
        }
        return (int) (currentWeekStartTime / 1000);
    }

    private void prepareNext(DungeonExplorerActivityState state) {
        state.setStartTime(getNextStartTime(System.currentTimeMillis()));
        DungeonExplorerService.instance.updateDungeonExplorerState(state);
        //更新当前活动状态为最新的
        curActivityState = state;
        LoggerService.debug("New activity start time:{}", state.getStartTime());
    }


    private void checkLocalHistoryRank(long activityId, int groupId, int period) {
        for (int i = 0; i < 10; ++i) {
            int round = period - i;
            if (round <= 0) {
                break;
            }
            List<DungeonExplorerGlobalScore> r = rankCacheMap.get(round);
            if (r == null) {
                List<DungeonExplorerGlobalScore> scoreList = queryRankFromDb(activityId, groupId, HISTORY_ACTIVITY_CACHE_RANK_COUNT, round, true);
                if (scoreList == null) {
                    scoreList = Lists.newArrayList();
                }
                rankCacheMap.put(round, scoreList);
            }
        }
        for (int i = 10; i <= 20; ++i) {
            int round = period - i;
            if (round < 0) {
                break;
            }
            rankCacheMap.remove(round);
        }
    }

    private void clearOutOfDateRankData(int oldPeriod) {
        int clearTargetPeriod = oldPeriod - 2;

        int minServerId = getMinServerIdOfCurDungeonPeriod(getCurrentActivityId(), oldPeriod);
        if (clearTargetPeriod > 0 && ConstantConfig.server_id == minServerId) {
            LoggerService.debug("Start global clear history rank data");

            clearData(currentActivity.getId(), clearTargetPeriod, false);
        }

        if (clearTargetPeriod > 9) {
            LoggerService.debug("Start local clear history rank data");
            clearData(currentActivity.getId(), oldPeriod - 9, true);
        }
    }


    public RPCQueryDungeonExplorerRank.Response queryActivityRank(long currentActivityId, UserInfo user) {
        RPCQueryDungeonExplorerRank.Response response = new RPCQueryDungeonExplorerRank.Response();
        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(currentActivityId);
        int nowInt = Time.nowInt();
        int period = activityState.getPeriod();
        int rankCount = DungeonExplorerActivityManager.CURRENT_ACTIVITY_CACHE_RANK_COUNT;
        if (nowInt < activityState.getStartTime()) {
            rankCount = InCityWarActivityManager.HISTORY_ACTIVITY_CACHE_RANK_COUNT;
        }

        ViewDungeonExplorerRank currentRank = new ViewDungeonExplorerRank();
        currentRank.periodId = period;
        response.currentRank = currentRank;
        response.currentRank.ranks = queryRankList(period, rankCount);
        int historyRank = 0;
        for (int periodIndex = period - 1; periodIndex > 0; periodIndex--) {
            ViewDungeonExplorerRank view = new ViewDungeonExplorerRank();
            view.periodId = periodIndex;
            view.ranks = queryRankList(periodIndex, InCityWarActivityManager.HISTORY_ACTIVITY_CACHE_RANK_COUNT);
            if (view.ranks.size() == 0) {
                continue;
            }
            response.historyRanks.add(view);
            historyRank++;
            if (historyRank >= 10) {
                break;
            }
        }

        UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), currentActivityId, period);
        response.curUserRank = DungeonExplorerActivityManager.instance.queryUserRank(activity, DungeonExplorerActivityManager.instance.getCurrentActivity());
        return response;
    }

    public RPCQueryDungeonExplorerAttackZombieMonsterRank.Response queryActivityAttackZombieScoreRank(long currentActivityId, UserInfo user) {
        RPCQueryDungeonExplorerAttackZombieMonsterRank.Response response = new RPCQueryDungeonExplorerAttackZombieMonsterRank.Response();
        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(currentActivityId);
        int period = activityState.getPeriod();
        int rankCount = SystemConfigService.instance.getDungeonExplorerRankCacheNum();

        response.ranks = queryAttackZombieMonsterRankList(period, rankCount);
        UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), currentActivityId, period);
        int rank = DungeonExplorerActivityManager.instance.queryUserAttackZombieScoreRank(activity, DungeonExplorerActivityManager.instance.getCurrentActivity());
        response.curUserRank = rank;
        if (activity == null) {
            activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), currentActivityId, period - 1);
        }
        if (activity != null) {
            int maxRank = DungeonExplorerActivityManager.instance.queryUserAttackZombieScoreMaxRank(activity.getAttackZombieMonsterMaxScore(), activity.getAttackZombieMonsterMaxScoreUpdateTimeInt(), DungeonExplorerActivityManager.instance.getCurrentActivity());
            response.curMaxUserRank = maxRank;
        }

        if (activity != null) {
            response.myScore = activity.getAttackZombieMonsterScore();
            response.myMaxScore = activity.getAttackZombieMonsterMaxScore();
        } else {
            response.myScore = 0;
            response.myMaxScore = DungeonExplorerActivityManager.instance.queryUserAttackZombieScoreMax(user.getId()).intValue();

            int maxRank = DungeonExplorerActivityManager.instance.queryUserAttackZombieScoreMaxRank(response.myMaxScore, response.myMaxScore, DungeonExplorerActivityManager.instance.getCurrentActivity());
            response.curMaxUserRank = maxRank;
        }
        response.zombieMonsterInWhichFloor = ConfigManager.getInstance().getZomblieMonsterFloorNum();

        response.maxRanks = queryAttackZombieMosterMaxRankList(rankCount);


        return response;
    }


    public List<ViewUserSimple> queryRankList(int actPeriod, int count) {
        List<DungeonExplorerGlobalScore> list = Lists.newArrayList();
        DungeonExplorerActivityState state = DungeonExplorerActivityManager.instance.getCurActivityState();
        //当前期的排行数据走10s单独刷新
        if (state != null && actPeriod == state.getPeriod()) {
            if (checkRefreshInterval()) {
                list = rankCacheMap.get(actPeriod);
            } else {
                list = queryRankFromDb(this.getCurrentActivityId(), currentActivity.getGroupId(), count, actPeriod, false);
            }
        } else {
            //历史排行走缓存取数据
            list = rankCacheMap.get(actPeriod);
        }
        if (list == null) {
            return Lists.newArrayList();
        } else {
            List<ViewUserSimple> views = Lists.newArrayList();
            for (int i = 0; i < Math.min(count, list.size()); ++i) {
                DungeonExplorerGlobalScore score = list.get(i);
                ViewUserSimple viewUser = new ViewUserSimple();
                viewUser.id = score.getUserId();
                viewUser.name = score.getUserName();
                viewUser.allianceId = score.getAllianceId();
                viewUser.allianceShortName = score.getAllianceShortName();
                viewUser.serverId = score.getServerId();
                viewUser.commonRankIndex = i + 1;
                viewUser.commnRankScore = score.getScore();

                int cnServerId = GameUtility.transferServerIdByDataServerId(score.getServerId());
                viewUser.cnServerId = cnServerId > 0 ? cnServerId : null;
                views.add(viewUser);
            }
            return views;
        }
    }

    public List<ViewUserSimple> queryAttackZombieMonsterRankList(int actPeriod, int count) {
        List<DungeonExplorerAttackZombieMosterGlobalScore> list = Lists.newArrayList();
        DungeonExplorerActivityState state = DungeonExplorerActivityManager.instance.getCurActivityState();
        //当前期的排行数据走10s单独刷新
        if (state != null && actPeriod == state.getPeriod()) {
            if (checkAttackZombieSoldierRefreshInterval()) {
                list = attackZombieMonsterCacheMap.get(actPeriod);
            } else {
                list = queryAttackZombieMonsterRankFromDb(this.getCurrentActivityId(), currentActivity.getGroupId(), count, actPeriod);
            }
        } else {
            //历史排行走缓存取数据
            list = attackZombieMonsterCacheMap.get(actPeriod);
        }
        if (list == null) {
            return Lists.newArrayList();
        } else {
            List<ViewUserSimple> views = Lists.newArrayList();
            for (int i = 0; i < Math.min(count, list.size()); ++i) {
                DungeonExplorerAttackZombieMosterGlobalScore attackZombileMonsterScore = list.get(i);
                ViewUserSimple viewUser = new ViewUserSimple();
                viewUser.id = attackZombileMonsterScore.getUserId();
                viewUser.name = attackZombileMonsterScore.getUserName();
                viewUser.allianceId = attackZombileMonsterScore.getAllianceId();
                viewUser.allianceShortName = attackZombileMonsterScore.getAllianceShortName();
                viewUser.serverId = attackZombileMonsterScore.getServerId();
                viewUser.commonRankIndex = i + 1;
                viewUser.commnRankScore = attackZombileMonsterScore.getScore();

                int cnServerId = GameUtility.transferServerIdByDataServerId(attackZombileMonsterScore.getServerId());
                viewUser.cnServerId = cnServerId > 0 ? cnServerId : null;
                views.add(viewUser);
            }
            return views;
        }
    }

    public List<ViewUserSimple> queryAttackZombieMosterMaxRankList(int count) {
        List<DungeonExplorerAttackZombieMosterMaxGlobalScore> list = Lists.newArrayList();
        //历史得排行数据走10s单独刷新
        if (checkRefreshAttackZombieSoldierMaxInterval()) {
            list = attackZombieMonsterMaxCacheMap.get(1);
        } else {
            list = queryAttackZombieMonsterMaxRankFromDb(currentActivity.getGroupId(), count);
        }
        if (list == null) {
            return Lists.newArrayList();
        } else {
            List<ViewUserSimple> views = Lists.newArrayList();
            for (int i = 0; i < Math.min(count, list.size()); ++i) {
                DungeonExplorerAttackZombieMosterMaxGlobalScore score = list.get(i);
                ViewUserSimple viewUser = new ViewUserSimple();
                viewUser.id = score.getUserId();
                viewUser.name = score.getUserName();
                viewUser.allianceId = score.getAllianceId();
                viewUser.allianceShortName = score.getAllianceShortName();
                viewUser.serverId = score.getServerId();
                viewUser.commonRankIndex = i + 1;
                viewUser.commnRankScore = score.getScore();

                int cnServerId = GameUtility.transferServerIdByDataServerId(score.getServerId());
                viewUser.cnServerId = cnServerId > 0 ? cnServerId : null;
                views.add(viewUser);
            }
            return views;
        }
    }

    public int queryUserRank(UserDungeonExplorerActivity userActivity, DungeonExplorerActivityConf conf) {
        if (userActivity == null || userActivity.getPartNum() == 0) {
            return -1;
        }
        JdbcDBTool dbtool = DungeonExplorerService.instance.getStorageManager().getReadCrossMineDbTool();
        int rank = dbtool.getJdbcTemplate().queryForInt(
                "select count(*) from " + DungeonExplorerGlobalScore.EntryTableName
                        + " where activity_id=? and group_id=? and period = ? and (score > ? or (score = ? and add_time < ?)) ",
                new Object[]{conf.getBase().getId(), conf.getGroupId(), userActivity.getPeriod(), userActivity.getPartNum(), userActivity.getPartNum(),
                        userActivity.getUpdatePartNumTimeStamp()});

        rank += 1;

        LoggerService.debug("Dungeon:select count(*) from {} where activity_id={} and group_id={} and period = {} and (score > {} or (score = {} and add_time" +
                        " < {})) ,result = {}",
                DungeonExplorerGlobalScore.EntryTableName, conf.getBase().getId(), conf.getGroupId(), userActivity.getPeriod(), userActivity.getPartNum(),
                userActivity.getPartNum(), userActivity.getUpdatePartNumTimeStamp(), rank);
        return rank;
    }

    public int queryUserAttackZombieScoreRank(UserDungeonExplorerActivity userActivity, DungeonExplorerActivityConf conf) {
        if (userActivity == null || userActivity.getAttackZombieMonsterScore() == 0) {
            return -1;
        }
        JdbcDBTool dbtool = DungeonExplorerService.instance.getStorageManager().getReadCrossMineDbTool();

        String sql = "select count(*) from " + DungeonExplorerAttackZombieMosterGlobalScore.EntryTableName + " where activity_id=? and group_id=? and period = ? and (score > ? or (score = ? and add_time < ?)) ";
        int rank = dbtool.getJdbcTemplate().queryForInt(sql, new Object[]{conf.getBase().getId(), conf.getGroupId(), userActivity.getPeriod(), userActivity.getAttackZombieMonsterScore(), userActivity.getAttackZombieMonsterScore(),
                userActivity.getAttackZombieMonsterScoreUpdateTimeInt()});

        rank += 1;

        LoggerService.debug("Dungeon:select count(*) from {} where activity_id={} and group_id={} and period = {} and (score > {} or (score = {} and add_time < {})) ,result = {}",
                DungeonExplorerAttackZombieMosterGlobalScore.EntryTableName, conf.getBase().getId(), conf.getGroupId(), userActivity.getPeriod(), userActivity.getPartNum(),
                userActivity.getPartNum(), userActivity.getUpdatePartNumTimeStamp(), rank);
        return rank;
    }

    public int queryUserAttackZombieScoreMaxRank(long maxScore, int timeInt, DungeonExplorerActivityConf conf) {
        if (maxScore == 0) {
            return -1;
        }
        JdbcDBTool dbtool = DungeonExplorerService.instance.getStorageManager().getReadCrossMineDbTool();
        String sql = "select count(*) from " + DungeonExplorerAttackZombieMosterMaxGlobalScore.EntryTableName + " where  group_id=? and (score > ? or (score = ? and add_time < ?)) ";
        int rank = dbtool.getJdbcTemplate().queryForInt(sql, new Object[]{conf.getGroupId(), maxScore, maxScore, timeInt});

        rank += 1;

        LoggerService.debug("Dungeon:select count(*) from {} where activity_id={} and group_id={} and period = {} and (score > {} or (score = {} and add_time < {})) ,result = {}",
                DungeonExplorerAttackZombieMosterMaxGlobalScore.EntryTableName, conf.getBase().getId(), conf.getGroupId(), maxScore,
                maxScore, timeInt, rank);
        return rank;
    }


    public Long queryUserAttackZombieScoreMax(long userId) {
        String sql = "select * from " + DungeonExplorerAttackZombieMosterMaxGlobalScore.EntryTableName + " where user_id = ?";
        List<DungeonExplorerAttackZombieMosterMaxGlobalScore> list = DungeonExplorerService.instance.getStorageManager().getReadCrossMineDbTool().queryList(sql, DungeonExplorerAttackZombieMosterMaxGlobalScore.class, new Object[]{userId});
        if (list.size() > 0) {
            DungeonExplorerAttackZombieMosterMaxGlobalScore maxScoreObj = list.get(0);
            return maxScoreObj.getScore();
        }
        return 0L;
    }

    public void refreshDungeonExplorerGlobalScoreToCross(long userId, long partNum) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                DungeonExplorerActivityConf actConf = getCurrentActivity();
                JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
                long activityId = actConf.getBase().getId();
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                String userName = user.getName();
                long allianceId = user.getAllianceId();
                String allianceShortName = null;
                if (user.hasAlliance()) {
                    WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                    if (alliance != null) {
                        allianceShortName = alliance.getShortName();
                    }
                }
                DungeonExplorerActivityState state = DungeonExplorerService.instance.getActivityState(actConf.getId());
                List<DungeonExplorerGlobalScore> list = dbTool.queryList("select * from " + DungeonExplorerGlobalScore.EntryTableName + " where user_id=? and " +
                        "activity_id=? and period = ?", DungeonExplorerGlobalScore.class, new Object[]{userId, activityId, state.getPeriod()});
                boolean update = list.size() > 0;

                DungeonExplorerGlobalScore scoreRecord = update ? list.get(0) : new DungeonExplorerGlobalScore();
                scoreRecord.setUserId(userId);
                scoreRecord.setActivityId(activityId);
                scoreRecord.setGroupId(actConf.getGroupId());
                scoreRecord.setUserName(userName);
                scoreRecord.setAllianceId(allianceId);
                scoreRecord.setAllianceShortName(allianceShortName);
                scoreRecord.setScore(partNum);
                scoreRecord.setAddTime(System.currentTimeMillis());
                scoreRecord.setServerId(ConstantConfig.server_id);
                scoreRecord.setPeriod(getCurPeriod());
                if (update) {
                    dbTool.update(scoreRecord);
                } else {
                    dbTool.save(scoreRecord);
                }
            }
        });
    }

    public void refreshAttackZombieMonsterGlobalScoreToCross(long userId, long score) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                DungeonExplorerActivityConf actConf = getCurrentActivity();
                JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
                long activityId = actConf.getBase().getId();
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                String userName = user.getName();
                long allianceId = user.getAllianceId();
                String allianceShortName = null;
                if (user.hasAlliance()) {
                    WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                    if (alliance != null) {
                        allianceShortName = alliance.getShortName();
                    }
                }
                int curPeriod = getCurPeriod();
                List<DungeonExplorerAttackZombieMosterGlobalScore> list = dbTool.queryList("select * from " + DungeonExplorerAttackZombieMosterGlobalScore.EntryTableName + " where user_id=? and " +
                        "activity_id=? and group_Id =? and period = ?", DungeonExplorerAttackZombieMosterGlobalScore.class, new Object[]{userId, activityId, actConf.getGroupId(), curPeriod});
                boolean update = list.size() > 0;

                DungeonExplorerAttackZombieMosterGlobalScore zombieScoreRecord = update ? list.get(0) : new DungeonExplorerAttackZombieMosterGlobalScore();
                zombieScoreRecord.setUserId(userId);
                zombieScoreRecord.setActivityId(activityId);
                zombieScoreRecord.setGroupId(actConf.getGroupId());
                zombieScoreRecord.setUserName(userName);
                zombieScoreRecord.setAllianceId(allianceId);
                zombieScoreRecord.setAllianceShortName(allianceShortName);
                zombieScoreRecord.setScore(score);
                zombieScoreRecord.setAddTime(System.currentTimeMillis());
                zombieScoreRecord.setServerId(ConstantConfig.server_id);


                zombieScoreRecord.setPeriod(curPeriod);
                if (update) {
                    LoggerService.debug("dungeon explorer user {}- attack zombie monster update global score:{},", zombieScoreRecord.getUserId(), score);
                    dbTool.update(zombieScoreRecord);
                } else {
                    LoggerService.debug("dungeon explorer user {}- attack zombie monster create global score:{}, ", zombieScoreRecord.getUserId(), score);
                    dbTool.save(zombieScoreRecord);
                }

                List<DungeonExplorerAttackZombieMosterMaxGlobalScore> maxScoreList = dbTool.queryList("select * from " + DungeonExplorerAttackZombieMosterMaxGlobalScore.EntryTableName + " where user_id=?",
                        DungeonExplorerAttackZombieMosterMaxGlobalScore.class, new Object[]{userId});
                boolean updateMax = maxScoreList.size() > 0;

                DungeonExplorerAttackZombieMosterMaxGlobalScore maxScoreRecord = updateMax ? maxScoreList.get(0) : new DungeonExplorerAttackZombieMosterMaxGlobalScore();

                if (updateMax) {
                    boolean entryUpdate = false;
                    if (score > maxScoreRecord.getScore()) {
                        maxScoreRecord.setAddTime(System.currentTimeMillis());
                        LoggerService.debug("dungeon explorer user {}- attack zombie monster update global max:{}, oldMax:{}", maxScoreRecord.getUserId(), score, maxScoreRecord.getScore());
                        maxScoreRecord.setScore(score);
                        entryUpdate = true;
                    }
                    if (!StringUtils.equals(maxScoreRecord.getUserName(), userName)) {
                        maxScoreRecord.setUserName(userName);
                        entryUpdate = true;
                    }
                    if (maxScoreRecord.getGroupId() != actConf.getGroupId()) {
                        maxScoreRecord.setGroupId(actConf.getGroupId());
                        entryUpdate = true;
                    }
                    if (maxScoreRecord.getAllianceId() != user.getAllianceId()) {
                        maxScoreRecord.setAllianceId(user.getAllianceId());
                        entryUpdate = true;
                    }
                    if (!StringUtils.equals(maxScoreRecord.getAllianceShortName(), allianceShortName)) {
                        maxScoreRecord.setAllianceShortName(allianceShortName);
                        entryUpdate = true;
                    }
                    if (maxScoreRecord.getServerId() != ConstantConfig.server_id) {
                        maxScoreRecord.setServerId(ConstantConfig.server_id);
                        entryUpdate = true;
                    }
                    if (entryUpdate) {
                        dbTool.update(maxScoreRecord);
                    }
                } else {
                    maxScoreRecord.setUserId(userId);
                    maxScoreRecord.setGroupId(actConf.getGroupId());
                    maxScoreRecord.setUserName(userName);
                    maxScoreRecord.setAllianceId(allianceId);
                    maxScoreRecord.setAllianceShortName(allianceShortName);
                    maxScoreRecord.setAddTime(System.currentTimeMillis());
                    maxScoreRecord.setServerId(ConstantConfig.server_id);
                    LoggerService.debug("dungeon explorer user {}- attack zombie monster create global max:{}, oldMax:{}", maxScoreRecord.getUserId(), score, maxScoreRecord.getScore());
                    maxScoreRecord.setScore(score);
                    dbTool.save(maxScoreRecord);
                }
            }
        });
    }


    public void sendActualRankReward(int oldPeriod, int oldGroup) {
        List<DungeonExplorerGlobalScore> scoreList = queryRankFromDb(currentActivity.getId(), oldGroup, -1, oldPeriod, false);
        sendActualRankReward(currentActivity.getId(), oldPeriod, scoreList);

        try {
            saveHistoryRank(oldPeriod, oldGroup);
        } catch (Exception e) {
            LoggerService.error("Transfer global score error", e);
        }

        try {
            clearOutOfDateRankData(oldPeriod);
        } catch (Exception e) {
            LoggerService.error("clear outOfDate rankData error", e);
        }

        try {
            if (ConstantConfig.server_id == 0) {
                testClearGlobalScore(-999);
            }
        } catch (Exception e) {
            LoggerService.error("Clear 0 server score rank", e);
        }
    }

    private void sendActualRankReward(long activityId, int num, List<DungeonExplorerGlobalScore> scoreList) {
        List<DungeonExplorerRankingRewardConf> confs = ConfigManager.getInstance().getDungeonExplorerRankingRewardConfList();
        LoggerService.debug("send dungeon explorer rank reward!id={}, num={}, usercount={}, confcount={}", activityId, num, scoreList.size(), confs.size());

        for (int index = 0, confIndex = 0; index < scoreList.size() && confIndex < confs.size(); index++) {
            DungeonExplorerGlobalScore score = scoreList.get(index);
            long userId = score.getUserId();

            LoggerService.debug("Insert dungeon ranking reward mail , uid is {}", userId);
            int rankNumber = index;
            while (confIndex < confs.size() && !confs.get(confIndex).inRank(rankNumber + 1)) {
                confIndex++;
            }
            if (confIndex < confs.size()) {
                List<Reward> rewards = confs.get(confIndex).getRewards();
                //只对本服账号发送邮件
                if (score.getServerId() == ConstantConfig.server_id) {
                    Mails.sendDungeonExplorerRankReward(userId, activityId, rankNumber, score.getScore(), rewards);
                    int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
                    if(rewardPopularity > 0) {
                        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                        if (wu != null) {
                            PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.dungeon, rewardPopularity, rewardPopularity);
                        }
                    }
                }
            }
        }
    }

    public void broadcast(long actId) {
        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actId);
        if (activityState == null) {
            LoggerService.debug("dungeon broadcast the activity is null, actId = {}", actId);
            return;
        }

        DungeonExplorerActivityConf activityConf = this.getCurrentActivity();
        if(activityConf==null){
            LoggerService.debug("dungeon broadcast the activity is null, actId = {}", actId);
            return;
        }

        List<DungeonExplorerGlobalScore> firstThreeUserScore = queryRankFromDb(actId, activityConf.getGroupId(), 3, activityState.getPeriod(), false);
        if (firstThreeUserScore == null || firstThreeUserScore.size() < 3) {
            LoggerService.debug("Current rank size is not enough for bradcasr :{}", firstThreeUserScore == null ? "NULL" : firstThreeUserScore.size());
            return;
        }
        String userName1 = String.format("(%s)%s", GameUtility.transferServerIdStrByDataServerId(firstThreeUserScore.get(0).getServerId()),
                firstThreeUserScore.get(0).getUserName());
        String userName2 = String.format("(%s)%s", GameUtility.transferServerIdStrByDataServerId(firstThreeUserScore.get(1).getServerId()),
                firstThreeUserScore.get(1).getUserName());
        String userName3 = String.format("(%s)%s", GameUtility.transferServerIdStrByDataServerId(firstThreeUserScore.get(2).getServerId()),
                firstThreeUserScore.get(2).getUserName());

        LoggerService.debug("Dungeon broadcast : {}", LocalDateTime.now());

        TickerNoticeService.instance.addDungeonExplorerBroadcast(userName1, userName2, userName3);

    }


    public int getMaxPeriodFromGroupServer(long actId) {
        String sql = "select max(period)  num from " + DungeonExplorerActivityServerGroup.EntryTableName + " where act_id = ? group by act_id";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        int num = (Integer)dbTool.getJdbcTemplate().query(sql, new Object[]{actId}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getInt("num");
                }
                return Integer.valueOf(0);
            }
        });
        return num;
    }

    public int getMinServerIdOfCurDungeonPeriod(long actId, int period) {
        String sql = "select min(server_id)  sid from " + DungeonExplorerActivityServerGroup.EntryTableName + " where  period = ? and act_id = ? group by " +
                "act_id";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        int num = (Integer) dbTool.getJdbcTemplate().query(sql, new Object[]{period, actId}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getInt("sid");
                }
                return Integer.valueOf(1);
            }
        });
        return num;
    }

    public int getCurPeriod() {
        if (curActivityState != null) {
            return curActivityState.getPeriod();
        }
        //运行中如果用户来更新零件数的时候肯定是对应当前的最大期数
        return getMaxPeriodFromGroupServer(getCurrentActivityId());
    }

    public DungeonExplorerActivityState getCurActivityState() {
        if (curActivityState == null) {
            LoggerService.debug("dungeon :Server has not refresh current activity state , need load from db");
            curActivityState = DungeonExplorerService.instance.getActivityState(currentActivity.getId());
        }
        return curActivityState;
    }

    public void setCurActivityState(DungeonExplorerActivityState curActivityState) {
        this.curActivityState = curActivityState;
    }

    /**
     * 按照指定时间运行分组程序，初步定于周六重置状态并执行生成
     *
     * @param ssoServerIds
     * @param activityServerIds
     * @param openTimeLimitServerIds
     * @param isTest
     */
    public void runGenServerGroup(List<Integer> ssoServerIds, List<Integer> activityServerIds, List<Integer> openTimeLimitServerIds, boolean isTest) {
        if (currentActivity == null) {
            LoggerService.debug("Dungeon explorer not exists, server id ={}", ConstantConfig.server_id);
            return;
        }
        LocalDateTime nowTime = LocalDateTime.now();
        if (isTest || nowTime.getDayOfWeek() == DayOfWeek.SUNDAY) {
            if (isTest || needInitGroup(currentActivity.id())) {
                if (!isTest) {
                    ssoServerIds = querySsoServerIds();
                    activityServerIds = queryActivityServerIds(currentActivity.getId());
                    openTimeLimitServerIds = queryServerOpenLoopLimitedServerIds(System.currentTimeMillis() - currentActivity.getProtectTime() * 1000);
                }
                List<Integer> realNeedGroupServerIds = firstChooseServerIdList(ssoServerIds, activityServerIds, openTimeLimitServerIds);


                //执行排序
                Collections.sort(realNeedGroupServerIds);

                int runServerId = -999;
                if (realNeedGroupServerIds.size() > 0) {
                    runServerId = realNeedGroupServerIds.get(0);
                }
                LoggerService.debug("Dungeon Explorer :Run Auto group server id is:{}", runServerId);

                if (isTest || runServerId == ConstantConfig.server_id) {
                    LoggerService.debug("Dungeon Explorer :Run Auto group server - Begin run ai group:{}", LocalDateTime.now());

                    if (currentActivity != null) {
                        runAiGroup(realNeedGroupServerIds);
                    }
                    LoggerService.debug("run server group success, time:{}", LocalDateTime.now());
                } else {
                    LoggerService.debug("Dungeon : serverId - {} is not run server, the runServerId is - {}", ConstantConfig.server_id, runServerId);
                }
            }
        }
    }

    private List<Integer> firstChooseServerIdList(List<Integer> ssoServerIds, List<Integer> activityServerIds, List<Integer> openTimeLimitServerIds) {
        LoggerService.debug("Run Auto group server- sso remove serverId before :{}", ssoServerIds);
        ssoServerIds.removeAll(openTimeLimitServerIds);
        LoggerService.debug("Run Auto group server - sso remove serverId after :{}", ssoServerIds);
        LoggerService.debug("sso removed serverId is :{}", openTimeLimitServerIds);

        LoggerService.debug("Run Auto group server - activity remove serverId before:{}", activityServerIds);
        activityServerIds.removeAll(openTimeLimitServerIds);
        LoggerService.debug("Run Auto group server - activity remove serverId after:{}", activityServerIds);
        LoggerService.debug("Run Auto group server - activity wanted remove serverId :{}", openTimeLimitServerIds);
        List<Integer> firstChoosedServerIds = Lists.newArrayList();
        LoggerService.debug("Run Auto group server - choosed serverId before choose remove :{}", activityServerIds);
        for (Integer ssoSid : ssoServerIds) {
            if (activityServerIds.contains(ssoSid)) {
                firstChoosedServerIds.add(ssoSid);
            }
        }
        LoggerService.debug("Run Auto group server - choosed serverId after choose remove :{}", firstChoosedServerIds);
        return firstChoosedServerIds;
    }

    public void updateGenServerGroupFlag(int status) {
        String sql = "update " + DungeonExplorerAutoGroupFlag.EntryTableName + " set status = ? , time_int = ? where id = 1";
        DungeonExplorerService.instance.getStorageManager().getWriteCrossMineDbTool().executeUpdate(sql, new Object[]{status, Time.nowInt()});
    }


    private List<Integer> querySsoServerIds() {
        JdbcTemplate ssoJdbcTemplate = GameStorageManager.getInstance().getMysqlStorageProvider().getSsoJdbcTemplate();
        List<Integer> serverIds = ssoJdbcTemplate.query("select id from server_info where id > 0 and id < 9999 and merge_server_id=0 and status=1 order by id asc",
                new Object[]{},
                new RowMapper() {
                    @Override
                    public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                        int serverId = rs.getInt("id");
                        return serverId;
                    }
                });

        return serverIds;
    }

    private List<Integer> queryActivityServerIds(long actId) {
        JdbcDBTool activityDBTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "select server.server_id as sid from activity_server server  where server.activity_id =? and server.enable=1";
        List<Integer> serverIds = (List<Integer>) activityDBTool.getJdbcTemplate().query(sql, new Object[]{actId},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Integer> resList = Lists.newArrayList();
                        while (rs.next()) {
                            int sid = rs.getInt("sid");
                            resList.add(sid);
                        }
                        return resList;
                    }
                });
        return serverIds;
    }

    private List<Integer> queryServerOpenLoopLimitedServerIds(long openTime) {
        JdbcDBTool activityDBTool = GameStorageManager.getInstance().getActivityDBTool();

        String sql = "select server_id as sid from server_loop_open_time  where open_time > ?";
        List<Integer> serverIds = (List<Integer>) activityDBTool.getJdbcTemplate().query(sql, new Object[]{openTime},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Integer> resList = Lists.newArrayList();
                        while (rs.next()) {
                            int sid = rs.getInt("sid");
                            resList.add(sid);
                        }
                        return resList;
                    }
                });
        return serverIds;
    }

    public boolean runAiGroup(List<Integer> serverIds) {

        JdbcDBTool crossMineWriteDBTool = DungeonExplorerService.instance.getStorageManager().getWriteCrossMineDbTool();

        int maxPeriod = getMaxPeriodFromGroupServer(currentActivity.getId());
        //删除大于5期的分组信息
        clearOutOfDateGroup(currentActivity.getId(), maxPeriod - 5);

        int serverIdSize = serverIds.size();

        int serverIdIndex = 0;
        int groupIdIndex = 1;
        List<DungeonExplorerActivityServerGroup> lastServerGroups = Lists.newArrayList();
        //1.按照所有配置执行分组
        List<Integer> tempServerIds = Lists.newArrayList();
        for (DungeonExplorerActivityConf.AiGroupItem aiGroupItem : currentActivity.getAiGroupItemMap().values()) {
            LoggerService.debug("Run Auto group server - serverIdIndex =, aiGroupItem.getPoolSize() = {} ", aiGroupItem);

            // 2 : 可以执行满第一条的情况
            tempServerIds.clear();
            tempServerIds.addAll(serverIds);
            List<Integer> serverIdSubList = null;
            if (serverIdIndex + aiGroupItem.getPoolSize() <= serverIdSize) {
                serverIdSubList = tempServerIds.subList(serverIdIndex, serverIdIndex + aiGroupItem.getPoolSize());
                groupIdIndex = randomServerGroup(serverIdSubList, aiGroupItem.getEachGroupNum(), groupIdIndex, maxPeriod + 1, crossMineWriteDBTool, lastServerGroups);
                LoggerService.debug("Run Auto group server - serverIdIndex = {}, aiGroupItem.getPoolSize() = {} ", serverIdIndex, aiGroupItem.getPoolSize());
                serverIdIndex += aiGroupItem.getPoolSize();
            } else {
                int remainNum = serverIdSize - serverIdIndex;
                if (remainNum < aiGroupItem.getEachGroupNum()) {
                    return dealRemainServerIds(crossMineWriteDBTool, maxPeriod + 1, serverIdIndex, groupIdIndex, lastServerGroups, tempServerIds, remainNum);
                } else {
                    int remainServerIdSize = serverIdSize - serverIdIndex;

                    for (int i = 0; i < remainServerIdSize / aiGroupItem.getEachGroupNum(); i++) {
                        tempServerIds.clear();
                        tempServerIds.addAll(serverIds);
                        if (serverIdIndex + aiGroupItem.getEachGroupNum() <= serverIdSize) {
                            serverIdSubList = tempServerIds.subList(serverIdIndex, serverIdIndex + aiGroupItem.getEachGroupNum());
                            groupIdIndex = randomServerGroup(serverIdSubList, aiGroupItem.getEachGroupNum(), groupIdIndex, maxPeriod + 1, crossMineWriteDBTool, lastServerGroups);
                            serverIdIndex += aiGroupItem.getEachGroupNum();
                        }
                    }
                    tempServerIds.clear();
                    tempServerIds.addAll(serverIds);
                    int secondRemainNum = serverIdSize - serverIdIndex;
                    return dealRemainServerIds(crossMineWriteDBTool, maxPeriod + 1, serverIdIndex, groupIdIndex, lastServerGroups, tempServerIds, secondRemainNum);
                }
            }
        }

        //2.如果出现了服务器数目比配置数目大的情形执行将剩余点服务器数目按照最后一个分组的情况执行设置分组ID
        if (serverIdSize > currentActivity.getConfServerIdSize()) {
            DungeonExplorerActivityConf.AiGroupItem aiGroupItem = currentActivity.getLastAiGroup();
            while (serverIdIndex < serverIdSize) {
                tempServerIds.clear();
                tempServerIds.addAll(serverIds);
                List<Integer> serverIdSubList = null;
                if (serverIdIndex + aiGroupItem.getPoolSize() <= serverIdSize) {
                    serverIdSubList = tempServerIds.subList(serverIdIndex, serverIdIndex + aiGroupItem.getPoolSize());
                    groupIdIndex = randomServerGroup(serverIdSubList, aiGroupItem.getEachGroupNum(), groupIdIndex, maxPeriod + 1, crossMineWriteDBTool, lastServerGroups);
                    serverIdIndex += aiGroupItem.getPoolSize();
                } else {
                    int remainNum = serverIdSize - serverIdIndex;
                    if (remainNum < aiGroupItem.getEachGroupNum()) {
                        tempServerIds.clear();
                        tempServerIds.addAll(serverIds);
                        return dealRemainServerIds(crossMineWriteDBTool, maxPeriod + 1, serverIdIndex, groupIdIndex, lastServerGroups, tempServerIds, remainNum);
                    } else {
                        int remainServerIdSize = serverIdSize - serverIdIndex;
                        for (int i = 0; i < remainServerIdSize / aiGroupItem.getEachGroupNum(); i++) {
                            if (serverIdIndex + aiGroupItem.getEachGroupNum() <= serverIdSize) {
                                tempServerIds.clear();
                                tempServerIds.addAll(serverIds);
                                serverIdSubList = tempServerIds.subList(serverIdIndex, serverIdIndex + aiGroupItem.getEachGroupNum());
                                groupIdIndex = randomServerGroup(serverIdSubList, aiGroupItem.getEachGroupNum(), groupIdIndex, maxPeriod + 1, crossMineWriteDBTool, lastServerGroups);
                                serverIdIndex += aiGroupItem.getEachGroupNum();
                            }
                        }
                        tempServerIds.clear();
                        tempServerIds.addAll(serverIds);
                        int secondRemainNum = serverIdSize - serverIdIndex;
                        return dealRemainServerIds(crossMineWriteDBTool, maxPeriod + 1, serverIdIndex, groupIdIndex, lastServerGroups, tempServerIds, secondRemainNum);
                    }
                }
            }
        }
        createCrossState(currentActivity.id(), maxPeriod + 1);
        return true;
    }

    private boolean dealRemainServerIds(JdbcDBTool crossMineWriteDBTool, int maxPeriod, int serverIdIndex, int groupIdIndex, List<DungeonExplorerActivityServerGroup> lastServerGroups, List<Integer> tempServerIds, int remainNum) {
        if (remainNum == 1) {
            List<Integer> remainServerIds = tempServerIds.subList(serverIdIndex, serverIdIndex + remainNum);
            DungeonExplorerActivityServerGroup lastServerGroup = sortServerIds(lastServerGroups);
            //更新最末的已经分组的serverGroup的groupId数据
            updateLastServerGroupObj(crossMineWriteDBTool, lastServerGroup);
            //保存服务器列表中的最后一个服务器的分组信息
            saveLastServerIdGroup(crossMineWriteDBTool, remainServerIds, lastServerGroup);
            // return true;
        } else {
            List<Integer> remainServerIds = tempServerIds.subList(serverIdIndex, serverIdIndex + remainNum);
            //如果分组在2~eachGroupNum之间，直接设置为分组ID+1给所有的服务器ID
            generateRemainServerIdsIntoGroup(crossMineWriteDBTool, maxPeriod, groupIdIndex, lastServerGroups, remainServerIds);
            // return true;
        }
        createCrossState(currentActivity.id(), maxPeriod);
        return true;
    }

    private void generateRemainServerIdsIntoGroup(JdbcDBTool crossMineWriteDBTool, int nextPeriod, int groupIdIndex, List<DungeonExplorerActivityServerGroup> lastServerGroups, List<Integer> serverIdSubList) {
        for (Integer sid : serverIdSubList) {
            saveGroupInfo(currentActivity.getId(), groupIdIndex, nextPeriod, crossMineWriteDBTool, sid, lastServerGroups);
        }
    }


    private DungeonExplorerActivityServerGroup sortServerIds(List<DungeonExplorerActivityServerGroup> lastServerGroups) {
        DungeonExplorerActivityServerGroup group = null;
        int serverId = 0;
        for (DungeonExplorerActivityServerGroup g : lastServerGroups) {
            if (g.getServerId() > serverId) {
                serverId = g.getServerId();
                group = g;
            }

        }
        return group;
    }

    private void saveLastServerIdGroup(JdbcDBTool crossMineWriteDBTool, List<Integer> serverIdSubList, DungeonExplorerActivityServerGroup lastServerGroup) {
        int lastPeriod = 0;
        long lastActId = currentActivity.getId();
        int lastGroup = 0;
        if (lastServerGroup == null) {
            lastPeriod = 0;
            lastGroup = 0;
        } else {
            lastPeriod = lastServerGroup.getPeriod();
            lastGroup = lastServerGroup.getGroupId();
        }
        DungeonExplorerActivityServerGroup newServerGroup = new DungeonExplorerActivityServerGroup();
        newServerGroup.setPeriod(lastPeriod);
        newServerGroup.setActId(lastActId);
        newServerGroup.setServerId(serverIdSubList.get(0));
        newServerGroup.setGroupId(lastGroup + 1);
        newServerGroup.setCreateTimeInt(Time.nowInt());
        crossMineWriteDBTool.save(newServerGroup);
    }

    private void updateLastServerGroupObj(JdbcDBTool crossMineWriteDBTool, DungeonExplorerActivityServerGroup lastServerGroup) {
        if (lastServerGroup == null) {
            return;
        }
        String sql = "update " + DungeonExplorerActivityServerGroup.EntryTableName + " set group_id = ? , create_time_int = ? where server_id = ? " +
                "and period = ? and act_id = ?";
        crossMineWriteDBTool.executeUpdate(sql, new Object[]{lastServerGroup.getGroupId() + 1, Time.nowInt(),
                lastServerGroup.getServerId(), lastServerGroup.getPeriod(), lastServerGroup.getActId()});
        LoggerService.debug("Run Auto group server - serverGrop = {}", lastServerGroup);
        LoggerService.debug("Run Auto group server -sql={}, params={}", sql, String.format("%s-%s-%s-%s", lastServerGroup.getGroupId() + 1, Time.nowInt(),
                lastServerGroup.getPeriod(),
                lastServerGroup.getServerId()));
    }


    private int randomServerGroup(List<Integer> poolServerIds, int eachGroupNum, int groupId, int period, JdbcDBTool crossMineWriteDbTool, List<DungeonExplorerActivityServerGroup> serverGroups) {
        RandomElementFactory<Integer> factory = new RandomElementFactory<>();
        for (Integer serverId : poolServerIds) {
            factory.add(serverId, 100);
        }
        serverGroups.clear();
        int poolSize = poolServerIds.size();

        for (int i = 0; i < poolSize; i++) {
            if (i == 0) {
                int choosedServerId = randomAndChangePool(factory, poolServerIds);

                saveGroupInfo(currentActivity.getId(), groupId, period, crossMineWriteDbTool, choosedServerId, serverGroups);
            } else {
                RandomElementFactory<Integer> tempFactory = new RandomElementFactory<>();
                for (Integer serverId : poolServerIds) {
                    tempFactory.add(serverId, 100);
                }
                int choosedServerId = randomAndChangePool(tempFactory, poolServerIds);
                saveGroupInfo(currentActivity.getId(), groupId, period, crossMineWriteDbTool, choosedServerId, serverGroups);

                if ((i + 1) % eachGroupNum == 0) {
                    //每次满了一组后将groupId增大1
                    groupId += 1;

                }
                //满足一期保存最后一期的后三个serverId
                if (i % eachGroupNum == 0) {
                    serverGroups.clear();
                }

            }
        }

        return groupId;

    }

    private void saveGroupInfo(long actId, int groupId, int nextPeriod, JdbcDBTool crossMineWriteDbTool, int choosedServerId,
                               List<DungeonExplorerActivityServerGroup> serverGroups) {
        DungeonExplorerActivityServerGroup gruopObject = new DungeonExplorerActivityServerGroup();
        gruopObject.setActId(actId);
        gruopObject.setGroupId(groupId);
        gruopObject.setServerId(choosedServerId);
        gruopObject.setPeriod(nextPeriod);
        gruopObject.setCreateTimeInt(Time.nowInt());

        serverGroups.add(gruopObject);
        crossMineWriteDbTool.save(gruopObject);
    }

    private Integer randomAndChangePool(RandomElementFactory<Integer> factroy, List<Integer> seeds) {
        Integer serverId = factroy.get();
        seeds.remove(serverId);
        return serverId;
    }


    public int queryCurGroupIdFromCrossMineDB(long actId, int maxPeriod) {
        String sql = "select group_id from " + DungeonExplorerActivityServerGroup.EntryTableName + " where server_id = ? and period = ? and act_id = ? ";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        int num = (Integer) dbTool.getJdbcTemplate().query(sql, new Object[]{ConstantConfig.server_id, maxPeriod, actId},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getInt("group_id");
                        }
                        return Integer.valueOf(-1);
                    }
                });
        return num;
    }

    public DungeonExplorerAutoGroupFlag queryAutoGroupStatus() {
        String sql = "select * from " + DungeonExplorerAutoGroupFlag.EntryTableName + " where id = 1";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        DungeonExplorerAutoGroupFlag flag = (DungeonExplorerAutoGroupFlag) dbTool.getJdbcTemplate().query(sql, new Object[]{},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            int id = rs.getInt("id");
                            int timeInt = rs.getInt("time_int");
                            int status = rs.getInt("status");
                            return new DungeonExplorerAutoGroupFlag(id, status, timeInt);
                        }
                        return null;
                    }
                });
        return flag;
    }

    public void clearOutOfDateGroup(long actId, int period) {
        String sql = "delete from " + DungeonExplorerActivityServerGroup.EntryTableName + " where act_id = ? and period <= ?";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
        dbTool.getJdbcTemplate().update(sql, new Object[]{actId, period});
    }

    public List<ViewHandOfMidasBuyItem> getViewsForBuyWhenLogin(UserInfo user) {
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();

        if (actConf == null) {
            return null;
        }

        return DungeonExplorerService.instance.getViewHandOfMidasBuyItemsWhenLogin(user);
    }

    /*public void clearRankNumCache() {
        this.userLastRefreshMap.clear();
        this.rankNumCacheMap.clear();
    }*/

    /*******************************************************************************************************************************************************
     * *****************************************以下为测试方法调用的内容***************************************************************************************
     *******************************************************************************************************************************************************/

    public void testDeleteServerGroup() {
        int maxPeriod = getMaxPeriodFromGroupServer(currentActivity.getId());
        String sql = "delete from " + DungeonExplorerActivityServerGroup.EntryTableName + " where act_id = ? and  period = ?";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
        dbTool.getJdbcTemplate().update(sql, new Object[]{currentActivity.getId(), maxPeriod + 1});
    }

    public List<DungeonExplorerActivityServerGroup> testGetAllServerGroup() {
        JdbcDBTool corssMineReadDBTool = DungeonExplorerService.instance.getStorageManager().getReadCrossMineDbTool();
        List<DungeonExplorerActivityServerGroup> serverGroups =
                corssMineReadDBTool.queryList("select * from " + DungeonExplorerActivityServerGroup.EntryTableName,
                        DungeonExplorerActivityServerGroup.class, new Object[]{});

        return serverGroups;
    }

    public void testRunGenServerGroup(int period) {
        int maxPeriod = period > 0 ? period : getMaxPeriodFromGroupServer(currentActivity.getId());
        int maxServerGroupPeriod = testGetMaxServerGroupPeriod();
        if (maxPeriod + 1 == maxServerGroupPeriod) {
            LoggerService.debug("The server group already run :{}", LocalDateTime.now());
            return;
        }

        List<Integer> ssoServerIds = querySsoServerIds();
        List<Integer> activityServerIds = queryActivityServerIds(currentActivity.getId());
        List<Integer> openTimeLimitServerIds =
                queryServerOpenLoopLimitedServerIds(Time.nowLong() - currentActivity.getProtectTime() * 1000L);
        List<Integer> realNeedGroupServerIds = firstChooseServerIdList(ssoServerIds, activityServerIds, openTimeLimitServerIds);


        //执行排序
        Collections.sort(realNeedGroupServerIds);

        DungeonExplorerAutoGroupFlag flag = queryAutoGroupStatus();
        LoggerService.debug("Run Auto group server - flag:{}", flag);
        if (flag == null) {
            flag = new DungeonExplorerAutoGroupFlag(1, 0, Time.nowInt());
            DungeonExplorerService.instance.getStorageManager().getWriteCrossMineDbTool().save(flag);
        }

        LoggerService.debug("Run Auto group server - Begin run ai group:{}", LocalDateTime.now());
        if (currentActivity != null) {
            //如果测试类的话无须产生最大期数数据
            testDeleteServerGroup();
            runAiGroup(realNeedGroupServerIds);
            currentActivity.updateGroup();
        }
    }

    private int testGetMaxServerGroupPeriod() {
        String sql = "select max(period)  num from " + DungeonExplorerActivityServerGroup.EntryTableName + " where act_id = ? group by act_id";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        int num = (Integer) dbTool.getJdbcTemplate().query(sql, new Object[]{currentActivity.getId()}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getInt("num");
                }
                return Integer.valueOf(0);
            }
        });
        return num;
    }

    public void testClearServerGroup(int period) {
        String sql = "delete from " + DungeonExplorerActivityServerGroup.EntryTableName + " where period = ?";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
        dbTool.getJdbcTemplate().update(sql, new Object[]{period});
    }

    public void testClearGlobalScore(int groupId) {
        String sql = "delete from " + DungeonExplorerGlobalScore.EntryTableName + " where group_id = ?";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
        dbTool.getJdbcTemplate().update(sql, new Object[]{groupId});
    }

    public void testClearLocalDungeonDatas() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        String sql = "delete from " + UserDungeonExplorerActivity.EntryTableName;
        dbTool.executeUpdate(sql, new Object[]{});

        sql = "delete from user_dungeon_explorer_army";
        dbTool.executeUpdate(sql, new Object[]{});

        sql = "delete from user_dungeon_explorer_layer";
        dbTool.executeUpdate(sql, new Object[]{});
    }

    public int testClearServerGroupBuPeriod(int period) {
        String sql = "delete from " + DungeonExplorerActivityServerGroup.EntryTableName + "  where period = ?";
        int dealNum = DungeonExplorerService.instance.getStorageManager().getWriteCrossMineDbTool().executeUpdate(sql, new Object[]{period});
        return dealNum;
    }

}
