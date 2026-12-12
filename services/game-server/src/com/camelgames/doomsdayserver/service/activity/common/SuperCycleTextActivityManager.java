package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleTextActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.google.common.collect.Lists;

public class SuperCycleTextActivityManager extends ActivityManager {

    public static SuperCycleTextActivityManager instance;

    public SuperCycleTextActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<SuperCycleTextActivityConf> activityList = new CopyOnWriteArrayList<SuperCycleTextActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.SuperCycleText;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SuperCycleTextActivityConf conf = new SuperCycleTextActivityConf(newConf);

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
        SuperCycleTextActivityConf removeConf = null;
        for (SuperCycleTextActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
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

    protected void sendActivity(SuperCycleTextActivityConf activity) {

    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> items = Lists.newArrayList();
        for (SuperCycleTextActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item == null) {
                continue;
            }
            items.add(item);
        }
        return items;
    }

}
