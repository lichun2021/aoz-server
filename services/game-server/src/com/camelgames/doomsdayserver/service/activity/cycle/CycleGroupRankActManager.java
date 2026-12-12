package com.camelgames.doomsdayserver.service.activity.cycle;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.CycleGroupActivityTaskType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupActKillRecord;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.GroupConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityRuleConf;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.CycleGroupActivityConfMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossUpdateCycleGroupData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossUpdateCycleGroupData.Request;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.KillScoreManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.cycle.rankborad.CycleRankBoardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class CycleGroupRankActManager extends ActivityManager {
    public static CycleGroupRankActManager instance;
    protected CycleGroupRankActivityConf currentActivity = null;
    public static int broadcast_valid_time = 3600 * 24;
    private long superCycleNextCheckTime = Time.nowLong() + 10 * Time.Minute;

    public CycleGroupRankActManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.cycleGroup;
    }

    public void recordCollectResource(UserInfo user, int gid, int num) {
        if (user.isLocalUser()) {
            recordCollectResourceLocal(user, gid, num);
        } else {
            RPCCrossUpdateCycleGroupData.Request request = new RPCCrossUpdateCycleGroupData.Request();
            request.type = CycleGroupActivityTaskType.CollectResource.id();
            request.fromServerId = ConstantConfig.server_id;
            request.userId = user.getId();
            request.toServerId = user.getFromServerId();
            request.int1 = gid;
            request.int2 = num;
            GSService.instance.sendCrossRequest(request);
        }
    }

    private void recordCollectResourceLocal(UserInfo user, int gid, int num) {
        if (!hasValidCycleActivity()) {
            return;
        }
        Map<Integer, Long> map = Maps.newHashMap();
        map.put(gid, new Long(num));
        SubActivityConf subActivity = currentActivity.getCurrentSubActivity(CycleGroupActivityTaskType.CollectResource);
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        if (subActivity != null) {
            CycleRankBoardService.instance.addScore(user.getId(), state.getValue1(), subActivity, map);
            sendCycleGroupActivityData(user, currentActivity, subActivity);
        }

    }

    public void recordAttackKillMonster(UserInfo user, int level) {
        if (user.isLocalUser()) {
            recordAttackKillMonsterLocal(user, level);
        } else {
            RPCCrossUpdateCycleGroupData.Request request = new RPCCrossUpdateCycleGroupData.Request();
            request.type = CycleGroupActivityTaskType.killMonster.id();
            request.fromServerId = ConstantConfig.server_id;
            request.userId = user.getId();
            request.toServerId = user.getFromServerId();
            request.int1 = level;
            GSService.instance.sendCrossRequest(request);
        }
    }

    private void recordAttackKillMonsterLocal(UserInfo user, int level) {
        if (!hasValidCycleActivity()) {
            return;
        }
        Map<Integer, Long> map = Maps.newHashMap();
        map.put(level, 1L);
        SubActivityConf subActivity = currentActivity.getCurrentSubActivity(CycleGroupActivityTaskType.killMonster);
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        if (subActivity != null) {
            CycleRankBoardService.instance.addScore(user.getId(), state.getValue1(), subActivity, map);
            sendCycleGroupActivityData(user, currentActivity, subActivity);
        }
    }

    public void recordPower(UserInfo user, int power) {
        if (user.isLocalUser()) {
            recordPowerLocal(user, power);
        } else {
            RPCCrossUpdateCycleGroupData.Request request = new RPCCrossUpdateCycleGroupData.Request();
            request.type = CycleGroupActivityTaskType.EnhancePower.id();
            request.fromServerId = ConstantConfig.server_id;
            request.userId = user.getId();
            request.toServerId = user.getFromServerId();
            request.int1 = power;
            GSService.instance.sendCrossRequest(request);
        }
    }

    private void recordPowerLocal(UserInfo user, int power) {
        if (!hasValidCycleActivity()) {
            return;
        }
        Map<Integer, Long> map = Maps.newHashMap();
        map.put(1, new Long(power));

        SubActivityConf subActivity = currentActivity.getCurrentSubActivity(CycleGroupActivityTaskType.EnhancePower);
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        if (subActivity != null) {
            CycleRankBoardService.instance.addScore(user.getId(), state.getValue1(), subActivity, map);
            sendCycleGroupActivityData(user, currentActivity, subActivity);
        }
    }

    public void recordKillSolider(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Set<Long> attackers, Set<Long> defenders, float globalKillRate, boolean isUserRateLimit, Map<Long, Map<Integer, Double>> specialDamageMap) {
        try {
            Map<Integer, Integer> allDeathSoldiers = new HashMap<Integer, Integer>();
            float rate = KillScoreManager.calcKillSoliderRate(user.getId(), killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders,
                    globalKillRate, allDeathSoldiers, isUserRateLimit);
            recordKillSolider(user, allDeathSoldiers, specialDamageMap.getOrDefault(user.getId(), new HashMap<>()), rate);
        } catch (Exception e) {
            LoggerService.error("CycleGroupRankActManager.recordKillSolider error.", e);
        }
    }

    public void recordKillSolider(UserInfo user, Map<Integer, Integer> allDeathSoldiers, Map<Integer, Double> specialDamage, float rate) {
        if (user.isLocalUser()) {
            recordKillSoliderLocal(user, allDeathSoldiers, specialDamage, rate);
        } else {
            RPCCrossUpdateCycleGroupData.Request request = new RPCCrossUpdateCycleGroupData.Request();
            request.type = CycleGroupActivityTaskType.KillSolider.id();
            request.fromServerId = ConstantConfig.server_id;
            request.userId = user.getId();
            request.toServerId = user.getFromServerId();
            request.list1 = GameUtility.convertMapToIntList(allDeathSoldiers);
            request.list2 = GameUtility.convertMapToStringList(specialDamage);
            request.float1 = rate;
            GSService.instance.sendCrossRequest(request);
        }
    }

    private void recordKillSoliderLocal(UserInfo user, Map<Integer, Integer> allDeathSoldiers, Map<Integer, Double> specialDamage, float rate) {
        if (!hasValidCycleActivity()) {
            return;
        }
        SubActivityConf subActivity = currentActivity.getCurrentSubActivity(CycleGroupActivityTaskType.KillSolider);
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        if (subActivity != null) {
            Map<Integer, Long> newAllDeathSoldiers = Maps.newHashMap();
            for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
                long newCount = ent.getValue();
                newAllDeathSoldiers.put(ent.getKey(), newCount);
            }
            CycleRankBoardService.instance.addKillSoliderScore(user.getId(), state.getValue1(), subActivity, newAllDeathSoldiers, specialDamage, rate);
            sendCycleGroupActivityData(user, currentActivity, subActivity);
        }
    }

    public void recordProduceSolider(UserInfo user, Map<Integer, Integer> soliders) {
        if (user.isLocalUser()) {
            recordProduceSoliderLocal(user, soliders);
        } else {
            RPCCrossUpdateCycleGroupData.Request request = new RPCCrossUpdateCycleGroupData.Request();
            request.type = CycleGroupActivityTaskType.ProduceSolider.id();
            request.fromServerId = ConstantConfig.server_id;
            request.userId = user.getId();
            request.toServerId = user.getFromServerId();
            request.list1 = GameUtility.convertMapToIntList(soliders);
            GSService.instance.sendCrossRequest(request);
        }
    }

    private void recordProduceSoliderLocal(UserInfo user, Map<Integer, Integer> soliders) {
        if (!hasValidCycleActivity()) {
            return;
        }
        SubActivityConf subActivity = currentActivity.getCurrentSubActivity(CycleGroupActivityTaskType.ProduceSolider);
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());

        if (subActivity != null) {
            Map<Integer, Long> newSoldiers = Maps.newHashMap();
            for (Entry<Integer, Integer> ent : soliders.entrySet()) {
                long newCount = ent.getValue();
                newSoldiers.put(ent.getKey(), newCount);
            }
            CycleRankBoardService.instance.addScore(user.getId(), state.getValue1(), subActivity, newSoldiers);
            sendCycleGroupActivityData(user, currentActivity, subActivity);
        }
    }

    public void sendCycleGroupActivityData(UserInfo user, CycleGroupRankActivityConf conf, SubActivityConf subActivity) {
        if (!conf.isGroupValid()) {
            return;
        }
        try {
            // 自活动奖励
            ActivityState state = ActivityService.instance.getActivityStatus(conf.getId());
            RankUnit rankUnit = CycleRankBoardService.instance.findById(state.getValue1(), subActivity.getTargetType(), user.getId());

            SubActivityRuleConf ruleConf = subActivity.getRule(CityService.instance.getCityLevel(user.getId()));
            SubActivityRewardConf[] srewards = ruleConf.getRewards();
            for (int i = 0; i < srewards.length; i++) {
                if (rankUnit.getScore() >= srewards[i].getTarget()) {
                    if (CycleRankBoardService.instance.updateReward(user.getId(), state.getValue1(), subActivity, i)) {
                        Mails.sendFinishStageGoalMail(user, conf, subActivity, srewards[i], (int) rankUnit.getScore());
                    }
                }
            }

        } catch (Exception e) {
            LoggerService.error("sendCycleGroupActivity reward mail error user=" + user.getId(), e);
        }
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        CycleGroupRankActivityConf groupConfig = new CycleGroupRankActivityConf();
        groupConfig.setBase(newConf);
        groupConfig.init();
        if (groupConfig.getBase().isValid()) {
            currentActivity = groupConfig;
        }
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (currentActivity != null && currentActivity.getId() == activityConfId) {
            sendCycleGroupActRemove(activityConfId);
            currentActivity = null;
        }

        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        CycleGroupRankActivityConf groupConfig = new CycleGroupRankActivityConf();
        groupConfig.setBase(newConf);
        groupConfig.init();
        if (groupConfig.getBase().isValid()) {
            currentActivity = groupConfig;
        }
        return true;
    }


    @Override
    public void checkStatus() {
        if (currentActivity != null) {
            checkCycleActivity(currentActivity);
        }

    }

    public CycleGroupRankActivityConf getCurrentActivity() {
        return currentActivity;
    }

    /**
     * 
     * @param lastCycleStartTime:
     *            服务器上一个生效大循环的结束时间
     * @param time:
     *            预测下一次大循环的时刻
     * @return
     */
    public int getNormalizeNextTime(int lastCycleStartTime, int time) {
        int nextTime = this.getNextMonday(time);
        int result = nextTime;
        int openTime = ActivityConfManager.instance.getServerLoopOpenTime();
        int lastCycleFinishTime = lastCycleStartTime + CycleGroupRankActivityConf.getWeekTime();
        if (openTime > 0 && lastCycleFinishTime * Time.Second - openTime * Time.Second >= 120 * Time.Day) {
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(2020, Calendar.DECEMBER, 14); //和aoz正式服1服对齐
            int weekCount = (int) Math.round((nextTime * Time.Second - c.getTimeInMillis()) * 1.0d / Time.Week);
            if (weekCount % 2 == 1) {
                result += (int) (Time.Week / Time.Second);
            }
        }
        return result;
    }

    private void checkCycleActivity(CycleGroupRankActivityConf groupConfig) {
        LoggerService.debug("CycleGroupRankActManager.checkCycleActivity start.");
        ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(groupConfig.getId());
        if (!groupConfig.getBase().isValid() || !groupConfig.getBase().isEnable()) {
            return;
        }
        // 大循环时间处理
        if (cycleActivityData == null) {
            int time = ActivityConfManager.instance.getServerLoopOpenTime();
            if (time > 0 && Time.nowInt() > time + groupConfig.getProtectTime()) {
                cycleActivityData = new ActivityState();
                cycleActivityData.setActivityId(groupConfig.getId());
                cycleActivityData.setStartTime(getNextMonday(Time.nowInt()));
                cycleActivityData.setValue2(0);
                int currentNum = CycleRankBoardService.instance.getHistoryMaxCycleGroupRankAckNum();
                cycleActivityData.setValue1(currentNum + 1);
                // 初始化任务
                groupConfig.setActivityState(cycleActivityData);
                ActivityService.instance.create(cycleActivityData);
                LoggerService.debug("CycleGroupRankActManager.checkCycleActivity create new ActivityState.");
            }
        }
        if (cycleActivityData != null) {
            groupConfig.setActivityState(cycleActivityData);
            int oldCycleNumber = cycleActivityData.getValue1();
            int currentNum = CycleRankBoardService.instance.getHistoryMaxCycleGroupRankAckNum();
            boolean checkSuperCycle = false;
            while (Time.nowInt() > cycleActivityData.getStartTime() + CycleGroupRankActivityConf.getNexrPreViewTimes()) {
                int nextTime = getNextMonday(Time.nowInt());
                int newNextTime = getNormalizeNextTime(cycleActivityData.getStartTime(), Time.nowInt());
                boolean adjust = nextTime == newNextTime; //表示是否因为统一大循环时间做了调整处理
                nextTime = newNextTime;
                checkSuperCycle = true;
                if (SuperCycleService.instance.giveUpOldCycleGroupAct(nextTime * Time.Second)) {
                    break;
                }
                LoggerService.debug("CycleGroupRankActManager.checkCycleActivity init ActivityState. startTime={} newtime={} num={} adjust={}",
                        cycleActivityData.getStartTime(), nextTime, Math.max(currentNum, cycleActivityData.getValue1()) + 1, adjust);
                cycleActivityData.setStartTime(nextTime);
                cycleActivityData.setValue1(Math.max(currentNum, cycleActivityData.getValue1()) + 1);
                cycleActivityData.setValue2(0);
                // 初始化任务
                groupConfig.setActivityState(cycleActivityData);
                cycleActivityData.clearCycleGroupTaskIds();
                ActivityService.instance.update(cycleActivityData);
            }

            if (!checkSuperCycle && Time.nowInt() > cycleActivityData.getStartTime() + 7 * 24 * 3600 + 2 * 3600) {//本周有正常大循环的不做处理
                long nowLong = Time.nowLong();
                if (nowLong > this.superCycleNextCheckTime) {
                    int nextTime = getNextMonday(Time.nowInt());
                    int newNextTime = getNormalizeNextTime(cycleActivityData.getStartTime(), Time.nowInt());
                    nextTime = newNextTime;
                    SuperCycleService.instance.giveUpOldCycleGroupAct(nextTime * Time.Second);
                    this.superCycleNextCheckTime = nowLong + 30 * Time.Minute;
                }
            }

            if (cycleActivityData.getValue1() != oldCycleNumber) {
                CycleRankBoardService.instance.removeLogger(oldCycleNumber);
            }
            if (groupConfig.isOpend()) {
                if (cycleActivityData.getCycleGroupTaskIds() == null || cycleActivityData.getCycleGroupTaskIds().size() == 0) {
                    GroupConf group = groupConfig.getCurrentGroup();
                    List<Integer> list = group.getRandomTask();
                    group.setRunTasks(group.getTaskOrders(list));
                    groupConfig.setActivityState(cycleActivityData);
                    cycleActivityData.setCycleGroupTaskIds(list);
                    ActivityService.instance.update(cycleActivityData);
                    LoggerService.debug("CycleGroupRankActManager.checkCycleActivity init task={}. ", JsonUtils.toString(list));

                } else {
                    GroupConf group = groupConfig.getCurrentGroup();
                    group.setRunTasks(group.getTaskOrders(cycleActivityData.getCycleGroupTaskIds()));
                }

                if (groupConfig.isGroupValid()) {
                    SubActivityConf subActConf = groupConfig.getSubActivityByCurrentTime();
                    SubActivityConf currentSubActConf = groupConfig.getCurrentSubActivity();

                    if (subActConf == null) {
                        LoggerService.error("check status cycle group activity,valid time  not exist sub activity.");
                    } else if (currentSubActConf == null) {
                        // 开始第一个小活动
                        LoggerService.debug("CycleGroupRankActManager.checkCycleActivity start first task={}. ", subActConf.getId());
                        cycleActivityData.setValue2(subActConf.getId());
                        sendCycleGroupActivity(groupConfig);
                        AllianceBossService.instance.syncDeleteActivityExhibitions();
                        ActivityService.instance.update(cycleActivityData);
                    } else if (subActConf.getId() != currentSubActConf.getId()) {
                        cycleActivityData.setValue2(subActConf.getId());
                        sendCycleGroupActivity(groupConfig);
                        finishedCycleGroupSubAct(groupConfig, currentSubActConf);
                        broadcastTaskMail(groupConfig, currentSubActConf, subActConf);
                        ActivityService.instance.update(cycleActivityData);
                        LoggerService.debug("CycleGroupRankActManager.checkCycleActivity change task={} to task={}. ", currentSubActConf.getId(), subActConf.getId());
                    }
                } else {
                    SubActivityConf subActConf = groupConfig.getSubActivityByCurrentTime();
                    SubActivityConf currentSubActConf = groupConfig.getSubActivity(cycleActivityData.getValue2());
                    // 小循环任务结束
                    if (currentSubActConf != null && subActConf == null) {
                        LoggerService.debug("CycleGroupRankActManager.checkCycleActivity finished group. ");
                        finishedCycleGroupSubAct(groupConfig, currentSubActConf);
                        sendCycleGroupActRemove(groupConfig.getId());
                        cycleActivityData.setValue2(0);
                        ActivityService.instance.update(cycleActivityData);
                        broadcastTaskMail(groupConfig, currentSubActConf, null);
                        broadcastGroupMail(groupConfig);
                        // 临时屏蔽大循环活动发奖
                        finishedCycleGroupAct(groupConfig);

                        // 尝试开启boss战倒计时
                        AllianceBossWarManager.instance.markRefresh();

                    }
                }
            }
            //ScheduleEventManager.instance.submit(new UpdateSpaceServerCycleGroupEvent(cycleActivityData.getStartTime()));
        }
    }

    public int getNextMonday(int time) {
        Calendar ca = java.util.GregorianCalendar.getInstance();
        long longtime = time;
        ca.setTimeInMillis(longtime * Time.Second);
        if (ca.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
            ca.add(Calendar.DATE, -1);
        }
        ca.add(Calendar.DATE, +7);
        ca.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        return (int) (ca.getTimeInMillis() / 1000) / (24 * 3600) * (24 * 3600);
    }

    public boolean hasValidCycleActivity() {
        if (currentActivity != null && currentActivity.isGroupValid()) {
            return true;
        }
        return false;
    }

    public List<CycleGroupActivityConfMessage> getValidActivitys(UserInfo user) {
        List<CycleGroupActivityConfMessage> list = new ArrayList<CycleGroupActivityConfMessage>();
        try {
            if (hasValidCycleActivity() && currentActivity.getBase().isVisible()) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
                if (wu == null) {
                    return list;
                }
                CycleGroupActivityConfMessage message = currentActivity.toMessage(wu);
                if (message != null) {
                    list.add(message);
                } else {
                    LoggerService.error("get cycle group activity cof message is null,id=" + currentActivity.getId() + " name=" + currentActivity.getBase().getName());
                }
            }
        } catch (Exception e) {
            LoggerService.error("get cycle group activity cof message error,id=" + currentActivity.getId() + " name=" + currentActivity.getBase().getName(), e);
        }

        return list;
    }

    private void sendCycleGroupActivity(CycleGroupRankActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            LoggerService.debug("update cycle activity user:" + wu.getId());
            CommonResponse.addUpdateView(userId, activity.toMessage(wu));
        }
    }

    public void finishedCycleGroupSubAct(CycleGroupRankActivityConf conf, SubActivityConf subActivity) {
        int rankEnd = 100;
        LoggerService.debug("FinishCycleGroupActivityEvent id:" + conf.getId());
        ActivityState state = ActivityService.instance.getActivityStatus(conf.getId());
        // 大循环循环次数
        List<RankUnit> ranks = CycleRankBoardService.instance.topN(state.getValue1(), subActivity.getTargetType(), rankEnd);
        for (RankUnit rankUnit : ranks) {
            UserInfo user = AccountService.instance.getUserInfo(rankUnit.getId());
            if (user == null) {
                LoggerService.error(String.format("user %d is invalid ", rankUnit.getId()));
                continue;
            }

            if (CycleRankBoardService.instance.updateRankReward(user.getId(), state.getValue1(), subActivity.getId())) {
                // 发送活动结束奖励邮件
                Mails.sendFinishCycleGroupActRankMail(user, conf, subActivity, rankUnit, Time.nowInt());
                LoggerService.debug("FinishCycleGroupActivityEvent send sub act rank success,user={} subact={} rank={}.", user.getId(), subActivity.getTargetType().id(), rankUnit.getIndex());
            } else {
                LoggerService.debug("FinishCycleGroupActivityEvent send sub act rank,is already send,user={} subact={} rank={}.", user.getId(), subActivity.getTargetType().id(), rankUnit.getIndex());
            }
        }

    }

    public void finishedCycleGroupAct(CycleGroupRankActivityConf conf) {
        int rankEnd = 100;
        LoggerService.debug("finishedCycleGroupAct id:" + conf.getId());
        ActivityState state = ActivityService.instance.getActivityStatus(conf.getId());
        // 大循环循环次数
        List<RankUnit> ranks = CycleRankBoardService.instance.totalTopN(state.getValue1(), rankEnd);
        for (RankUnit rankUnit : ranks) {
            final UserInfo user = AccountService.instance.getUserInfo(rankUnit.getId());
            if (user == null) {
                LoggerService.error(String.format("user %d is invalid ", rankUnit.getId()));
                continue;
            }
            if (CycleRankBoardService.instance.updateRankReward(user.getId(), state.getValue1(), 0)) {
                LoggerService.debug("finishedCycleGroupAct send rank success,user={} rank={}.", user.getId(), rankUnit.getIndex());
                // 发送活动结束奖励邮件
                Mails.sendFinishCycleGroupActGroupRankMail(user, conf, rankUnit, Time.nowInt());
            } else {
                LoggerService.debug("finishedCycleGroupAct send rank,is already send,user={} rank={}.", user.getId(), rankUnit.getIndex());
            }
        }
    }

    public void sendCycleGroupActRemove(long activityId) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityState activityState = ActivityService.instance.getActivityStatus(activityId);
            if (activityState == null) {
                continue;
            }
            CommonResponse.addDeleteView(userId, CycleGroupActivityConfMessage.class, activityId);
        }
        AllianceBossService.instance.syncUpdateOrCreateActivityExhibitions(true);
    }

    public boolean isCycleGroupOpenFirstDay(UserInfo user) {
        if (currentActivity == null) {
            return false;
        }
        ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(currentActivity.getId());
        if (cycleActivityData != null && GameUtility.isIntTimeSameDate(cycleActivityData.getStartTime(), Time.nowInt())) {
            return true;
        }

        return false;
    }

    public boolean getCycleActivityFlag(UserInfo user) {
        return isCycleGroupOpenFirstDay(user);
    }

    public void broadcastTaskMail(CycleGroupRankActivityConf conf, SubActivityConf subActivity, SubActivityConf nextSubActivity) {
        int rankEnd = 10;
        LoggerService.debug("broadcast GroupActivity task finished id:" + subActivity.getId());
        ActivityState state = ActivityService.instance.getActivityStatus(conf.getId());
        // 大循环循环次数
        List<RankUnit> ranks = CycleRankBoardService.instance.topN(state.getValue1(), subActivity.getTargetType(), rankEnd);
        String[] rankNames = new String[rankEnd];
        for (int i = 0; i < ranks.size(); i++) {
            RankUnit rankUnit = ranks.get(i);
            UserInfo user = AccountService.instance.getUserInfo(rankUnit.getId());
            if (user == null) {
                LoggerService.error(String.format("broadcast GroupActivity task user %d is invalid ", rankUnit.getId()));
                rankNames[i] = "";
            } else {
                rankNames[i] = user.getName();
                if (user.getAllianceId() > 0) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
                    if (alliance != null) {
                        rankNames[i] = "(" + alliance.getShortName() + ")" + user.getName();
                    }
                }
            }

        }
        if (conf.getBase().getl10nText(CycleGroupRankActivityConf.broadcast_task1, GameLanguage.en_US) == null
                || conf.getBase().getl10nText(CycleGroupRankActivityConf.broadcast_next_task, GameLanguage.en_US) == null) {
            LoggerService.error("broadcast GroupActivity task error,  content is null ");
            return;
        }
        MailText titleText = new MailText();
        titleText.setType(MailTextType.Title);
        titleText.setDefaultLan(GameLanguage.en_US);

        MailText contentText = new MailText();
        contentText.setDefaultLan(GameLanguage.en_US);
        contentText.setType(MailTextType.Content);
        TextService.instance.create(titleText);
        TextService.instance.create(contentText);
        for (GameLanguage lan : GameLanguage.values()) {
            int index = state.getCycleGroupTaskIndex(subActivity.getId());
            String title1 = conf.getBase().getl10nTextNull(subActivity.getTitleTextId(), lan);
            String content = null;
            if (nextSubActivity == null) {
                content = conf.getBase().getl10nTextNull(CycleGroupRankActivityConf.broadcast_task1, lan, index, title1, rankNames.length > 0 ? rankNames[0] : "",
                        rankNames.length > 1 ? rankNames[1] : "", rankNames.length > 2 ? rankNames[2] : "", rankNames.length > 3 ? rankNames[3] : "", rankNames.length > 4 ? rankNames[4] : "",
                        rankNames.length > 5 ? rankNames[5] : "", rankNames.length > 6 ? rankNames[6] : "", rankNames.length > 7 ? rankNames[7] : "", rankNames.length > 8 ? rankNames[8] : "",
                        rankNames.length > 9 ? rankNames[9] : "");

            } else {
                int nextIndex = state.getCycleGroupTaskIndex(nextSubActivity.getId());
                String nextTitle = conf.getBase().getl10nTextNull(nextSubActivity.getTitleTextId(), lan);
                content = conf.getBase().getl10nTextNull(CycleGroupRankActivityConf.broadcast_next_task, lan, index, title1, nextIndex, nextTitle, index, title1,
                        rankNames.length > 0 ? rankNames[0] : "", rankNames.length > 1 ? rankNames[1] : "", rankNames.length > 2 ? rankNames[2] : "", rankNames.length > 3 ? rankNames[3] : "",
                        rankNames.length > 4 ? rankNames[4] : "", rankNames.length > 5 ? rankNames[5] : "", rankNames.length > 6 ? rankNames[6] : "", rankNames.length > 7 ? rankNames[7] : "",
                        rankNames.length > 8 ? rankNames[8] : "", rankNames.length > 9 ? rankNames[9] : "");
            }
            if (content != null) {
                TextService.instance.addMailLanguageText(contentText, lan, content);
            }
            String title = conf.getBase().getl10nTextNull(subActivity.getTitleTextId(), lan);
            if (title != null) {
                TextService.instance.addMailLanguageText(titleText, lan, title);
            }
        }
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, titleText);
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, contentText);
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setTitleId(titleText.getId());
        broadcast.setContentId(contentText.getId());
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + broadcast_valid_time);
        broadcast.setMailType(MailType.SysAnno);
        MailService.instance.create(broadcast);
    }

    public void broadcastGroupMail(CycleGroupRankActivityConf conf) {
        int rankEnd = 10;
        LoggerService.debug("broadcast GroupActivity group finished .");
        ActivityState state = ActivityService.instance.getActivityStatus(conf.getId());
        // 大循环循环次数
        List<RankUnit> ranks = CycleRankBoardService.instance.totalTopN(state.getValue1(), rankEnd);
        String[] rankNames = new String[rankEnd];
        for (int i = 0; i < ranks.size(); i++) {
            RankUnit rankUnit = ranks.get(i);
            UserInfo user = AccountService.instance.getUserInfo(rankUnit.getId());

            if (user == null) {
                LoggerService.error(String.format("broadcast GroupActivity total rank user %d is invalid ", rankUnit.getId()));
                rankNames[i] = "";
            } else {
                rankNames[i] = user.getName();
                if (user.getAllianceId() > 0) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
                    if (alliance != null) {
                        rankNames[i] = "(" + alliance.getShortName() + ")" + user.getName();
                    }
                }
            }
        }
        if (rankNames.length == 0) {
            LoggerService.error(String.format("broadcast GroupActivity group total rank size is 0 "));
            return;
        }
        if (conf.getBase().getl10nTextNull(CycleGroupRankActivityConf.group_broadcast_title, GameLanguage.en_US) == null
                || conf.getBase().getl10nTextNull(CycleGroupRankActivityConf.broadcast_next_task, GameLanguage.en_US) == null) {
            LoggerService.error("broadcast GroupActivity group error, title or content is null ");
            return;
        }
        MailText titleText = new MailText();
        titleText.setType(MailTextType.Title);
        titleText.setDefaultLan(GameLanguage.en_US);

        MailText contentText = new MailText();
        contentText.setDefaultLan(GameLanguage.en_US);
        contentText.setType(MailTextType.Content);
        TextService.instance.create(titleText);
        TextService.instance.create(contentText);
        for (GameLanguage lan : GameLanguage.values()) {
            String title = conf.getBase().getl10nTextNull(CycleGroupRankActivityConf.group_broadcast_title, lan);
            String content = conf.getBase().getl10nTextNull(CycleGroupRankActivityConf.group_broadcast_content, lan, rankNames.length > 0 ? rankNames[0] : "",
                    rankNames.length > 0 ? rankNames[0] : "", rankNames.length > 1 ? rankNames[1] : "", rankNames.length > 2 ? rankNames[2] : "", rankNames.length > 3 ? rankNames[3] : "",
                    rankNames.length > 4 ? rankNames[4] : "", rankNames.length > 5 ? rankNames[5] : "", rankNames.length > 6 ? rankNames[6] : "", rankNames.length > 7 ? rankNames[7] : "",
                    rankNames.length > 8 ? rankNames[8] : "", rankNames.length > 9 ? rankNames[9] : "");

            if (content != null) {
                TextService.instance.addMailLanguageText(contentText, lan, content);
            }
            if (title != null) {
                TextService.instance.addMailLanguageText(titleText, lan, title);
            }

        }
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, titleText);
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, contentText);
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setTitleId(titleText.getId());
        broadcast.setContentId(contentText.getId());
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + broadcast_valid_time);
        broadcast.setMailType(MailType.SysAnno);
        MailService.instance.create(broadcast);
    }

    // 返回内容需要和CycleGroupRankActManager.instance.getValidActivitys(user); 返回的内容互斥
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        if (SuperCycleService.instance.isCloseOldCycleGroupAct()) {
            return retList;
        }
        if (this.currentActivity != null) {
            if (!hasValidCycleActivity()) {
                ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(currentActivity.getId());
                if (cycleActivityData != null) {
                    ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
                    if (item != null) {
                        GroupConf groupConf = currentActivity.getCurrentGroupConfByState();
                        if (groupConf != null) {
                            long[] timeArr = getCycleActivityStartTime(currentActivity, groupConf, cycleActivityData);
                            if (timeArr[0] > 0) {
                                item.startTime = timeArr[0] / 1000;
                                item.endTime = timeArr[1] / 1000;
                                item.type = ActivityType.cycleGroupView.id();
                                retList.add(item);
                            }
                        }
                    }
                }
            }
        }
        return retList;
    }

    public List<ViewActivityRankRewards> getSubActivityRankRewards() {
        List<ViewActivityRankRewards> retList = new ArrayList<ViewActivityRankRewards>();
        if (this.currentActivity != null) {
            ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(currentActivity.getId());
            if (cycleActivityData != null) {
                retList = currentActivity.getSubActivityRankRewars();
            }
        }
        return retList;
    }

    public List<ViewActivityRankRewards> getTotalActivityRankRewards() {
        List<ViewActivityRankRewards> retList = new ArrayList<ViewActivityRankRewards>();
        if (this.currentActivity != null) {
            ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(currentActivity.getId());
            if (cycleActivityData != null) {
                GroupConf groupConf = currentActivity.getCurrentGroupConfByState();
                retList = currentActivity.getAllTotalRankRewards(groupConf);
            }
        }
        return retList;

    }

    // 最近一次大循环活动时间属性
    // id,startTime,endTime
    public long[] getRecentlyValidCycleAct() {
        CycleGroupRankActivityConf currentActivityConf = getCurrentActivity();
        long[] retVal = new long[] { 0, 0, 0 };
        if (currentActivityConf != null) {
            ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(currentActivityConf.getId());
            if (cycleActivityData != null) {
                GroupConf groupConf = currentActivityConf.getCurrentGroupConfByState();
                if (groupConf != null) {
                    long[] timeArr = getCycleActivityStartTime(currentActivityConf, groupConf, cycleActivityData);
                    retVal[0] = cycleActivityData.getActivityId();
                    retVal[1] = timeArr[0];
                    retVal[2] = timeArr[1];
                }

            }
        }
        return retVal;
    }

    // 0:开始时间,1:结束时间
    // 最近一次有效时间
    private long[] getCycleActivityStartTime(CycleGroupRankActivityConf actConf, GroupConf groupConf, ActivityState cycleActivityData) {
        long[] retVal = new long[] { 0, 0 };
        if (groupConf != null && cycleActivityData != null) {
            int startTime = cycleActivityData.getStartTime();
            int endTime = (startTime + actConf.getGroupAllTaskTime(groupConf));
            int now = Time.nowInt();
            if (endTime > now) {
                retVal[0] = startTime * Time.Second;
                retVal[1] = endTime * Time.Second;
            } else {
                int recentlyNextTime = cycleActivityData.getStartTime() + CycleGroupRankActivityConf.getNexrPreViewTimes();
                if (Time.nowInt() > recentlyNextTime) {
                    int nextStartTime = getNormalizeNextTime(cycleActivityData.getStartTime(), Time.nowInt());
                    retVal[0] = nextStartTime * Time.Second;
                    retVal[1] = (nextStartTime + actConf.getGroupValidTime(groupConf)) * Time.Second;
                } else {
                    int nextStartTime = getNormalizeNextTime(cycleActivityData.getStartTime(), recentlyNextTime);
                    retVal[0] = nextStartTime * Time.Second;
                    retVal[1] = (nextStartTime + actConf.getGroupValidTime(groupConf)) * Time.Second;
                }
            }
        }
        return retVal;
    }

    /**********************************
     * Gmtool 手工奖励发放
     * 
     *******************************/
    public void gmSendFinishedSubActivity(int subActivityType) {
        SubActivityConf subActivity = this.currentActivity.getSubActivityByType(subActivityType);
        finishedCycleGroupSubAct(currentActivity, subActivity);
        // 发送全局邮件
        // GroupConf group = currentActivity.getCurrentGroup();
        // SubActivityOrder order = group.getNextTask(subActivity.getId());
        // SubActivityConf nextSubActivity = null;
        // if (order != null) {
        // nextSubActivity = currentActivity.getSubActivity(order.getId());
        // }
        // broadcastTaskMail(currentActivity, subActivity, nextSubActivity);
    }

    public void gmSendFinishedSubActivity(int subActivityType, long userId, int rank, int score) {
        SubActivityConf subActivity = this.currentActivity.getSubActivityByType(subActivityType);
        if (userId > 0 && rank >= 0) {
            RankUnit rankUnit = new RankUnit();
            rankUnit.setIndex(rank);
            rankUnit.setScore(score);
            rankUnit.setId(userId);
            ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
            if (CycleRankBoardService.instance.updateRankReward(userId, state.getValue1(), subActivity.getId())) {
                // 发送活动结束奖励邮件
                UserInfo user = AccountService.instance.getUserInfo(userId);
                Mails.sendFinishCycleGroupActRankMail(user, currentActivity, subActivity, rankUnit, Time.nowInt());
                LoggerService.debug("FinishCycleGroupActivityEvent send sub act rank success,user={} subact={} rank={}.", userId, subActivity.getTargetType().id(), rankUnit.getIndex());
            } else {
                LoggerService.debug("FinishCycleGroupActivityEvent send sub act rank,is already send,user={} subact={} rank={}.", userId, subActivity.getTargetType().id(), rankUnit.getIndex());
            }
        }
    }

    public void gmSendFinishedctivity() {
        finishedCycleGroupAct(this.currentActivity);
        // 发送全局邮件
        // broadcastGroupMail(currentActivity);
    }

    public void gmSendFinishedctivity(long userId, int rank, int score) {
        if (userId > 0 && rank >= 0) {
            RankUnit rankUnit = new RankUnit();
            rankUnit.setIndex(rank);
            rankUnit.setScore(score);
            rankUnit.setId(userId);
            ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (CycleRankBoardService.instance.updateRankReward(user.getId(), state.getValue1(), 0)) {
                LoggerService.debug("finishedCycleGroupAct send rank success,user={} rank={}.", user.getId(), rankUnit.getIndex());
                // 发送活动结束奖励邮件
                Mails.sendFinishCycleGroupActGroupRankMail(user, currentActivity, rankUnit, Time.nowInt());
            } else {
                LoggerService.debug("finishedCycleGroupAct send rank,is already send,user={} rank={}.", user.getId(), rankUnit.getIndex());
            }

        }
    }

    public void crossUpdateCycleGroupData(Request request) {
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        if (!user.isLocalUser()) {
            LoggerService.error("cross update cycle group data error, user is not local {}", request.toString(), new RuntimeException());
        }
        CycleGroupActivityTaskType type = CycleGroupActivityTaskType.get(request.type);
        switch (type) {
        case KillSolider:
            recordKillSoliderLocal(user, GameUtility.convertIntListToMap(request.list1), GameUtility.convertStringListToMap(request.list2), request.float1);
            break;
        case ProduceSolider:
            recordProduceSoliderLocal(user, GameUtility.convertIntListToMap(request.list1));
            break;
        case CollectResource:
            recordCollectResourceLocal(user, request.int1, request.int2);
            break;
        case EnhancePower:
            recordPowerLocal(user, request.int1);
            break;
        case killMonster:
            recordAttackKillMonsterLocal(user, request.int1);
            break;
        }
    }

    public int getCurrentSubTaskId() {
        if (currentActivity != null) {
            SubActivityConf subactConf = currentActivity.getCurrentSubActivity();
            if (subactConf != null) {
                return subactConf.getId();
            }
        }
        return 0;
    }

    public Map<Long, Float> getKillPointRatio(long userId) {
        Map<Long, Float> map = new HashMap<Long, Float>();
        CycleGroupActKillRecord record = ActivityService.instance.getCycleGroupActKillRecord(userId);
        if (record == null || GlobalConf.instance.getKillPointRatio() == null || GlobalConf.instance.getKillPointRatio().size() == 0) {
            return map;
        }

        for (Entry<Long, Integer> entry : record.getValue().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointRatio().size()) {
                limit = GlobalConf.instance.getKillPointRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointRatio().get(GlobalConf.instance.getKillPointRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    public Map<String, Float> getKillPointIpRatio(long userId) {
        Map<String, Float> map = new HashMap<String, Float>();
        CycleGroupActKillRecord record = ActivityService.instance.getCycleGroupActKillRecord(userId);
        if (record == null || GlobalConf.instance.getKillPointIpRatio() == null || GlobalConf.instance.getKillPointIpRatio().size() == 0) {
            return map;
        }
        for (Entry<String, Integer> entry : record.getIpMap().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointIpRatio().size()) {
                limit = GlobalConf.instance.getKillPointIpRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointIpRatio().get(GlobalConf.instance.getKillPointIpRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    public Map<String, Float> getKillPointDeviceIdRatio(long userId) {
        Map<String, Float> map = new HashMap<String, Float>();
        CycleGroupActKillRecord record = ActivityService.instance.getCycleGroupActKillRecord(userId);
        if (record == null || GlobalConf.instance.getKillPointDeviceIdRatio() == null || GlobalConf.instance.getKillPointDeviceIdRatio().size() == 0) {
            return map;
        }
        for (Entry<String, Integer> entry : record.getDeviceMap().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointDeviceIdRatio().size()) {
                limit = GlobalConf.instance.getKillPointDeviceIdRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointDeviceIdRatio().get(GlobalConf.instance.getKillPointDeviceIdRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    public void setSkillSoldierLimit(Set<Long> attackers, Set<Long> defenders, long mainSefUserId, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        if (!hasValidCycleActivity()) {
            return;
        }
        SubActivityConf currentSubTask = currentActivity.getSubActivityByCurrentTime();
        if (currentSubTask == null || currentSubTask.getTargetType() != CycleGroupActivityTaskType.KillSolider) {
            return;
        }

        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        try {
            for (Long attackerUserId : attackers) {
                if (attackerUserId == UserInfo.NO_USER) {
                    continue;
                }
                UserInfo user = AccountService.instance.getUserInfo(attackerUserId);
                if (!user.isLocalUser()) {
                    continue;
                }
                CycleGroupActKillRecord record = ActivityService.instance.getCycleGroupActKillRecord(attackerUserId);
                if (record == null) {
                    record = new CycleGroupActKillRecord();
                    record.setUserId(attackerUserId);
                    record.setCycleNum(state.getValue1());
                    ActivityService.instance.createCycleGroupActKillRecord(record);
                } else if (record.getCycleNum() != state.getValue1()) {
                    record.setCycleNum(state.getValue1());
                    record.resetValue();

                    ActivityService.instance.updateCycleGroupActKillRecord(record);
                }
                for (Long defanceUserId : defenders) {
                    if (defanceUserId == UserInfo.NO_USER) {
                        continue;
                    }
                    if (defanceUserId == mainSefUserId
                            || getDefenceSolderPopCount(defanceUserId, woundedSoliderMap, deathSoliderMap) >= GlobalConf.instance.getAssistDefenseMinTroops()) {
                        record.addValue(defanceUserId, 1);
                        record.addIp(AccountExtService.instance.getUserIp(defanceUserId));
                        record.addDevice(AccountExtService.instance.getCurrentDeviceId(defanceUserId));
                        ActivityService.instance.updateCycleGroupActKillRecord(record);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("CycleGroupRankActManager.recordKillSolider error.", e);
        }
    }

    public static int getDefenceSolderPopCount(long userId, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        int soldierCount = 0;
        if (woundedSoliderMap.containsKey(userId)) {
            soldierCount += WarriorConfManager.getInstance().getWarriorPopulation(woundedSoliderMap.get(userId));
        }
        if (deathSoliderMap.containsKey(userId)) {
            soldierCount += WarriorConfManager.getInstance().getWarriorPopulation(deathSoliderMap.get(userId));
        }
        return soldierCount;
    }

}
