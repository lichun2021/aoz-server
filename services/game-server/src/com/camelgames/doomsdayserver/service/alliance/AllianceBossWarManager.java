package com.camelgames.doomsdayserver.service.alliance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBossGlobalState;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.configs.AllianceBossConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OpeningSettlementLedger;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.storage.EntryStatus;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class AllianceBossWarManager {
    public static AllianceBossWarManager instance = new AllianceBossWarManager();
    private ViewAllianceBossGlobalState viewGlobalState;
    private boolean refresh = false;

    // 联盟boss活动事件处理,30s检查一次
    // 1.发奖以及活动结束
    // 2.联盟当前的boss战已经过期
    // 约束:截至到发奖时间 : 不会再出怪,不能对联盟旗帜做任何操作,再下一个30秒,保证全部战斗结束
    //
    public synchronized void check() {
        if (refresh) {
            refreshViewState();
        }
        long now = Time.nowLong();
        List<Long> pendingIds = getPendingRewardStateIds(now);
        for (Long pendingId : pendingIds) {
            AllianceBossGlobalState lockedState = lockGlobalStateForUpdate(pendingId);
            if (lockedState == null || lockedState.hasGotRewards() || now < lockedState.getRewardTime()) {
                continue;
            }
            if (lockedState.getIncreaseRate() < 0) {
                AllianceBossService.instance.initFinalWaveWeekCount(lockedState);
            }
            if (settleGlobalState(lockedState)) {
                RequestContext.onAfterCommit(new Runnable() {
                    @Override
                    public void run() {
                        refresh = true;
                    }
                });
            }
        }

        AllianceBossGlobalState globalState = getNewestAllianceBossState();
        if (globalState == null || globalState.hasGotRewards()) {
            if (canCeate(now)) {
                createNewBossState();
            }
        } else {
            if (globalState.getIncreaseRate() < 0) {
                AllianceBossService.instance.initFinalWaveWeekCount(globalState);
            }
            if (now < globalState.getRewardTime()) {
                // 如果还有1天boss战结束
                if (globalState.isFigthTime()) {
                    if ((now + 86400 * 1000L) >= globalState.getEndTime() && !globalState.isHasSendUnOpenMail()) {
                        AllianceBossGlobalState modGlobalState = lockGlobalStateForUpdate(globalState.getId());
                        if (modGlobalState == null || modGlobalState.hasGotRewards() || modGlobalState.isHasSendUnOpenMail()) {
                            return;
                        }
                        List<Long> allAllianceIdList = new ArrayList<Long>(WorldAllianceManager.getInstance().getAllAllianceIds());
                        List<AllianceBossState> list = queryAllAllianceBossState(modGlobalState);
                        Set<Long> allianceSet = new HashSet<Long>();
                        for (AllianceBossState st : list) {
                            allianceSet.add(st.getAllianceId());
                        }

                        for (Long allianceId : allAllianceIdList) {
                            if (!allianceSet.contains(allianceId)) {
                                long[] allterrs = TerritoryManager.instance.getAllianceTerritories(allianceId, true);
                                if (allterrs.length >= GlobalConf.instance.getAllianceBossTerritoryLimit()) {
                                    Mails.sendAllianceBossUnOpen(allianceId);
                                }
                            }
                        }

                        modGlobalState.setHasSendUnOpenMail(true);
                        AllianceBossService.instance.updateGlobalState(modGlobalState);
                        RequestContext.onAfterCommit(new Runnable() {
                            @Override
                            public void run() {
                                refresh = true;
                            }
                        });
                    }
                }
            }
        }
    }

    private void refreshViewState() {
        AllianceBossGlobalState globalState = getNewestAllianceBossState();
        if (globalState != null) {
            ViewAllianceBossGlobalState preViewState = viewGlobalState;
            viewGlobalState = globalState.toView();
            AllianceBossService.instance.syncUpdateOrCreateActivityExhibitions(preViewState == null);
        } else {
            AllianceBossService.instance.syncUpdateOrCreateActivityExhibitions(true);
        }

    }

    public void testDisableViewState() {
        viewGlobalState = null;
    }

    // 要和boss战每周开始时间的星期几一样,例如boss战每周1,那么now必须是周一
    private boolean canCeate(long now) {
        if (!SystemConfigService.instance.isAllianceBossOpen()) {
            LoggerService.trace("alliance boss war canCreate check! systemConf not open!");
            return false;
        }

        //        if (CycleGroupRankActManager.instance.hasValidCycleActivity()) {
        //            LoggerService.trace("alliance boss war canCreate check! no valid cycle!");
        //            return false;
        //        }
        //没有配置大循环活动返回
        CycleGroupRankActivityConf currentActivity = CycleGroupRankActManager.instance.getCurrentActivity();
        if(currentActivity == null){
            LoggerService.trace("alliance boss war canCreate check! no valid cycle conf!");
            return false;
        }
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        if (state == null) {
            LoggerService.trace("alliance boss war canCreate check! no valid cycle state!");
            return false;
        }

        /*
        if (Time.isSameDay(now, state.getStartTime() * Time.Second)) {
            LoggerService.debug("AllianceBossStateEvent state is same day ret");
            return false;
        }
        */

        if (GlobalConf.instance.getAllianceBossStartTime() > state.getValue1()) {
            LoggerService.trace("alliance boss war canCreate check! globalConf startTiem {}, state value1 {}", GlobalConf.instance.getAllianceBossStartTime(),
                    state.getValue1());
            return false;
        }

        AllianceBossGlobalState globalState = getNewestAllianceBossState();
        long[] timespan = AllianceBossConfManager.instance.getTimeSpan(now);
        long lastStartTime = globalState == null ? 0 : globalState.getStartTime();
        if (GameUtility.isSameDate(timespan[0], now) && now >= (lastStartTime + 1 * 7 * Time.Day)) {
            long startTime = timespan[0];
            return now >= startTime;
        } else {
            LoggerService.trace("alliance boss war canCreate check! t1 {}, now {}, lastStartTime {}", timespan[0], now, lastStartTime);
            return false;
        }
    }

    // 如果已经发生过boss活动,直接显示
    // 否则 如果当前大循环后就可以开启boss战,则显示
    public ViewAllianceBossGlobalState getDisplayGlobalState() {
        ViewAllianceBossGlobalState retState = null;
        if (viewGlobalState != null) {
            retState = viewGlobalState;
        } else if (SystemConfigService.instance.isAllianceBossOpen()) {
            long[] timeSpan = CycleGroupRankActManager.instance.getRecentlyValidCycleAct();
            long actId = timeSpan[0];
            if (actId > 0) {
                ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(actId);
                if (cycleActivityData != null) {
                    // boss开启的前一次大循环,就可以展示了
                    long now = Time.nowLong();
                    long cycleStartTime = timeSpan[1];
                    long cycleEndTime = timeSpan[2];
                    if (GlobalConf.instance.getAllianceBossStartTime() <= cycleActivityData.getValue1()) {
                        long[] firstBossTimeSpan = null;
                        long cycleEndBeforeBoss = cycleEndTime;
                        if (now >= cycleStartTime && now < cycleEndTime) {
                            cycleEndBeforeBoss = cycleEndTime;
                        } else if (now >= cycleEndTime) {
                            long nextCycleStart = cycleStartTime + Time.Week * 2;
                            long nextMonday = Time.nextMondayRecently(now);
                            if (nextMonday >= nextCycleStart && nextMonday < nextCycleStart + Time.Week) {
                                cycleEndBeforeBoss = nextCycleStart + Time.Week;
                            }else {
                                cycleEndBeforeBoss = nextMonday;
                            }
                        } else {
                            long nextMonday = Time.nextMondayRecently(now);
                            if (nextMonday >= cycleStartTime && nextMonday < cycleEndTime) {
                                cycleEndBeforeBoss = cycleEndTime;
                            }else {
                                cycleEndBeforeBoss = nextMonday;
                            }
                        }

                        firstBossTimeSpan = AllianceBossConfManager.instance.getTimeSpan(Time.nextMondayRecently(cycleEndBeforeBoss));
                        if (firstBossTimeSpan != null) {
                            retState = new ViewAllianceBossGlobalState();
                            retState.setStartTime(firstBossTimeSpan[0]);
                            retState.setEndTime(firstBossTimeSpan[1]);
                            retState.setHasSendReward(false);
                        }
                    }

                }
            }
        }
        return retState;
    }

   

    public ViewAllianceBossGlobalState getViewGlobalState() {
        return viewGlobalState;
    }

    protected void tryToSendReward(AllianceBossGlobalState globalState) {
        settleGlobalState(globalState);
    }

    private boolean settleGlobalState(AllianceBossGlobalState globalState) {
        OpeningSettlementLedger.activeGameJdbc();
        if (!globalState.hasGotRewards()) {
            // 首先检查所有的联盟boss活动是否结束,如果没有结束,等下一个30秒结束
            List<AllianceBossState> list = queryAllAllianceBossState(globalState);
            List<Long> failedAlliance = new ArrayList<Long>();
            List<Long> optAlliance = new ArrayList<Long>();
            boolean allClose = true;
            Map<Long, AllianceBossState> bossStateMap = new HashMap<Long, AllianceBossState>();
            for (AllianceBossState st : list) {
                bossStateMap.put(st.getAllianceId(), st);
                if (!st.isClosed()) {
                    optAlliance.add(st.getAllianceId());
                    allClose = false;
                    LoggerService.debug("AllianceBossWarManager-close allianceState allianceId:" + st.getAllianceId());
                    // 不能在context修改 当前循环的AllianceBossState,这个对象使用dbtool获取的!!
                    AllianceBossService.instance.closeAllianceBossByAllianceId(st.getAllianceId(), globalState.getId());
                    if (st != null && !st.isClosed()) {
                        failedAlliance.add(st.getAllianceId());
                    }
                }
            }

            if (!allClose) {
                LoggerService.error("globalStateId:{} has uncomplete alliance:{},finishAlliance:{}", globalState.getId(), JsonUtils.toString(failedAlliance), JsonUtils.toString(optAlliance));
                return false;
            }

            LoggerService.debug("AllianceBossWarManager sendAllianceBossRank-reward globalStateId:{}", globalState.getId());
            // 联盟奖励
            List<RankUnit> rankList = RankingManager.instance.getAllianceBossTop10(RankInfoType.AllianceBossRank, globalState.getId());
            for (RankUnit unit : rankList) {
                List<Integer> rewards = AllianceBossConfManager.getInstance().getRewardByAllianceRank(unit.getIndex());
                if (rewards == null) {
                    LoggerService.error("AllianceBossWarManager no allianceBossRewarConf rank:" + unit.getIndex());
                    break;
                }
                LoggerService.debug("AllianceBossWarManager sendAllianceBossRank-reward allianceId:{},globalStateId:{},rank:{}", unit.getId(), globalState.getId(), unit.getIndex());
                // 发送奖励邮件
                AllianceBossState allianceState = bossStateMap.get(unit.getId());
                List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(unit.getId());
                int rankTier = unit.getIndex() + 1;
                for (AllianceMember member : memberList) {
                    if (OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_ALLIANCE_BOSS, globalState.getId(), member.getUserId(), "boss_alli_rank", rankTier)) {
                        Mails.sendAllianceBossMail(member.getUserId(), member.getAllianceId(), unit.getIndex(), rewards, allianceState.getCurrentWave(), allianceState.getScore());
                    }
                }
            }

            // 个人奖励
            rankList = RankingManager.instance.getAllianceBossTopByCount(RankInfoType.AllianceBossUserRank, globalState.getId(), 50);
            for (RankUnit unit : rankList) {
                List<Integer> rewards = AllianceBossConfManager.getInstance().getRewardByUserRank(unit.getIndex());
                if (rewards == null) {
                    LoggerService.error("AllianceBossWarManager no allianceUserRankConf rank:" + unit.getIndex());
                    break;
                }
                // 发送奖励邮件
                LoggerService.debug("AllianceBossWarManager sendAllianceBossRank-reward userId:{},globalStateId:{},rank:{}", unit.getId(), globalState.getId(), unit.getIndex());
                int rankTier = unit.getIndex() + 1;
                if (OpeningSettlementLedger.claimDelivery(OpeningSettlementLedger.ACT_ALLIANCE_BOSS, globalState.getId(), unit.getId(), "boss_user_rank", rankTier)) {
                    Mails.sendAllianceBossUserRankMail(unit.getId(), unit.getIndex(), rewards);
                }
            }
            globalState.markGotReward();
            GameStorageManager.getInstance().getDbTool().executeUpdate(
                    "UPDATE " + AllianceBossGlobalState.EntryTableName + " SET send_reward = 1 WHERE id = ?",
                    new Object[] { globalState.getId() });
            AllianceBossService.instance.updateGlobalState(globalState);
            int increaseRate = AllianceBossService.instance.computeIncreaseRate(globalState);
            if (increaseRate > 0 && increaseRate != globalState.getIncreaseRate()) {
                LoggerService.debug("Alliance boss increaseRate is %d", increaseRate);
            }
            return true;
        } else {
            LoggerService.error("globalStateId:" + globalState.getId() + " has already got reward!");
            return false;
        }
    }

    private List<Long> getPendingRewardStateIds(long now) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        String sql = "select id from " + AllianceBossGlobalState.EntryTableName
                + " where coalesce(send_reward, 0) = 0 and reward_time is not null and reward_time <= ? order by id asc";
        return dbTool.getJdbcTemplate().queryForList(sql, new Object[] { now }, Long.class);
    }

    private AllianceBossGlobalState lockGlobalStateForUpdate(long id) {
        OpeningSettlementLedger.activeGameJdbc();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        String sql = "select * from " + AllianceBossGlobalState.EntryTableName + " where id = ? for update";
        List<AllianceBossGlobalState> list = dbTool.queryList(sql, AllianceBossGlobalState.class, new Object[] { id });
        if (list.isEmpty()) {
            return null;
        }
        AllianceBossGlobalState state = list.get(0);
        state.setPersistentStatus(EntryStatus.db);
        state.setOldColumnValue(state.getEntryColunmValues());
        return state;
    }

    // 尝试关闭一个联盟的boss战,因为发奖时间到了
    public List<AllianceBossState> queryAllAllianceBossState(AllianceBossGlobalState globalState) {
        String sql = "select * from " + AllianceBossState.EntryTableName + " where global_state_id = ?";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<AllianceBossState> list = dbTool.queryList(sql, AllianceBossState.class, new Object[] { globalState.getId() });
        return list;
    }

    public synchronized void createNewBossState() {
        ScheduleEvent newEvent = new ScheduleEvent() {
            @Override
            public void exec() {
                long now = System.currentTimeMillis();
                AllianceBossGlobalState globalState = new AllianceBossGlobalState();
                long[] timeSpan = AllianceBossConfManager.getInstance().getTimeSpan(now);
                globalState.setStartTime(timeSpan[0]);
                globalState.setEndTime(timeSpan[1]);
                globalState.setRewardTime(timeSpan[2]);
                AllianceBossService.instance.createGlobalState(globalState);

            }
        };

        try {
            Future future = ScheduleEventManager.instance.exeuteEvent(newEvent);
            future.get();
            if (newEvent.isSuccess()) {
                refreshViewState();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private AllianceBossGlobalState getNewestAllianceBossState() {
        long newerId = getNewestStateId();
        if (newerId <= 0) {
            return null;
        } else {
            return AllianceBossService.instance.getAllianceBossGlobalStateById(newerId);
        }
    }

    // 获取最新的联盟boss战状态
    private long getNewestStateId() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        String sql = "select * from " + AllianceBossGlobalState.EntryTableName + " order by id desc limit 1";
        List<AllianceBossGlobalState> list = dbTool.queryList(sql, AllianceBossGlobalState.class, new Object[0]);
        if (list.size() == 0) {
            return -1;
        } else {
            return list.get(0).getId();
        }
    }

    public long getCurrentStateId() {
        if (viewGlobalState != null) {
            return viewGlobalState.getId();
        }
        return -1;
    }

    public void onBootstrap() {
        long newId = getNewestStateId();
        if (newId > 0) {
            AllianceBossGlobalState globalState = AllianceBossService.instance.getAllianceBossGlobalStateById(newId);
            viewGlobalState = globalState.toView();
        }

    }

    public void markRefresh() {
        this.refresh = true;
    }

}
