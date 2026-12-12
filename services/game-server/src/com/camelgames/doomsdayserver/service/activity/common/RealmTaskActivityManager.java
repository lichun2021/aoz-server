package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmTaskActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmTaskIdx;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class RealmTaskActivityManager extends ActivityManager {

    public static RealmTaskActivityManager instance;

    public RealmTaskActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<RealmTaskActivityConf> activityList = new CopyOnWriteArrayList<RealmTaskActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.RealmTask;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        RealmTaskActivityConf conf = new RealmTaskActivityConf(newConf);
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
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        RealmTaskActivityConf removeConf = null;
        for (RealmTaskActivityConf conf : activityList) {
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
    public int getActivityLeftProcess(long userId, long activityId) {
        List<UserRealmTaskIdx> tasks = UserRealmTaskService.instance.findOrCreateTaskIdxs(userId, activityId);
        if (tasks.isEmpty()) {
            return 0;
        }

        int allNum = 0;
        int getedNum = 0;
        for (UserRealmTaskIdx userRealmTaskIdx : tasks) {
            if (userRealmTaskIdx.getRewardTime() > 0) {
                allNum += 1;
                getedNum += 1;
            } else {
                allNum += 1;
            }

        }
        int remainNum = allNum - getedNum;
        return remainNum > 0 ? remainNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    protected void removeActivity(RealmTaskActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public List<RealmTaskActivityConf> getCurActs() {
        List<RealmTaskActivityConf> list = Lists.newArrayList();
        for (RealmTaskActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                list.add(conf);
        }
        return list;
    }

    public RealmTaskActivityConf getActById(long activityId) {
        for (RealmTaskActivityConf conf : activityList) {
            if (conf.getId() == activityId)
                return conf;
        }
        return null;
    }

    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (RealmTaskActivityConf conf : activityList) {
            int minLevel = -1;
            for (RealmTaskActivityConf.RealmTaskRewardConf value : conf.getConfMap().values()) {
                if (minLevel == -1) {
                    minLevel = value.getMinLvl();
                } else if (value.getMinLvl() < minLevel) {
                    minLevel = value.getMinLvl();
                }
            }
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= minLevel) {
                ActivityExhibitionItem item = conf.toExhibitonItem(user);
                if (item != null) {
                    list.add(item);
                }
            }
        }
        return list;
    }

}
