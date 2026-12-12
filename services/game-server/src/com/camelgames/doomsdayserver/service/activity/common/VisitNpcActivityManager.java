package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.VisitNpcActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.VisitNpcActivityConf.VisitNpcRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserVisitNpcActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.VisitNpcService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class VisitNpcActivityManager extends ActivityManager {

    public static VisitNpcActivityManager instance;

    public VisitNpcActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<VisitNpcActivityConf> activityList = new CopyOnWriteArrayList<VisitNpcActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.halloween;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        VisitNpcActivityConf conf = new VisitNpcActivityConf(newConf);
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
        VisitNpcActivityConf removeConf = null;
        for (VisitNpcActivityConf conf : activityList) {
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
        VisitNpcActivityConf act = VisitNpcActivityManager.instance.getCurrentActivity();
        if (act == null) {
            LoggerService.debug("VisitNpcActivityConf is null, uid:{}. actId:{}", userId, activityId);
            return 0;
        }
        UserVisitNpcActivity info = ActivityService.instance.getUserVisitNpcActivity(userId, act.getId());
        if (info == null) {
            LoggerService.debug("UserVisitNpcActivity is null, uid:{}. actId:{}", userId, activityId);
            return 1;
        }
        int remainNum = act.getMaxTimes() - info.getTodayTimes();
        return remainNum > 0 ? remainNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> list = new ArrayList<ActivityExhibitionItem>();
        for (VisitNpcActivityConf conf : activityList) {
            if (conf.getBase().isViewValid()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
                if (item != null)
                    list.add(item);
            }
        }
        return list;
    }

    protected void sendActivity(VisitNpcActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
              continue;
            }
            ActivityExhibitionItem item = activity.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void removeActivity(VisitNpcActivityConf removeConf) {
        VisitNpcService.instance.finishHalloweenActivity();
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getBase().getId());
        }
    }

    public VisitNpcActivityConf getCurrentActivity() {
        for (VisitNpcActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public List<Reward> visit(long activityId, int gid, int level) {
        List<Reward> list = Lists.newArrayList();

        VisitNpcActivityConf act = null;
        for (VisitNpcActivityConf temp : this.activityList) {
            if (temp.getId() == activityId) {
                act = temp;
                break;
            }
        }
        if (act == null) {
            act = getCurrentActivity();
        }
        if (act != null) {
            VisitNpcRewardConf rc = act.getRewardByLevel(level);
            if (rc != null) {
                list.addAll(rc.randoms());
            }
        }
        return list;
    }

}
