package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.GameEnums.TipShape;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.user.UserUraniumWishCard;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.cross.bean.UraniumWishCardCrossInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardDailyTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardUser;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.UraniumWishCardActivityManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class UraniumWishCardActivityService {

    public static UraniumWishCardActivityService instance;
    private GameStorageManager storageManager;

    private final ConcurrentHashMap<Integer, List<MessageBase>> record = new ConcurrentHashMap<>();
    private long lastRankRefreshTime = 0;
    private static final int broadcastKey = 1;

    public UraniumWishCardActivityService() {
        instance = this;
    }

    public JdbcDBTool getCrossWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getCrossReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserUraniumWishCard userUraniumWishCard) {
        this.storageManager.create(userUraniumWishCard);
    }

    public void delete(UserUraniumWishCard userUraniumWishCard) {
        this.storageManager.delete(userUraniumWishCard);
    }

    public void update(UserUraniumWishCard userUraniumWishCard) {
        this.storageManager.update(userUraniumWishCard);
    }

    public List<UserUraniumWishCard> queryUserUraniumWishCard(long userId) {
        return this.storageManager.query(UserUraniumWishCard.class, userId);
    }

    public UserUraniumWishCard getUserUraniumWishCard(long userId, long activityId) {
        UserUraniumWishCard card = queryUserUraniumWishCard(userId).stream().filter(u -> u.getActivityId() == activityId).findFirst().orElse(null);
        // if (card != null && card.isPaid() && !Time.isSameDay(card.getDailyResetTime(), Time.nowLong()) && Time.nowLong() < card.getEndTime()) {
        //     UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
        //     if (activityConf != null) {
        //         card.addDailyCount(activityConf.getDailyTimes());
        //     }
        //     card.setDailyResetTime(Time.nowLong());
        //     update(card);
        // }
        return card;
    }

    public UserUraniumWishCard getOrCreateUserUraniumWishCard(long userId, long activityId) {
        UserUraniumWishCard card = getUserUraniumWishCard(userId, activityId);
        if (card == null) {
            card = new UserUraniumWishCard();
            card.setUserId(userId);
            card.setActivityId(activityId);
            card.setEnterTime(Time.nowLong());
            // UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
            // if (activityConf != null) {
            //     card.addDailyTimes(0, activityConf.getDailyTimes());
            // }
            create(card);
        }
        return card;
    }

    public void processLogin(UserInfo user) {
        recordTask(user.getId(), TaskTypeEnum.LOGIN, 1);
        // ScheduleEventManager.instance.submit(new CheckUraniumWishCardActivityEvent(user.getId(), Time.Minute));
    }

    public void onBootstrap() {

    }

    public List<ViewUraniumWishCardDailyTask> queryDailyTasks(UserInfo user, long activityId) {
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activityId %d UraniumWishCardActivityConf is null.", user.getId(), activityId);
        UserUraniumWishCard userUraniumWishCard = getUserUraniumWishCard(user.getId(), activityId);
        // 免费奖励
        int freeId = 0;
        ViewUraniumWishCardDailyTask viewFreeDailyTask = new ViewUraniumWishCardDailyTask();
        viewFreeDailyTask.day = freeId;
        viewFreeDailyTask.maxCount = activityConf.getDailyTimes();
        viewFreeDailyTask.itemCount = activityConf.getBasicFreeCount();
        if (userUraniumWishCard != null) {
            viewFreeDailyTask.count = userUraniumWishCard.getDailyTimes(freeId);
            if (userUraniumWishCard.getDailyTimes(freeId) >= activityConf.getDailyTimes()) {
                viewFreeDailyTask.state = TaskStatus.rewarded.id();
            } else {
                viewFreeDailyTask.state = TaskStatus.unRewarded.id();
            }
        } else {
            viewFreeDailyTask.count = 0;
            viewFreeDailyTask.state = TaskStatus.unRewarded.id();
        }
        List<ViewUraniumWishCardDailyTask> dailyTasks = Lists.newArrayList();
        dailyTasks.add(viewFreeDailyTask);
        for (int d = 1; d <= activityConf.getActDayLen(); d++) {
            ViewUraniumWishCardDailyTask viewDailyTask = new ViewUraniumWishCardDailyTask();
            dailyTasks.add(viewDailyTask);
            viewDailyTask.day = d;
            viewDailyTask.maxCount = activityConf.getDailyTimes();
            viewDailyTask.itemCount = activityConf.getBasicCount();
            if (userUraniumWishCard == null) {
                viewDailyTask.count = 0;
                viewDailyTask.state = TaskStatus.unActive.id();
                continue;
            }
            viewDailyTask.count = userUraniumWishCard.getDailyTimes(d);
            if (userUraniumWishCard.isPaid()) {
                int day = activityConf.getCurrentDay();
                if (day < d) {
                    viewDailyTask.state = TaskStatus.unActive.id();
                } else if (userUraniumWishCard.getDailyTimes(d) >= activityConf.getDailyTimes()) {
                    viewDailyTask.state = TaskStatus.rewarded.id();
                } else {
                    viewDailyTask.state = TaskStatus.unRewarded.id();
                }
            } else {
                viewDailyTask.state = TaskStatus.unActive.id();
            }
        }
        // 任务
        ViewUraniumWishCardDailyTask viewTask = new ViewUraniumWishCardDailyTask();
        dailyTasks.add(viewTask);
        viewTask.day = -1;
        int extraCountUsed = userUraniumWishCard == null ? 0 : userUraniumWishCard.getExtraCountUsed();
        if (userUraniumWishCard == null || !userUraniumWishCard.isPaid() || userUraniumWishCard.getExtraCount() <= 0) {
            viewTask.state = TaskStatus.unActive.id();
        } else if (extraCountUsed < userUraniumWishCard.getExtraCount()) {
            viewTask.state = TaskStatus.unRewarded.id();
        } else {
            viewTask.state = TaskStatus.rewarded.id();
        }
        viewTask.itemCount = activityConf.getBasicTaskCount();
        viewTask.count = extraCountUsed;
        viewTask.maxCount = userUraniumWishCard == null ? 0 : userUraniumWishCard.getExtraCount();
        ;
        return dailyTasks;
    }

    public List<ViewUraniumWishCardTask> queryTasks(UserInfo user, long activityId) {
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activityId %d UraniumWishCardActivityConf is null.", user.getId(), activityId);
        List<ViewUraniumWishCardTask> viewTask = Lists.newArrayList();
        UserUraniumWishCard userUraniumWishCard = getUserUraniumWishCard(user.getId(), activityId);
        for (UraniumWishCardActivityConf.TaskConf taskConf : activityConf.getTaskConfMap().values()) {
            ViewUraniumWishCardTask view = taskConf.toView(activityConf.getBase(), user.getLanguage());
            if (userUraniumWishCard != null) {
                view.count = userUraniumWishCard.getTaskProgress(taskConf.getId());
            }
            viewTask.add(view);
        }
        return viewTask;
    }

    public void recordTask(long userId, TaskTypeEnum type, int count) {
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        if (activityConf == null || !activityConf.isLevelValid(userId)) {
            return;
        }
        UserUraniumWishCard card = getOrCreateUserUraniumWishCard(userId, activityConf.id());
        if (card.isMail()) {
            return;
        }
        List<UraniumWishCardActivityConf.TaskConf> taskConfList = activityConf.getTaskConfMap().values().stream()
                .filter(taskConf -> taskConf.getType() == type.id())
                .collect(Collectors.toList());
        for (UraniumWishCardActivityConf.TaskConf taskConf : taskConfList) {
            if (card.getTaskProgress(taskConf.getId()) >= taskConf.getTarget()) {
                continue;
            }
            int addCount = 0;
            if (taskConf.getTarget() >= card.getTaskProgress(taskConf.getId()) + count) {
                addCount = count;
            } else {
                addCount = taskConf.getTarget() - card.getTaskProgress(taskConf.getId());
            }
            if (addCount > 0) {
                card.setTaskProgress(taskConf.getId(), addCount);
                if (card.getTaskProgress(taskConf.getId()) >= taskConf.getTarget()) {
                    // 任务完成
                    int rewardCount = activityConf.getTaskConf(taskConf.getId()).getRewardTimes();
                    card.addExtraCount(rewardCount);
                    card.getTips().add(taskConf.getId());
                    CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
                }
                update(card);
            }
        }
    }

    // 领奖
    // public void makeWish(UserInfo user, long activityId, RPCUraniumWishCardMakeWish.Response response) {
    //     // UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
    //     // Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activityId %d UraniumWishCardActivityConf is null.", user.getId(), activityId);
    //     // UserUraniumWishCard userCard = UraniumWishCardActivityService.instance.getOrCreateUserUraniumWishCard(user.getId(), activityId);
    //     // Assertion.isTrue(userCard.getEndTime() > Time.nowLong(), RPCErrorType.ErrorActivityEnded, "user %d activityId %d is end.", user.getId(), activityId);
    //     // Assertion.isTrue(userCard.isPaid(), RPCErrorType.ErrorDataError, "user %d not paid.", user.getId());
    //     // Assertion.isTrue(userCard.getCountUsed() < userCard.getCount(), RPCErrorType.ErrorDataError, "user %d wish times %d not enough.", user.getId(), userCard.getCount() - userCard.getCountUsed());
    //     // int basicCount = activityConf.getBasicCount();
    //     // int extraCount = activityConf.getRandomCount(userCard.getCountUsed() + 1).get();
    //     // if (userCard.getDailyCountUsed() < userCard.getDailyCount()) {
    //     //     userCard.addDailyCountUsed(1);
    //     // } else if (userCard.getExtraCountUsed() < userCard.getExtraCount()) {
    //     //     userCard.addExtraCountUsed(1);
    //     // }
    //     // userCard.addItemCount(basicCount + extraCount);
    //     // update(userCard);
    //     // if (userCard.getItemCount() >= activityConf.getBroadcastMojoVal()) {
    //     //     updateCross(user, activityId, userCard.getItemCount());
    //     // }
    //     // List<Reward> rewards = Lists.newArrayList();
    //     // rewards.add(new Reward(GlobalType.itemMagicCrystal, basicCount));
    //     // if (extraCount > 0) {
    //     //     rewards.add(new Reward(GlobalType.itemMagicCrystal, extraCount));
    //     // }
    //     // RewardService.getInstance().giveRewards(user, rewards);
    //     // response.share = basicCount + extraCount >= activityConf.getShareLimit();
    //     // response.reward = rewards;
    //     // response.countUsed = userCard.getCountUsed();
    //     // response.broadcasts = broadcast(activityId);
    //     // CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
    // }

    // public void taskComplete(UserInfo user, long activityId, int taskId, RPCUraniumWishCardClearTips.Response response) {
    //     UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
    //     Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activityId %d UraniumWishCardActivityConf is null.", user.getId(), activityId);
    //     Assertion.notNull(activityConf.getTaskConf(taskId), RPCErrorType.ErrorDataError, "user %d activityId %d UraniumWishCardActivity task %d TaskConf is null.", user.getId(), activityId, taskId);
    //     UserUraniumWishCard userCard = UraniumWishCardActivityService.instance.getOrCreateUserUraniumWishCard(user.getId(), activityId);
    //     Assertion.isTrue(userCard.isPaid(), RPCErrorType.ErrorDataError, "user %d not paid.", user.getId());
    //     Assertion.isTrue(TaskStatus.unRewarded.equals(userCard.getTaskState(taskId)), RPCErrorType.ErrorDataError, "user %d activityId %d UraniumWishCardActivity task %d already complete.", user.getId(), activityId, taskId);
    //     int rewardCount = activityConf.getTaskConf(taskId).getRewardTimes();
    //     userCard.addExtraCount(rewardCount);
    //     userCard.chTaskState(taskId, TaskStatus.rewarded);
    //     update(userCard);
    //     response.count = userCard.getCount();
    //     response.rewardCount = rewardCount;
    //     CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
    // }

    public void updateCross(UserInfo user, long activityId, int count) {
        String sql = "SELECT * FROM " + UraniumWishCardCrossInfo.EntryTableName + " WHERE user_id = ? AND activity_id = ?";
        List<UraniumWishCardCrossInfo> cardCrossInfos = getCrossReadDbTool().queryList(sql, UraniumWishCardCrossInfo.class, new Object[] {user.getId(), activityId});
        UraniumWishCardCrossInfo crossInfo = null;
        for (UraniumWishCardCrossInfo cardCrossInfo : cardCrossInfos) {
            if (cardCrossInfo.getActivityId() == activityId && cardCrossInfo.getUserId() == user.getId()) {
                crossInfo = cardCrossInfo;
                break;
            }
        }
        if (crossInfo != null) {
            crossInfo.setScore(count);
            crossInfo.setUserName(user.getName());
            crossInfo.setUpdateTime(Time.nowLong());
            if (user.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    crossInfo.setAllianceShortName(alliance.getShortName());
                }
            }
            getCrossWriteDbTool().update(crossInfo);
        } else {
            crossInfo = new UraniumWishCardCrossInfo();
            crossInfo.setUserId(user.getId());
            crossInfo.setActivityId(activityId);
            crossInfo.setServerId(ConstantConfig.server_id);
            crossInfo.setScore(count);
            crossInfo.setUserName(user.getName());
            crossInfo.setUpdateTime(Time.nowLong());
            if (user.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    crossInfo.setAllianceShortName(alliance.getShortName());
                }
            }
            getCrossWriteDbTool().save(crossInfo);
        }
    }

    public List<MessageBase> broadcast(long activityId) {
        if (this.lastRankRefreshTime > 0L && Time.nowLong() < this.lastRankRefreshTime + Time.Minute) {
            return this.record.get(broadcastKey);
        }
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
        List<MessageBase> result = new ArrayList<>();
        if (activityConf == null) {
            return result;
        }
        String sql = "SELECT * FROM " + UraniumWishCardCrossInfo.EntryTableName + " WHERE activity_id = ? ORDER BY update_time DESC LIMIT ?";
        List<UraniumWishCardCrossInfo> uwCardCrossInfoList = getCrossWriteDbTool().queryList(sql, UraniumWishCardCrossInfo.class, new Object[] {activityId, activityConf.getBroadcastUserCount()});
        for (UraniumWishCardCrossInfo crossInfo : uwCardCrossInfoList) {
            ViewUraniumWishCardUser view = new ViewUraniumWishCardUser();
            view.userId = crossInfo.getUserId();
            view.serverId = crossInfo.getServerId();
            int cnServerId = GameUtility.transferServerIdByDataServerId(crossInfo.getServerId());
            if (cnServerId > 0) {
                view.cnServerId = cnServerId;
            }
            view.name = crossInfo.getUserName();
            view.allianceShortName = crossInfo.getAllianceShortName();
            view.count = crossInfo.getScore();
            result.add(view);
        }
        this.record.put(broadcastKey, result);
        this.lastRankRefreshTime = Time.nowLong();
        return result;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        if (activityConf == null || !activityConf.isLevelValid(user.getId())) {
            return tips;
        }
        if (wishTip(user, activityConf.id())) {
            tips.add(activityConf.id());
            tips.add((long) TipShape.box.id());
        }
        return tips;
    }

    private boolean wishTip(UserInfo user, long activityId) {
        UserUraniumWishCard card = getUserUraniumWishCard(user.getId(), activityId);
        if (card == null) {
            return false;
        }
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
        if (activityConf == null) {
            return false;
        }
        if (card.getDailyTimes(0) < 1) {
            return true;
        }
        if (!card.isPaid()) {
            return false;
        }
        for (int d = 1; d <= activityConf.getActDayLen(); d++) {
            int currentDay = activityConf.getCurrentDay();
            if (d > currentDay) {
                continue;
            }
            if (card.getDailyTimes(d) < activityConf.getDailyTimes()) {
                return true;
            }
        }
        return card.getExtraCountUsed() < card.getExtraCount();
    }

    @Deprecated
    public void checkUserReturnUranium(long userId) {
        List<UraniumWishCardActivityConf> confs = UraniumWishCardActivityManager.instance.getConfs();
        if (confs.isEmpty()) {
            return;
        }
        String activityIds = Joiner.on(",").join(confs.stream().map(conf -> conf.getBase().getId()).collect(Collectors.toSet()));
        String sql = "select * from " + UserUraniumWishCard.EntryTableName + " where user_id = ? and mail = ? and end_time <= ? and activity_id in(" + activityIds + ")";
        List<UserUraniumWishCard> userCardList = this.storageManager.getDbTool().queryList(sql, UserUraniumWishCard.class, new Object[] {userId, 0, Time.nowLong()});
        for (UserUraniumWishCard userCard : userCardList) {
            userCard.setMail(true);
            this.storageManager.getDbTool().update(userCard);
            if (!userCard.isPaid()) {
                continue;
            }
            UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(userCard.getActivityId());
            if (activityConf == null) {
                continue;
            }
            int dailyCount = 0;
            int freeItemCount = 0;
            for (int d = 0; d <= activityConf.getActDayLen(); d++) {
                int dailyTimes = userCard.getDailyTimes(d);
                if (d == 0) {
                    if (dailyTimes >= 1) {
                        continue;
                    }
                    freeItemCount += activityConf.getBasicFreeCount();
                } else {
                    if (dailyTimes >= activityConf.getDailyTimes()) {
                        continue;
                    }
                    dailyCount += (activityConf.getDailyTimes() - dailyTimes);
                }
            }
            int total = freeItemCount + dailyCount * activityConf.getBasicCount() + (userCard.getExtraCount() - userCard.getExtraCountUsed()) * activityConf.getBasicTaskCount();
            if (total > 0) {
                userCard.setMailCount(total);
                this.storageManager.getDbTool().update(userCard);
                Mails.sendUraniumWishCardRewardMail(MailType.UraniumWishCardReward, userId, activityConf, Lists.newArrayList(new Reward(GlobalType.itemMagicCrystal, total)));
            }
        }
    }

    public void checkReturnUranium(long activityId) {
        ActivityState status = ActivityService.instance.getActivityStatus(activityId);
        if (status == null) {
            status = new ActivityState();
            status.setActivityId(activityId);
            ActivityService.instance.create(status);
        }
        if (status.isFinished()) {
            return;
        }
        status.setFinished(true);
        ActivityService.instance.update(status);
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(activityId);
        if (activityConf == null) {
            return;
        }
        String sql = "SELECT * FROM " + UserUraniumWishCard.EntryTableName + " WHERE activity_id = ? AND paid_time > ? AND mail = ?";
        List<UserUraniumWishCard> userCardList = this.storageManager.getDbTool().queryList(sql, UserUraniumWishCard.class, new Object[] {activityConf.id(), 0, 0});
        for (UserUraniumWishCard userCard : userCardList) {
            userCard.setMail(true);
            this.storageManager.getDbTool().update(userCard);
            if (!userCard.isPaid()) {
                continue;
            }
            // 每日奖励的抽奖次数(1次)
            int dailyCount = 0;
            // 免费的铀矿数量
            int freeItemCount = 0;
            for (int d = 0; d <= activityConf.getActDayLen(); d++) {
                int dailyTimes = userCard.getDailyTimes(d);
                if (d == 0) {
                    if (dailyTimes >= 1) {
                        continue;
                    }
                    freeItemCount += activityConf.getBasicFreeCount();
                } else {
                    if (dailyTimes >= activityConf.getDailyTimes()) {
                        continue;
                    }
                    dailyCount += (activityConf.getDailyTimes() - dailyTimes);
                }
            }
            int total = freeItemCount + dailyCount * activityConf.getBasicCount() + (userCard.getExtraCount() - userCard.getExtraCountUsed()) * activityConf.getBasicTaskCount();
            if (total > 0) {
                userCard.setMailCount(total);
                this.storageManager.getDbTool().update(userCard);
                Mails.sendUraniumWishCardRewardMail(MailType.UraniumWishCardReward, userCard.getUserId(), activityConf, Lists.newArrayList(new Reward(GlobalType.itemMagicCrystal, total)));
            }
        }
    }

}
