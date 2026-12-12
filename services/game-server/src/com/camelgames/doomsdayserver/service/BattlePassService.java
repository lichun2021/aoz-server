package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicBoolean;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBattlePassState;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf.BattlePassTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf.BattlePassTierRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassBuyScoreLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassTaskLog;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBattlePassReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBattlePassTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishBattlePassActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.BattlePassActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class BattlePassService {

    public static BattlePassService instance;

    private GameStorageManager storageManager;

    public BattlePassService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserBattlePassActivity userBattlePassActivity) {
        this.storageManager.create(userBattlePassActivity);
    }

    public void update(UserBattlePassActivity userBattlePassActivity) {
        this.storageManager.update(userBattlePassActivity);
    }

    public void create(UserBattlePassTask task) {
        this.storageManager.create(task);
    }

    public void update(UserBattlePassTask task) {
        this.storageManager.update(task);
    }

    public ActivityBattlePassState getBattlePassState(long id) {
        return this.storageManager.get(ActivityBattlePassState.class, id);
    }

    public void update(ActivityBattlePassState state) {
        this.storageManager.update(state);
    }

    public void create(ActivityBattlePassState state) {
        this.storageManager.create(state);
    }

    public void create(UserBattlePassTaskLog userBattlePassTaskLog) {
        this.storageManager.create(userBattlePassTaskLog);
    }

    public void create(UserBattlePassBuyScoreLog buyScoreLog) {
        this.storageManager.create(buyScoreLog);
    }

    public UserBattlePassActivity findUserBattlePass(long userId, long activityId) {
        List<UserBattlePassActivity> list = this.storageManager.query(UserBattlePassActivity.class, userId);
        for (UserBattlePassActivity l : list) {
            if (l.getActivityId() == activityId) {
                return l;
            }
        }
        UserBattlePassActivity userBattlePass = new UserBattlePassActivity();
        userBattlePass.setActivityId(activityId);
        userBattlePass.setUserId(userId);
        userBattlePass.setEnterTime(Time.nowLong());
        userBattlePass.setBuyBattlePass(false);
        userBattlePass.setScore(0);
        this.create(userBattlePass);
        return userBattlePass;
    }

    public Map<Integer, UserBattlePassTask> queryTaskMap(long userId, long activityId) {
        List<UserBattlePassTask> list = this.storageManager.query(UserBattlePassTask.class, userId);
        Map<Integer, UserBattlePassTask> map = new TreeMap<Integer, UserBattlePassTask>();
        for (UserBattlePassTask task : list) {
            if (task.getActivityId() == activityId) {
                map.put(task.getTaskIndex(), task);
            }
        }
        return map;
    }

    public List<ViewBattlePassTask> createTaskViews(UserInfo user, BattlePassActivityConf conf) {
        Map<Integer, UserBattlePassTask> taskMap = this.queryTaskMap(user.getId(), conf.getId());
        List<ViewBattlePassTask> views = Lists.newArrayList();
        for (BattlePassTaskConf taskConf : conf.getTaskConfs()) {
            ViewBattlePassTask view = new ViewBattlePassTask();
            view.id = taskConf.getId();
            view.gid = taskConf.getGid();
            view.icon = taskConf.getIcon();
            view.target = taskConf.getTarget();
            view.score = taskConf.getScore();
            UserBattlePassTask userTask = taskMap.get(view.id);
            if (userTask != null && taskConf.isDaily() && !Time.isSameDay(userTask.getRefreshTime(), Time.nowLong())) {
                userTask.reset();
                this.update(userTask);
            }
            view.finish = userTask != null ? userTask.isFinish() : false;
            if (view.finish) {
                view.progress = view.target;
            } else {
                view.progress = userTask != null ? userTask.getTargetCount() : 0;
            }
            view.type = taskConf.isDaily() ? 0 : 1;
            views.add(view);
        }
        return views;
    }

    public List<ViewBattlePassReward> createTierRewardViews(UserBattlePassActivity userBattlePass, BattlePassActivityConf conf) {
        List<ViewBattlePassReward> views = Lists.newArrayList();
        for (BattlePassTierRewardConf tierRewardConf : conf.getTierRewardConfs()) {
            ViewBattlePassReward view = new ViewBattlePassReward();
            view.id = tierRewardConf.getId();
            view.battlePass = tierRewardConf.isBattlePass();
            view.score = tierRewardConf.getScore();
            view.specialShow = tierRewardConf.isSpecialShow();
            view.take = userBattlePass.containRewardId(tierRewardConf.getId());
            view.rewards = tierRewardConf.getRewards();
            view.level = tierRewardConf.getLevel();
            views.add(view);
        }
        return views;
    }

    public List<Reward> takeTierReward(UserInfo user, BattlePassActivityConf conf, int rewardId) {
        BattlePassTierRewardConf rewardConf = conf.getTierRewardConf(rewardId);
        Assertion.isTrue(rewardConf != null, "no tier reward conf find!");
        UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), conf.getId());
        Assertion.isTrue(!rewardConf.isBattlePass() || userBattlePass.isBuyBattlePass(), RPCErrorType.ErrorActivityNotBuyPass, "need battle pass!");
        Assertion.isTrue(rewardConf.getScore() <= userBattlePass.getScore(), RPCErrorType.ErrorDataError,"score not enough! required score=%d, user score:%d", rewardConf.getScore(),userBattlePass.getScore());
        if (!userBattlePass.containRewardId(rewardId)) {
            userBattlePass.addFinishRewardId(rewardId);
            this.update(userBattlePass);
            RewardService.getInstance().giveRewards(user, rewardConf.getRewards());
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        }
        return rewardConf.getRewards();
    }

    public List<Reward> takeTierAllReward(UserInfo user, BattlePassActivityConf conf) {
        List<BattlePassTierRewardConf> confs = conf.getTierRewardConfs();
        List<Reward> allRewards = Lists.newArrayList();
        UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), conf.getId());
        for (BattlePassTierRewardConf rewardConf : confs) {
            if (!rewardConf.isBattlePass() || userBattlePass.isBuyBattlePass()) {
                if (userBattlePass.containRewardId(rewardConf.getId())) {
                    continue;
                }
                if (userBattlePass.getScore() < rewardConf.getScore()) {
                    continue;
                }
                if (!userBattlePass.containRewardId(rewardConf.getId())) {
                    userBattlePass.addFinishRewardId(rewardConf.getId());
                    allRewards = RewardUtil.combine(allRewards, rewardConf.getRewards());
                    LoggerService.debug("user {} get the battlepass conf id:{}, need score:{}, user score:{}", userBattlePass.getUserId(), rewardConf.getId(), rewardConf.getScore(), userBattlePass.getScore());
                }
            }
        }
        if (!allRewards.isEmpty()) {
            this.update(userBattlePass);
            RewardService.getInstance().giveRewards(user, allRewards);
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        }
        return allRewards;
    }

    public void asynRecord(final UserInfo user, final BattlePassTaskType taskType, final int count) {
        if (user.getId() != UserInfo.ADMIN_USER && user.getId() != UserInfo.NO_USER && user.getId() != UserInfo.NPC_USER) {
            final BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
            if (conf != null) {
                final long startTime = RequestContext.getCurrentStartTime();
                final String name = RequestContext.getCurrentContextName();
                final String threadName = Thread.currentThread().getName();
                ScheduleEventManager.instance.submit(new ScheduleEvent() {
                    @Override
                    public void exec() {
                        LoggerService.debug("record battle pass user {}, serverid {}, taskType {}, count {} contextName {} threadName {} startTime {} ",
                                user.getId(), user.getServerId(), taskType.toString(), count, name, threadName, startTime);
                        if (MapNodeManager.getInstance().lockUser(user.getId())) {
                            record(user, conf, taskType, count);
                        } else {
                            LoggerService.error(
                                    "record battle pass error, can not find user! user {}, serverid {}, taskType {}, count {} contextName {} threadName {} startTime {} ",
                                    user.getId(), user.getServerId(), taskType.toString(), count, name, threadName, startTime);
                        }
                    }
                });
            }
        }
    }

    protected void record(UserInfo user, BattlePassActivityConf conf, BattlePassTaskType taskType, int count) {
        List<BattlePassTaskConf> taskConfs = conf.getTaskConfByType(taskType.id());
        if (taskConfs == null) {
            return;
        }
        Map<Integer, UserBattlePassTask> userTaskMap = this.queryTaskMap(user.getId(), conf.getId());
        int addScore = 0;
        for (BattlePassTaskConf taskConf : taskConfs) {
            UserBattlePassTask userBattlePassTask = findBattlePassTask(user, userTaskMap, conf.getId(), taskConf);
            if (userBattlePassTask.isFinish()) {
                continue;
            }

            switch (taskType) {
            case DailyTaskScore: //直接用count代替数据库里面的数值
                if (userBattlePassTask.getTargetCount() > count) {
                    // 很可能同一个事务抛出了多个事件，时序问题导致会出错，先注释掉这个消息
                    //                    LoggerService.error("record battle pass value error!old value>= new value!user={}, taskType={}, taskIndex={}, old value={}, new value={}",
                    //                            user.getId(), taskType.toString(), taskConf.getId(), userBattlePassTask.getTargetCount(), count);
                    continue;
                } else if (userBattlePassTask.getTargetCount() == count) {
                    continue;
                }
                userBattlePassTask.setTargetCount(count);
                break;

                case TDEndless: //忽略count,默认为1
                case TDShop:
            case ComposeDiamond:
            case UpgradeDiamond:
            case ProduceEquip:
            case AllianceBoss:
            case AllianceRaid:
            case AllianceSettle:
            case MapWorldBossNew:
            case AllianceNPC:
            case AllianceShop:
            case WorldChat:
            case MarchSpeedUp:
            case InviteFriend:
            case ResourceSale:
            case AttackCity:
                userBattlePassTask.setTargetCount(userBattlePassTask.getTargetCount() + 1);
                break;
            case RecruitHero:
            case KilledEnemy:
            case Pay:
                userBattlePassTask.setTargetCount(userBattlePassTask.getTargetCount() + count);
                break;

            default:
                throw new RuntimeException("not support taskType! type=" + taskType.toString());

            }
            if (userBattlePassTask.getTargetCount() >= taskConf.getTarget()) {
                userBattlePassTask.setFinish(true);
                addScore += taskConf.getScore();
                //tasklog
                UserBattlePassTaskLog log = new UserBattlePassTaskLog();
                log.setUserId(user.getId());
                log.setActivityId(userBattlePassTask.getActivityId());
                log.setTaskIndex(userBattlePassTask.getTaskIndex());
                log.setFinishTime(Time.nowInt());
                log.setScore(addScore);
                this.create(log);
            }
            this.update(userBattlePassTask);
        }
        if (addScore > 0) {
            UserBattlePassActivity userBattlePass = this.findUserBattlePass(user.getId(), conf.getId());
            userBattlePass.setScore(userBattlePass.getScore() + addScore);
            this.update(userBattlePass);
            if(checkTierRewardState(conf, userBattlePass)){
                CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            }
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        final BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if(conf != null && conf.isValid()) {
            UserBattlePassActivity userBattlePass = this.findUserBattlePass(userId, conf.getId());
            long size = 0;
            for (BattlePassTierRewardConf tierRewardConf : conf.getTierRewardConfs()) {
                if(tierRewardConf.isBattlePass()){
                    if(userBattlePass.isBuyBattlePass() && userBattlePass.getScore() >= tierRewardConf.getScore() && !userBattlePass.containRewardId(tierRewardConf.getId())){
                        size += 1;
                    }
                }else{
                    if(userBattlePass.getScore() >= tierRewardConf.getScore() && !userBattlePass.containRewardId(tierRewardConf.getId())){
                        size += 1;
                    }
                }
            }
            list.add(conf.getId());
            list.add(size);
        }
        return list;
    }

    public boolean checkTierRewardState(BattlePassActivityConf conf,UserBattlePassActivity userBattlePass){
        for (BattlePassTierRewardConf tierRewardConf : conf.getTierRewardConfs()) {
            if(tierRewardConf.isBattlePass()){
                if(userBattlePass.isBuyBattlePass() && userBattlePass.getScore() >= tierRewardConf.getScore() && !userBattlePass.containRewardId(tierRewardConf.getId())){
                    return true;
                }
            }else{
                if(userBattlePass.getScore() >= tierRewardConf.getScore() && !userBattlePass.containRewardId(tierRewardConf.getId())){
                    return true;
                }
            }
        }
        return false;
    }

    public UserBattlePassTask findBattlePassTask(UserInfo user, Map<Integer, UserBattlePassTask> userTaskMap, long activityId, BattlePassTaskConf taskConf) {
        UserBattlePassTask userBattlePassTask = userTaskMap.get(taskConf.getId());
        if (userBattlePassTask == null) {
            userBattlePassTask = new UserBattlePassTask();
            userBattlePassTask.init(user.getId(), activityId, taskConf.getId());
            this.create(userBattlePassTask);
        } else if (taskConf.isDaily()) {
            long now = Time.nowLong();
            if (!Time.isSameDay(now, userBattlePassTask.getRefreshTime())) {
                userBattlePassTask.reset();
                this.update(userBattlePassTask);
            }
        }
        return userBattlePassTask;
    }

    public void checkActivityConf(BattlePassActivityConf conf) {
        ActivityBattlePassState state = this.getBattlePassState(conf.getId());
        if (state == null) {
            state = new ActivityBattlePassState();
            state.setActivityId(conf.getId());
            this.create(state);
        }
        if (!state.isSendMail()) {
            state.setStartTime(conf.getBase().getBeginTime());
            state.setEndTime(conf.getBase().getEndTime());
            this.update(state);
            if (conf.getBase().isEnable() && Time.nowLong() - conf.getBase().getEndTime() * 1000L < 7L * 3600 * 24 * 1000) {//保险系统，已经结束7天以上的活动就不考虑相关邮件发送了
                long delay = Math.max(0, conf.getBase().getEndTime() * 1000L - Time.nowLong() + 5 * 60 * 1000L);
                ScheduleEventManager.instance.submit(new FinishBattlePassActivityEvent(conf.getId(), delay, null));
            }

        }
    }

    public List<Long> finishActivity(ActivityBattlePassState state, List<Long> userIds) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(state.getActivityId());
        if (conf == null) {
            state.setSendMail(true);
            state.setSendMailTime(Time.nowInt());
            this.update(state);
            LoggerService.error("finish activity error! can not find battle pass activity {} conf", state.getActivityId());
            return null;
        }
        if (userIds == null) {
            userIds = (List<Long>) this.storageManager.getDbTool().getJdbcTemplate().queryForList(
                    "select user_id from " + new UserBattlePassActivity().getEntryTableName() + " where activity_id=? and finish=0",
                    new Object[] { state.getActivityId() }, Long.class);
        }
        List<Long> needRemoveUsers = Lists.newArrayList();
        int maxCount = 100; //一个transaction处理的最多用户
        int count = 0;
        for (long userId : userIds) {
            needRemoveUsers.add(userId);
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            AtomicBoolean hasExpiredItem = new AtomicBoolean(false);
            finishActivity(conf, userId, hasExpiredItem);
            if (hasExpiredItem.get()) {
                break;
            }
            count++;
            if (count >= maxCount) {
                break;
            }
        }

        LoggerService.debug("finish battle pass activity {}, process {} user", state.getActivityId(), needRemoveUsers.size());
        userIds.removeAll(needRemoveUsers);
        if (userIds.size() == 0) {
            state.setSendMail(true);
            state.setSendMailTime(Time.nowInt());
            this.update(state);
        }
        return userIds;
    }

    /**
     * @param conf
     * @param userId
     * @param hasExpireItem: 返回用户是否有过期道具的判断，由于过期道具涉及到删除记录操作，多个用户删除记录的时候有可能造成死锁冲突，所以为了稳妥期间，把包含删除道具的用户分到不同的transaction
     */
    private void finishActivity(BattlePassActivityConf conf, long userId, AtomicBoolean hasExpireItem) {
        UserBattlePassActivity userBattlePass = findUserBattlePass(userId, conf.getId());
        if (userBattlePass.isFinish()) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<Reward> rewards = Lists.newArrayList();
        for (BattlePassTierRewardConf tierConf : conf.getTierRewardConfs()) {
            if (userBattlePass.getScore() >= tierConf.getScore() && (!tierConf.isBattlePass() || userBattlePass.isBuyBattlePass())) {
                if(userBattlePass.containRewardId(tierConf.getId())){
                    continue;
                }
                LoggerService.debug("finish battle pass activity {} , user {}, tierReward index {} ", conf.getId(), user.getId(), tierConf.getId());
                for (Reward r : tierConf.getRewards()) {
                    RewardUtil.combine(rewards, r);
                }
                userBattlePass.addFinishRewardId(tierConf.getId());
            }
        }


        hasExpireItem.set(false);
        ItemInfo item = ItemService.instance.getItem(userId, conf.getChestKeyGid(), 0);
        if (item != null) {
            if (conf.getExpiredChestKeyGid() > 0) {
                Reward r = new Reward(conf.getExpiredChestKeyGid(), item.getCount());
                RewardUtil.combine(rewards, r);
                RewardService.getInstance().pay(user, new Reward(item.getGid(), item.getCount()));
                hasExpireItem.set(true);
                LoggerService.debug("finish battle pass activity {} , user {}, check key {} count {} expired!", conf.getId(), userId, r.getId(), r.getCount());
            } else {
                LoggerService.debug("finish battle pass activity {} , user {} , can not found expiredChestKeyGid!", conf.getId(), userId);
            }
        }
        if (rewards.size() > 0) {
            if (conf.getExpiredChestKeyGid() > 0) {
                List<Reward> newReward = Lists.newArrayList();
                for (Reward r : rewards) {
                    if (r.getId() == conf.getChestKeyGid()) {
                        newReward.add(new Reward(conf.getExpiredChestKeyGid(), r.getLevel(), r.getCount()));
                        LoggerService.debug("finish battle pass activity {}, user {}, change key in email! key {}, count {} expired!", conf.getId(), userId,
                                conf.getChestKeyGid(), r.getCount());
                    } else {
                        newReward.add(r);
                    }
                }
                rewards = newReward;
            }
            Mails.sendBattlePassExpiredMail(user, conf, rewards);
            LoggerService.debug("finish battle pass activity {} user {}, expired rewards {}", conf.getId(), userId, RewardUtil.to(rewards));
        } else {
            LoggerService.debug("finish battle pass activity {} user {}, no expired rewards!", conf.getId(), userId);
        }
        userBattlePass.setFinish(true);
        userBattlePass.setFinishTime(Time.nowInt());
        this.update(userBattlePass);
    }

    public int getBuildQueueDay(long userId) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if (conf == null || !conf.isValid() || conf.getAddQueueDay() == 0) {
            return 0;
        }
        UserBattlePassActivity userBattlePass = this.findUserBattlePass(userId, conf.getId());
        return userBattlePass == null || !userBattlePass.isBuyBattlePass() ? conf.getAddQueueDay() : 0;
    }

    /**
     * 业务调整，后续所有BP都不再支持增加建筑队列功能
     */
    @Deprecated
    public void addBuildQueue(long userId, BattlePassActivityConf activityConf) {
        if (activityConf.getAddQueueDay() == 0) {
            return;
        }
        boolean firstUse = true;
        long duration = activityConf.getAddQueueDay() * Time.Day;
        List<CityBuff> buffList = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff buff : buffList) {
            if (buff.getGid() == GlobalType.itemBuildQueue.id()) {
                buff.setExpireTime(buff.getExpireTime() + duration);
                CityBuffService.instance.update(buff);
                firstUse = false;
                break;
            }
        }

        if (firstUse) {
            long expireTime = Time.nowLong() + duration;
            CityBuffService.instance.createBuff(userId, GlobalType.itemBuildQueue.id(), 0, expireTime);
        }
        CommonResponse.getUpdate(userId).battlePassBuildQueue = BattlePassService.instance.getBuildQueueDay(userId);
    }
}
