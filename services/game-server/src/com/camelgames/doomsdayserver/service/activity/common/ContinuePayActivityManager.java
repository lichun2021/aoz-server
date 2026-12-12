package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinuePayActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ContinuePayService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class ContinuePayActivityManager extends ActivityManager {

    public static ContinuePayActivityManager instance;

    public ContinuePayActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<ContinuePayActivityConf> activityList = new CopyOnWriteArrayList<ContinuePayActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.ContinuePay;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ContinuePayActivityConf conf = new ContinuePayActivityConf(newConf);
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
        return isExist;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        ContinuePayActivityConf removeConf = null;
        for (ContinuePayActivityConf conf : activityList) {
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
        ContinuePayActivityConf curAct = ContinuePayActivityManager.instance.getActById(activityId);
        if (curAct == null) {
            LoggerService.debug("ContinuePayActivityConf is null , uid:{},actId:{}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        }
        List<UserContinuePayActivity> pays = ContinuePayService.instance.findContinuePayActs(userId, curAct.getId());
        for (UserContinuePayActivity pay : pays) {
            if (pay.isReward()) {
                continue;
            }
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        }
        return GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (ContinuePayActivityConf conf : this.getCurActs()) {
            ActivityExhibitionItem view = conf.getBase().toExhibitonItem(language);
            if (view != null) {
                list.add(view);
            }
        }
        return list;
    }

    protected void sendActivity(ContinuePayActivityConf activity) {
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

    protected void removeActivity(ContinuePayActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public List<ContinuePayActivityConf> getCurActs() {
        List<ContinuePayActivityConf> list = Lists.newArrayList();
        for (ContinuePayActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                list.add(conf);
        }
        return list;
    }

    public ContinuePayActivityConf getActById(long activityId) {
        for (ContinuePayActivityConf conf : activityList) {
            if (conf.getId() == activityId)
                return conf;
        }
        return null;
    }

//    @Override
//    public int getRemindActivityFlag(RemindTextConf remindTextConf) {
//        boolean hasStart = false;
//        boolean hasEnd = false;
//        int now = Time.nowInt();
//        if (this.getType().id() == remindTextConf.getActivityType()) {
//            for (ContinuePayActivityConf conf : activityList) {
//                if (conf.isStarted() && !conf.isFinished()) {
//                    if (now <= conf.getBase().getBeginTime() + remindTextConf.getStartMinute()) {
//                        hasStart = true;
//                    }
//                    if (conf.getBase().getEndTime() - remindTextConf.getEndMinute() <= now) {
//                        hasEnd = true;
//                    }
//                }
//            }
//        }
//        if (hasStart && hasEnd) {
//            return 3;
//        }
//        if (hasEnd) {
//            return 2;
//        }
//        if (hasStart) {
//            return 1;
//        }
//        return 0;
//    }

}
