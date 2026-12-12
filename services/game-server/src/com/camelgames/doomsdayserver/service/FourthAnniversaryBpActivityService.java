package com.camelgames.doomsdayserver.service;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.FourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryBpConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryBpActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class FourthAnniversaryBpActivityService {

    public static FourthAnniversaryBpActivityService instance;
    private GameStorageManager storageManager;

    public FourthAnniversaryBpActivityService() {
        instance = this;
    }

    public void processLogin(UserInfo user) {
        recordBpTask(user.getId(), FourthAnniversaryBpTask.Login);
    }

    public void onBootstrap() {

    }

    /**
     * 以下情况提示红点：
     * 1）每日首次登录时提示叹号红点，点击一次活动入口icon后红点消失；
     * 2）有未领取的奖励时提示礼盒红点，奖励领取完毕后红点消失；
     * 3）首次出现继续领取按钮时提示红点，同时活动入口icon有红点，点击一次继续领取按钮后红点消失；
     * @param user
     * @return
     */
    public List<Long> getTips(UserInfo user) {
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return Lists.newArrayList();
        }
        UserFourthAnniversaryBpAct userAct = getUserForthAnniversaryBpAct(user.getId(), actConf.id());
        if (userAct == null) {
            return Lists.newArrayList();
        }
        // 提示 3）首次出现继续领取按钮时提示红点，同时活动入口icon有红点，点击一次继续领取按钮后红点消失
        if (userAct.getTips().contains(1)) {
            return Lists.newArrayList(actConf.id(), 1L);
        }
        // 提示2）有可领取的奖励
        for (Integer level : actConf.getScoreRewardMap().keySet()) {
            if (level > actConf.getBpLevel(userAct.getScore())) {
                continue;
            }
            if (!userAct.hasLayer(level) || (userAct.isUnlockSenior() && !userAct.hasLayerSenior(level))) {
                return Lists.newArrayList(actConf.id(), 1L);
            }
        }
        // 提示可解锁高级奖励
        //if (!userAct.getLayerSet().isEmpty() && userAct.getLayerSeniorSet().isEmpty()) {
        //    return Lists.newArrayList(actConf.id(), 1L);
        //}
        return Lists.newArrayList();
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserFourthAnniversaryBpAct userFourthAnniversaryBpAct) {
        this.storageManager.create(userFourthAnniversaryBpAct);
    }

    public void create(UserFourthAnniversaryBpTask userFourthAnniversaryBpTask) {
        this.storageManager.create(userFourthAnniversaryBpTask);
    }

    public void delete(UserFourthAnniversaryBpAct userFourthAnniversaryBpAct) {
        this.storageManager.delete(userFourthAnniversaryBpAct);
    }

    public void delete(UserFourthAnniversaryBpTask userFourthAnniversaryBpTask) {
        this.storageManager.delete(userFourthAnniversaryBpTask);
    }

    public UserFourthAnniversaryBpAct getUserForthAnniversaryBpAct(long userId, long aid) {
        List<UserFourthAnniversaryBpAct> entryList = this.storageManager.query(UserFourthAnniversaryBpAct.class, userId);
        for (UserFourthAnniversaryBpAct userAct : entryList) {
            if (userAct.getActivityId() == aid) {
                return userAct;
            }
        }
        return null;
    }

    public UserFourthAnniversaryBpAct getOrCreateUserForthAnniversaryBpAct(long userId, long aid) {
        UserFourthAnniversaryBpAct userAct = getUserForthAnniversaryBpAct(userId, aid);
        if (userAct == null) {
            userAct = new UserFourthAnniversaryBpAct();
            userAct.setUserId(userId);
            userAct.setActivityId(aid);
            create(userAct);
        }
        return userAct;
    }

    public Map<Integer, UserFourthAnniversaryBpTask> getUserForthAnniversaryBpTask(long userId, long aid) {
        List<UserFourthAnniversaryBpTask> objectList = this.storageManager.query(UserFourthAnniversaryBpTask.class, userId);
        Map<Integer, UserFourthAnniversaryBpTask> taskList = Maps.newHashMap();
        for (UserFourthAnniversaryBpTask userAct : objectList) {
            if (userAct.getActivityId() == aid) {
                taskList.put(userAct.getTaskId(), userAct);
            }
        }
        return taskList;
    }

    public void update(UserFourthAnniversaryBpAct userFourthAnniversaryBpAct) {
        this.storageManager.update(userFourthAnniversaryBpAct);
    }

    public void update(UserFourthAnniversaryBpTask userFourthAnniversaryBpTask) {
        this.storageManager.update(userFourthAnniversaryBpTask);
    }

    public void recordBpTask(long userId, FourthAnniversaryBpTask taskId) {
        recordBpTask(userId, taskId, 1);
    }

    /**
     * 记录一下完成的任务
     *
     * @param userId UserID
     * @param taskId 任务类型]
     * @param addVal 增加进度值
     */
    public void recordBpTask(long userId, FourthAnniversaryBpTask taskId, int addVal) {
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return;
        }
        FourthAnniversaryBpConf.TaskConf taskConf = actConf.getTask(taskId);
        if (taskConf == null) {
            return;
        }
        Map<Integer, UserFourthAnniversaryBpTask> userTaskMap = getUserForthAnniversaryBpTask(userId, actConf.id());
        UserFourthAnniversaryBpTask userTask = userTaskMap.get(taskId.id());
        if (userTask == null) {
            userTask = new UserFourthAnniversaryBpTask();
            userTask.setUserId(userId);
            userTask.setActivityId(actConf.id());
            userTask.setTaskId(taskId.id());
            create(userTask);
        }
        if (userTask.getFinishCount() >= taskConf.getAchieveCount()) {
            // 已完成
            return;
        }
        if (FourthAnniversaryBpTask.Login.id() == userTask.getTaskId()) {
            if (!userTask.isSameDay(Time.nowInt())) {
                userTask.setCount(0);
            } else {
                return;
            }
        }
        userTask.addCount(addVal);
        // 可完成的次数
        int finishTimes = taskConf.getAchieveCount() - userTask.getFinishCount();
        int addBpScore = 0;
        for (int n = 0; n < finishTimes; n++) {
            if (userTask.getCount() < taskConf.getTarget()) {
                break;
            }
            // 完成一轮任务
            userTask.addFinishCount(1);
            userTask.setCount(userTask.getCount() - taskConf.getTarget());
            addBpScore += taskConf.getScore();
            if (userTask.getTaskId() == FourthAnniversaryBpTask.Login.id() || userTask.getFinishCount() >= taskConf.getAchieveCount()) {
                // 一天完成一次，让进度条顶满
                userTask.setCount(taskConf.getTarget());
                break;
            }
        }
        update(userTask);
        addScore(userId, actConf, addBpScore);
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }

    /**
     * 给BP加分
     */
    private void addScore(long userId, FourthAnniversaryBpConf actConf, int addScore) {
        UserFourthAnniversaryBpAct userBpAct = getOrCreateUserForthAnniversaryBpAct(userId, actConf.id());
        userBpAct.addScore(addScore);
        userBpAct.setLevel(actConf.getBpLevel(userBpAct.getScore()));
        update(userBpAct);
        ActivityService.instance.recordAnniCakeTask(userId, TaskTypeEnum.ForthAnniversaryBP_LEVEL, userBpAct.getLevel());
    }

    /**
     * 获取玩家最新的限定bp等级
     */
    public int getUserNewBpLevel(long userId) {
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return 0;
        }
        UserFourthAnniversaryBpAct userBpAct = getUserForthAnniversaryBpAct(userId, actConf.id());
        if (userBpAct == null) {
            return 0;
        }
        return actConf.getBpLevel(userBpAct.getScore());
    }
}
