package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActInfo;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishOpenPowerActEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.OpenPowerActService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class OpenPowerActManager extends ActivityManager {

    public static OpenPowerActManager instance;

    public OpenPowerActManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<OpenPowerActConf> activityList = new CopyOnWriteArrayList<OpenPowerActConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.OpenPower;
    }

    @Override
    public void checkStatus() {
        if (ActivityConfManager.instance.getServerLoopOpenTime() <= 0) {
            return;
        }
        long now = Time.nowLong();
        for (OpenPowerActConf activity : activityList) {
            if (activity.isFinished() || !activity.getBase().isVisible()) {
                return;
            }
            UserOpenPowerActInfo info = OpenPowerActService.instance.findActInfoByActId(activity.getId());
            if (info == null && isActivityBegin(activity, now)) {
                this.sendActivity(activity);
            }
        }
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        OpenPowerActConf conf = new OpenPowerActConf(newConf);
        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
        }
        sendActivity(conf);
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        OpenPowerActConf removeConf = null;
        for (OpenPowerActConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
                removeActivity(removeConf);
                break;
            }
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return addActivityConf(newConf);
    }


    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (OpenPowerActConf act : activityList) {
            ActivityExhibitionItem item = act.toExhibitonItem(language);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    private boolean isActivityBegin(OpenPowerActConf activity, long now) {
        return ActivityConfManager.instance.getServerLoopOpenTime() > 0
                && ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second + activity.getBeginHour() * Time.Hour <= now;
    }
    protected void sendActivity(OpenPowerActConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible()) {
            return;
        }
        long now = Time.nowLong();
        UserOpenPowerActInfo info = OpenPowerActService.instance.findActInfoByActId(activity.getId());
        if (info == null && isActivityBegin(activity, now)) {
            long startTime = Time.startOfDay(now);
            info = new UserOpenPowerActInfo();
            info.setActivityId(activity.getId());
            info.setStartTime(startTime);
            info.setEndTime(startTime + activity.getFinishHour() * Time.Hour);
            info.setRewardTime(0);
            OpenPowerActService.instance.createInfo(info);
            ScheduleEventManager.instance.submit(new FinishOpenPowerActEvent(info.getActivityId(), info.getEndTime()));
        }
        if (info != null && info.isTimeValid()) {
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ActivityExhibitionItem item = activity.toExhibitonItem(wu.getLanguage());
                if (item != null) {
                    CommonResponse.addCreateView(userId, item);
                }
            }
        }
    }

    protected void removeActivity(OpenPowerActConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public OpenPowerActConf getActById(long activityId) {
        for (OpenPowerActConf act : activityList) {
            if (act.getId() == activityId) {
                return act;
            }
        }
        return null;
    }

}
