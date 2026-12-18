package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserUraniumWishCard;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUraniumWishCardClearTips;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUraniumWishCardMakeWish;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUraniumWishCardQueryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardDailyTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.activity.common.UraniumWishCardActivityManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@RPCAnnotation
public class UraniumWishCardActivityHandler {

    private static final int FALLBACK_DAY_LEN = 7;
    private static final int FALLBACK_FREE_URANIUM = 100;
    private static final int FALLBACK_DAILY_URANIUM = 200;
    private static final int FALLBACK_TASK_URANIUM = 150;
    private static final ConcurrentHashMap<Long, Boolean> FALLBACK_FREE_CLAIMED = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, Boolean> FALLBACK_PAID = new ConcurrentHashMap<>();

    public static void markFallbackPaid(long userId) {
        FALLBACK_PAID.put(userId, Boolean.TRUE);
    }

    private List<ViewUraniumWishCardDailyTask> buildFallbackDailyTasks(long userId) {
        boolean freeClaimed = Boolean.TRUE.equals(FALLBACK_FREE_CLAIMED.get(userId));
        boolean paid = Boolean.TRUE.equals(FALLBACK_PAID.get(userId));
        List<ViewUraniumWishCardDailyTask> list = Lists.newArrayList();

        ViewUraniumWishCardDailyTask freeTask = new ViewUraniumWishCardDailyTask();
        freeTask.day = 0;
        freeTask.maxCount = 1;
        freeTask.itemCount = FALLBACK_FREE_URANIUM;
        freeTask.count = freeClaimed ? 1 : 0;
        freeTask.state = freeClaimed ? TaskStatus.rewarded.id() : TaskStatus.unRewarded.id();
        list.add(freeTask);

        for (int d = 1; d <= FALLBACK_DAY_LEN; d++) {
            ViewUraniumWishCardDailyTask daily = new ViewUraniumWishCardDailyTask();
            daily.day = d;
            daily.maxCount = 1;
            daily.itemCount = FALLBACK_DAILY_URANIUM;
            daily.count = 0;
            daily.state = paid ? TaskStatus.unRewarded.id() : TaskStatus.unActive.id();
            list.add(daily);
        }

        ViewUraniumWishCardDailyTask taskReward = new ViewUraniumWishCardDailyTask();
        taskReward.day = -1;
        taskReward.maxCount = 3;
        taskReward.itemCount = FALLBACK_TASK_URANIUM;
        taskReward.count = 0;
        taskReward.state = TaskStatus.unActive.id();
        list.add(taskReward);
        return list;
    }

    private List<ViewUraniumWishCardTask> buildFallbackTasks() {
        List<ViewUraniumWishCardTask> list = Lists.newArrayList();
        Object[][] defs = new Object[][] {
            { 1, 1, "累计登录游戏 $0 天 ($1)", 1, 1, 0, 1 },
            { 2, 2, "在城市收集资源达到 $0 次 ($1)", 5, 1, 117440737, 1 },
            { 3, 3, "参与世界探索或击杀丧尸 $0 次 ($1)", 3, 0, 117440755, 1 }
        };
        for (Object[] def : defs) {
            ViewUraniumWishCardTask vt = new ViewUraniumWishCardTask();
            vt.id = ((Integer) def[0]).intValue();
            vt.type = ((Integer) def[1]).intValue();
            vt.desc = (String) def[2];
            vt.target = ((Integer) def[3]).intValue();
            vt.count = ((Integer) def[4]).intValue();
            vt.jumpId = ((Integer) def[5]).intValue();
            vt.rewardTimes = ((Integer) def[6]).intValue();
            list.add(vt);
        }
        return list;
    }

