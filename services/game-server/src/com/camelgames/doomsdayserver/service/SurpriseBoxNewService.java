package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxNewActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurpriseBoxNewActivity;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxNewActivityManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;

import java.util.Map;

public class SurpriseBoxNewService {

    public static SurpriseBoxNewService instance;
    public static SurpriseBoxNewService getInstance() { return instance; }

    private GameStorageManager storageManager;

    public SurpriseBoxNewService() { instance = this; }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(EntryObject entryObject) {
        getStorageManager().create(entryObject);
    }

    public void update(EntryObject entryObject) {
        getStorageManager().update(entryObject);
    }

    public UserSurpriseBoxNewActivity getUserActivity(long userId, long activityId) {
        UserSurpriseBoxNewActivity userActivity = ActivityService.instance.getUserActivityByActivityId(UserSurpriseBoxNewActivity.class, userId, activityId);
        if (userActivity == null) {
            userActivity = new UserSurpriseBoxNewActivity();
            userActivity.setActivityId(activityId);
            userActivity.setUserId(userId);
            userActivity.setOpenGate(false);
            userActivity.setJump(false);
            userActivity.setLastRewardTime(0);
            ActivityService.instance.create(userActivity);
        }
        return userActivity;
    }

    public void recordTaskProgress(long userId, TaskTypeEnum type, int num) {
        SurpriseBoxNewActivityConf conf = SurpriseBoxNewActivityManager.instance.getCurrentActConf();
        if (conf != null && conf.getSubTaskTypeConfMap().containsKey(type.id())) {
            int day = Time.getDaysToNow(conf.getBase().getBeginTime());
            int taskId = conf.getSubTaskTypeConfMap().get(type.id());
            UserSurpriseBoxNewActivity userActivity = getUserActivity(userId, conf.id());
            if (userActivity.isUnfinished(day, taskId)) {
                userActivity.addNum(day, taskId, num);
                int newNum = userActivity.getCount().get(day).get(taskId);
                SurpriseBoxNewActivityConf.SubTaskConf subTaskConf = conf.getSubTaskConfMap().get(taskId);
                if (newNum >= subTaskConf.getRequireNum()) {
                    userActivity.finishTask(day, taskId);
                }
                ActivityService.instance.update(userActivity);
                CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
            }
        }
    }

    public boolean canReward(long userId, SurpriseBoxNewActivityConf conf) {
        int day = Time.getDaysToNow(conf.getBase().getBeginTime());
        UserSurpriseBoxNewActivity userActivity = getUserActivity(userId, conf.id());
        Map<Integer, Integer> dayStatus = userActivity.getStatus().get(day);
        if (dayStatus != null && !dayStatus.isEmpty()) {
            return dayStatus.values().stream().filter(e -> e == GameEnums.ActivityTaskStatus.finished.id()).findAny().isPresent();
        }
        return false;
    }
}
