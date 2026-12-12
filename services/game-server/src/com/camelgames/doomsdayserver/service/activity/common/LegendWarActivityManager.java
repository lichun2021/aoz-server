package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.LegendWarActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public final class LegendWarActivityManager extends ActivityManager {

    public static LegendWarActivityManager instance = new LegendWarActivityManager();

    public LegendWarActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<LegendWarActivityConf> activityList = new CopyOnWriteArrayList<LegendWarActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.LegendWar;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        LegendWarActivityConf conf = new LegendWarActivityConf(newConf);
        boolean isExists = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExists = true;
                break;
            }
        }
        if (!isExists) {
            activityList.add(conf);
        }
        sendActivity(conf);
        return isExists;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        LegendWarActivityConf removeConf = null;
        for (LegendWarActivityConf conf : activityList) {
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

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (LegendWarActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(LegendWarActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = activity.toExhibitonItem(userId);
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void removeActivity(LegendWarActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public LegendWarActivityConf getAct(long activityId) {
        for (LegendWarActivityConf act : this.activityList) {
            if (act.getId() == activityId)
                return act;
        }
        return null;
    }
    
    public LegendWarActivityConf getCurrentViewValidActivity() {
        LegendWarActivityConf resultConf = null;
        for (LegendWarActivityConf conf : activityList) {
            if (conf.getBase().isViewValid()) {
                if (resultConf == null) {
                    resultConf = conf;
                } else if (conf.getBase().isValid()) {
                    if (!resultConf.getBase().isValid() || conf.getId() > resultConf.getId()) {
                        resultConf = conf;
                    }
                }
            }
        }
        return resultConf;
    }

    public long getCurrentActStartTime() {
        for (LegendWarActivityConf act : this.activityList) {
            if (Time.nowInt() < act.getBase().getBeginTime() || (Time.nowInt() >= act.getBase().getBeginTime() && Time.nowInt() <= act.getBase().getEndTime())) {
                return (0L + act.getBase().getBeginTime()) * 1000;
            }

        }
        return 0;
    }

}