    @RPCMethodAnnotation
    public RPCUraniumWishCardQueryInfo.Response query(RequestContext context, RPCUraniumWishCardQueryInfo.Request request) {
        UserInfo user = context.getUser();
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            boolean freeClaimed = Boolean.TRUE.equals(FALLBACK_FREE_CLAIMED.get(user.getId()));
            boolean paid = Boolean.TRUE.equals(FALLBACK_PAID.get(user.getId()));
            RPCUraniumWishCardQueryInfo.Response response = new RPCUraniumWishCardQueryInfo.Response();
            response.isPaid = Boolean.valueOf(paid);
            response.broadcasts = Collections.<MessageBase> emptyList();
            response.dayLen = FALLBACK_DAY_LEN;
            response.dailyWishCount = 1;
            response.rewardMaxCount = 3000;
            response.count = Integer.valueOf(freeClaimed ? FALLBACK_FREE_URANIUM : 0);
            response.showTaskIdList = Lists.newArrayList();
            response.viewDailyTask = buildFallbackDailyTasks(user.getId());
            response.viewTasks = buildFallbackTasks();
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            return response;
        }
        UserUraniumWishCard userCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(user.getId(), activityConf.id());
        // boolean activityValid = activityConf.isTimeValid(Time.nowLong());
        // Assertion.isTrue(activityValid, RPCErrorType.ErrorActivityEnded, "user %d UraniumWishCardActivity is end. user isPaid=%d isMail=%d.", user.getId(), userCard != null && userCard.isPaid() ? 1 : 0, userCard != null && userCard.isMail() ? 1 : 0);
        RPCUraniumWishCardQueryInfo.Response response = new RPCUraniumWishCardQueryInfo.Response();
        response.isPaid = userCard != null && userCard.isPaid();
        response.broadcasts = UraniumWishCardActivityService.instance.broadcast(activityConf.id());
        response.dayLen = activityConf.getActDayLen();
        // 配置 最高可获得
        // 每日领取 包括免费、任务
        response.viewDailyTask = UraniumWishCardActivityService.instance.queryDailyTasks(user, activityConf.id());
        // 任务列表 包括任务进度、描述
        response.viewTasks = UraniumWishCardActivityService.instance.queryTasks(user, activityConf.id());
        response.showTaskIdList = userCard == null ? Lists.newArrayList() : userCard.getTips();
        response.count = userCard == null ? 0 : userCard.getItemCount();
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCUraniumWishCardMakeWish.Response makeWish(RequestContext context, RPCUraniumWishCardMakeWish.Request request) {
        // 领奖励
        UserInfo user = context.getUser();
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            int type = request != null ? request.type : 1;
            Assertion.isTrue(type == 1, RPCErrorType.ErrorDataError, "user %d UraniumWishCard fallback requires purchase for type %d", user.getId(), type);
            Boolean prev = FALLBACK_FREE_CLAIMED.putIfAbsent(user.getId(), Boolean.TRUE);
            Assertion.isTrue(prev == null, RPCErrorType.ErrorDataError, "user %d already take free reward", user.getId());
            List<Reward> rewards = Lists.newArrayList();
            rewards.add(new Reward(GlobalType.itemMagicCrystal, FALLBACK_FREE_URANIUM));
            RewardService.getInstance().giveRewards(user, rewards);
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            RPCUraniumWishCardMakeWish.Response response = new RPCUraniumWishCardMakeWish.Response();
            response.viewDailyTask = buildFallbackDailyTasks(user.getId());
            response.share = false;
            response.reward = rewards;
            response.broadcasts = Collections.<MessageBase> emptyList();
            response.count = FALLBACK_FREE_URANIUM;
            return response;
        }
        UserUraniumWishCard userCard = UraniumWishCardActivityService.instance.getOrCreateUserUraniumWishCard(user.getId(), activityConf.id());
        int type = request.type;
        List<Reward> rewards = Lists.newArrayList();
        int basicCount = 0;
        int extraCount = 0;
        if (type == 1) {
            // 免费
            int times = userCard.getDailyTimes(0);
            Assertion.isTrue(times < 1, RPCErrorType.ErrorDataError, "user %d already take free reward", user.getId());
            basicCount = activityConf.getBasicFreeCount();
            userCard.addDailyTimes(0, 1);
            userCard.addItemCount(basicCount);
            UraniumWishCardActivityService.instance.update(userCard);
            rewards.add(new Reward(GlobalType.itemMagicCrystal, basicCount));
            RewardService.getInstance().giveRewards(user, rewards);
        } else if (type == 2) {
            Assertion.isTrue(userCard.isPaid(), RPCErrorType.ErrorDataError, "user %d not paid.", user.getId());
            // Assertion.isTrue(userCard.getEndTime() > Time.nowLong(), RPCErrorType.ErrorActivityEnded, "user %d activityId %d is end.", user.getId(), activityConf.id());
            int day = request.day;
            Assertion.isTrue(day > 0 && day <= activityConf.getCurrentDay(), RPCErrorType.ErrorDataError, "user %d error day %d.", user.getId(), day);
            int count = userCard.getDailyTimes(day);
            Assertion.isTrue(count < activityConf.getDailyTimes(), RPCErrorType.ErrorDataError, "user %d not paid.", user.getId());
            basicCount = activityConf.getBasicCount();
            extraCount = activityConf.getRandomCount(userCard.getCountUsed() + 1).get();
            userCard.addDailyTimes(day, 1);
            userCard.addItemCount(basicCount + extraCount);
            UraniumWishCardActivityService.instance.update(userCard);
            rewards.add(new Reward(GlobalType.itemMagicCrystal, basicCount));
            if (extraCount > 0) {
                rewards.add(new Reward(GlobalType.itemMagicCrystal, extraCount));
            }
            RewardService.getInstance().giveRewards(user, rewards);
        } else if (type == 3) {
            Assertion.isTrue(userCard.isPaid(), RPCErrorType.ErrorDataError, "user %d not paid.", user.getId());
            Assertion.isTrue(userCard.getExtraCountUsed() < userCard.getExtraCount(), "user %d task count is 0", user.getId());
            basicCount = activityConf.getBasicTaskCount();
            extraCount = activityConf.getRandomCount(userCard.getCountUsed() + 1).get();
            userCard.addExtraCountUsed(1);
            userCard.addItemCount(basicCount + extraCount);
            UraniumWishCardActivityService.instance.update(userCard);
            rewards.add(new Reward(GlobalType.itemMagicCrystal, basicCount));
            if (extraCount > 0) {
                rewards.add(new Reward(GlobalType.itemMagicCrystal, extraCount));
            }
            RewardService.getInstance().giveRewards(user, rewards);
        } else {
            Assertion.isTrue(false, RPCErrorType.ErrorDataError, "user %d type %d error.", user.getId(), type);
        }

