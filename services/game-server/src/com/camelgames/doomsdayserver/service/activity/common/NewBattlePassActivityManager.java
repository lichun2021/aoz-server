package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewBattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NewBattlePassActivityManager extends ActivityManager {

    public static NewBattlePassActivityManager instance;

    public NewBattlePassActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<NewBattlePassActivityConf> activityList = new CopyOnWriteArrayList<NewBattlePassActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.NewBattlePass;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        NewBattlePassActivityConf conf = new NewBattlePassActivityConf(newConf);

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
        NewBattlePassActivityConf removeConf = null;
        for (NewBattlePassActivityConf conf : activityList) {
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

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        NewBattlePassActivityConf conf = this.getCurrentActivity(user.getCreateTime());
        if (conf != null) {
            UserNewBattlePassActivity userBattlePass = NewBattlePassService.instance.findUserNewBattlePass(user.getId(), conf.getId());
            if (userBattlePass != null) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    item.startTime = user.getCreateTime();
                    item.endTime = item.startTime + conf.getValidDay() * Time.Day / Time.Second;
                    retList.add(item);
                }
            }
        }
        return retList;
    }

    private ActivityExhibitionItem createExhibitionItem(NewBattlePassActivityConf conf, UserInfo user) {
        ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
        return item;
    }

    protected void sendActivity(NewBattlePassActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible()) {
            return;
        }

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            sendActivity(activity, user);
        }
    }

    public void sendActivity(NewBattlePassActivityConf conf, UserInfo user) {
        ActivityExhibitionItem item = createExhibitionItem(conf, user);
        if (item != null) {
            CommonResponse.addUpdateView(user.getId(), item);
        }
    }

    protected void removeActivity(NewBattlePassActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public NewBattlePassActivityConf getActivity(long activityId) {
        for (NewBattlePassActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }
    /**
     * 
     * @param createTime
     * @return 开服之内time1可见，玩家再开服time1之内创建角色触发，从此刻持续time2.
     */
    public NewBattlePassActivityConf getCurrentActivity(int createTime) {
        for (NewBattlePassActivityConf act : activityList) {
            if (act.isValid()) {
                if (createTime > (ActivityConfManager.instance.getServerLoopOpenTime() + act.getEndDisplayDay() * 24 * 3600L)) {
                    continue;
                }
                if (Time.nowInt() < (createTime + act.getValidDay() * 24 * 3600L)) {
                    return act;
                }
            }
        }
        return null;
    }
}
