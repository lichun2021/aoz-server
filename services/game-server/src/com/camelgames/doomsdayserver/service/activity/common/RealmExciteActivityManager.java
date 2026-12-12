package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class RealmExciteActivityManager extends ActivityManager {

    public static RealmExciteActivityManager instance;

    public RealmExciteActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<RealmExciteActivityConf> activityList = new CopyOnWriteArrayList<RealmExciteActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.RealmExcite;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        RealmExciteActivityConf conf = new RealmExciteActivityConf(newConf);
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
        RealmExciteActivityConf removeConf = null;
        for (RealmExciteActivityConf conf : activityList) {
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
        return new ArrayList<ActivityExhibitionItem>();
    }

    protected void removeActivity(RealmExciteActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public RealmExciteActivityConf getCurActs() {
        for (RealmExciteActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public RealmExciteActivityConf getActById(long activityId) {
        for (RealmExciteActivityConf conf : activityList) {
            if (conf.getId() == activityId)
                return conf;
        }
        return null;
    }

    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (RealmExciteActivityConf conf : activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(user);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

}
