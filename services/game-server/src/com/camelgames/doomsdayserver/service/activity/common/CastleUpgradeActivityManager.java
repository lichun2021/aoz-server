package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CastleLevelActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCastleUpgradeActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CastleUpgradeActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CastleUpgradeActivityManager extends ActivityManager {

    public static CastleUpgradeActivityManager instance;

    public CastleUpgradeActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<CastleLevelActivityConf> activityList = new CopyOnWriteArrayList<CastleLevelActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.CastleUpgrade;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        CastleLevelActivityConf conf = new CastleLevelActivityConf(newConf);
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
        CastleLevelActivityConf removeConf = null;
        for (CastleLevelActivityConf conf : activityList) {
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
        CastleLevelActivityConf curAct = CastleUpgradeActivityManager.instance.getCurrentActivity();
        if (curAct == null) {
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        long serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (serverOpenTime == 0) {
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        if (serverOpenTime + curAct.getOpenServerTimeOffset() <= Time.nowLong()) {
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.getCreateTime() * Time.Second < Time.nowLong() - curAct.getCreateTimeOffset()) {
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }

        int allNum = 0;
        int getedNum = 0;
        for (CastleLevelActivityConf.CastleRewardConf conf : curAct.getCastleMap().values()) {
            UserCastleUpgradeActivity info = CastleUpgradeActivityService.instance.findInfo(user.getId(), curAct.getId(), conf.getLevel());
            if (info == null || info.getRewardTime() == 0) {
                allNum += 1;
            } else {
                allNum += 1;
                getedNum += 1;
            }
        }
        int leftProcess = allNum - getedNum;
        return leftProcess > 0 ? leftProcess : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        CastleLevelActivityConf conf = this.getCurrentActivity();
        if (conf != null) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(CastleLevelActivityConf activity) {

    }

    protected void removeActivity(CastleLevelActivityConf activity) {

    }

    public CastleLevelActivityConf getCurrentActivity() {
        for (CastleLevelActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public CastleLevelActivityConf getActById(long activityId) {
        for (CastleLevelActivityConf conf : activityList) {
            if (conf.getId() == activityId)
                return conf;
        }
        return null;
    }

}