        if (userCard.getItemCount() >= activityConf.getBroadcastMojoVal()) {
            UraniumWishCardActivityService.instance.updateCross(user, activityConf.id(), userCard.getItemCount());
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCUraniumWishCardMakeWish.Response response = new RPCUraniumWishCardMakeWish.Response();
        // UraniumWishCardActivityService.instance.makeWish(user, activityConf.id(), response);
        response.viewDailyTask = UraniumWishCardActivityService.instance.queryDailyTasks(user, activityConf.id());
        response.share = basicCount + extraCount >= activityConf.getShareLimit();
        response.reward = rewards;
        response.broadcasts = UraniumWishCardActivityService.instance.broadcast(activityConf.id());
        response.count = userCard == null ? 0 : userCard.getItemCount();
        return response;
    }

    @RPCMethodAnnotation
    public void clearTips(RequestContext context, RPCUraniumWishCardClearTips.Request request) {
        UserInfo user = context.getUser();
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            LoggerService.debug("user {} clear UraniumWishCard tips (fallback)", user.getId());
            return;
        }
        UserUraniumWishCard userCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(user.getId(), activityConf.id());
        Assertion.notNull(userCard, RPCErrorType.ErrorDataError, "user %d UraniumWishCard not paid.", user.getId());
        userCard.getTips().clear();
        UraniumWishCardActivityService.instance.update(userCard);
        LoggerService.debug("user {} clear UraniumWishCard tips", user.getId());
    }
}
