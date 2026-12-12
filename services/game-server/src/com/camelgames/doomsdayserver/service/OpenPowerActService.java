package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.OpenPowerCategory;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf.OpenPowerActTaskConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActRank;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActTask;
import com.camelgames.doomsdayserver.bean.mail.OpenPowerMail;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.CheckOpenPowerActRewardEvent;
import com.camelgames.doomsdayserver.schedule.FinishOpenPowerActEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerActManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class OpenPowerActService {

    public static OpenPowerActService instance;

    protected GameStorageManager storageManager;

    public OpenPowerActService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createInfo(UserOpenPowerActInfo info) {
        this.storageManager.create(info);
    }

    public void updateInfo(UserOpenPowerActInfo info) {
        this.storageManager.update(info);
    }

    public void createRank(UserOpenPowerActRank rank) {
        this.storageManager.create(rank);
    }

    public void createTask(UserOpenPowerActTask task) {
        this.storageManager.create(task);
    }

    public void updateTask(UserOpenPowerActTask task) {
        this.storageManager.update(task);
    }

    public void deleteTask(UserOpenPowerActTask task) {
        this.storageManager.delete(task);
    }

    public UserOpenPowerActInfo findActInfoByActId(long activityId) {
        List<UserOpenPowerActInfo> infos = this.storageManager.query(UserOpenPowerActInfo.class, UserOpenPowerActInfo.DefaultOwnerId);
        for (UserOpenPowerActInfo info : infos) {
            if (info.getActivityId() == activityId)
                return info;
        }
        return null;
    }

    public UserOpenPowerActInfo findCurActInfo() {
        List<UserOpenPowerActInfo> infos = this.storageManager.query(UserOpenPowerActInfo.class, UserOpenPowerActInfo.DefaultOwnerId);
        for (UserOpenPowerActInfo info : infos) {
            if (info.isTimeValid())
                return info;
        }
        return null;
    }

    public List<UserOpenPowerActRank> findRanks(long activityId) {
        return this.storageManager.query(UserOpenPowerActRank.class, activityId);
    }

    public List<UserOpenPowerActTask> findTasks(long userId) {
        return this.storageManager.query(UserOpenPowerActTask.class, userId);
    }

    public List<UserOpenPowerActTask> findTasks(long userId, long activityId) {
        List<UserOpenPowerActTask> ret = Lists.newArrayList();
        List<UserOpenPowerActTask> list = findTasks(userId);
        for (UserOpenPowerActTask l : list) {
            if (l.getActivityId() == activityId)
                ret.add(l);
        }
        return ret;
    }

    public UserOpenPowerActTask findTask(long userId, long activityId, long confPower) {
        List<UserOpenPowerActTask> list = this.findTasks(userId, activityId);
        for (UserOpenPowerActTask l : list) {
            if (l.getTargetValue() == confPower)
                return l;
        }
        return null;
    }

    public void onBootstrap() {
        List<Map> resultItems = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select activity_id, end_time from " + UserOpenPowerActInfo.EntryTableName + " where end_time>" + Time
                .nowLong(), new Object[] {});
        for (Map row : resultItems) {
            long activityId = ((Number) row.get("activity_id")).longValue();
            long endTime = ((Number) row.get("end_time")).longValue();
            ScheduleEventManager.instance.submit(new FinishOpenPowerActEvent(activityId, endTime));
        }
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckOpenPowerActRewardEvent(), Time.Minute, Time.Minute);
    }

    public void processLogin(UserInfo user) {
        refreshPower(user.getId());
    }

    public void refreshPower(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (!user.isLocalUser()) {
            return;
        }
        UserOpenPowerActInfo actInfo = this.findCurActInfo();
        if (actInfo == null || !actInfo.isTimeValid()) {
            return;
        }
        OpenPowerActConf actConf = OpenPowerActManager.instance.getActById(actInfo.getActivityId());
        if (actConf == null) {
            return;
        }
        long power = UserStatisticService.instance.getUserPower(userId);
        for (OpenPowerActTaskConf taskConf : actConf.getTasks()) {
            UserOpenPowerActTask task = this.findTask(user.getId(), actInfo.getActivityId(), taskConf.getPower());
            if (task == null) {
                task = new UserOpenPowerActTask();
                task.setUserId(user.getId());
                task.setActivityId(actInfo.getActivityId());
                task.setEnterTime(Time.nowLong());
                task.setCurrentValue(Math.min(power, taskConf.getPower()));
                task.setTargetValue(taskConf.getPower());
                task.setRewardTime(0);
                this.createTask(task);
            } else {
                if (!task.isReward() && power > task.getCurrentValue()) {
                    task.setCurrentValue(Math.min(power, taskConf.getPower()));
                    this.updateTask(task);
                }
            }
        }

        List<UserOpenPowerActTask> tasks = this.findTasks(user.getId(), actInfo.getActivityId());
        for (UserOpenPowerActTask task : tasks) {
            if (actConf.getTask(task.getTargetValue()) == null) {
                this.deleteTask(task);
            }
        }
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }

    public void createMail(long userId, OpenPowerCategory cate, String v1, List<Reward> rewards) {
        OpenPowerMail mail = new OpenPowerMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.OpenPower);
        mail.setCate(cate);
        mail.setV1(v1);
        mail.setReward(RewardUtil.toList(rewards));
        if (rewards.size() > 0) {
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        UserOpenPowerActInfo actInfo = this.findCurActInfo();
        if (actInfo == null || !actInfo.isTimeValid()) {
            return list;
        }
        OpenPowerActConf actConf = OpenPowerActManager.instance.getActById(actInfo.getActivityId());
        if (actConf == null) {
            return list;
        }
        long size = 0;
        List<UserOpenPowerActTask> tasks = this.findTasks(userId, actInfo.getActivityId());
        for (UserOpenPowerActTask task : tasks) {
            if (!task.isReward() && task.isFinish()) {
                size += 1;
            }

        }
        list.add(actInfo.getActivityId());
        list.add(size);
        return list;
    }

}
