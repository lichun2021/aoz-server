package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class SlaughterCarnivalActivityManager extends ActivityManager {

    public static SlaughterCarnivalActivityManager instance;

    public SlaughterCarnivalActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<SlaughterCarnivalActivityConf> activityList = new CopyOnWriteArrayList<SlaughterCarnivalActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.SlaughterCarnival;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SlaughterCarnivalActivityConf conf = new SlaughterCarnivalActivityConf(newConf);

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

        SlaughterCarnivalActivityService.instance.checkActivityConf(conf);
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        SlaughterCarnivalActivityConf removeConf = null;
        for (SlaughterCarnivalActivityConf conf : activityList) {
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

    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (SlaughterCarnivalActivityConf conf : activityList) {
            if (conf.getBase().isViewValid()) {
                ActivityExhibitionItem item = createExhibitionItem(conf, user);
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }

    private ActivityExhibitionItem createExhibitionItem(SlaughterCarnivalActivityConf conf, UserInfo user) {
        ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
        if (item != null) {
            UserSlaughterCarnivalActivity userSlaughter = SlaughterCarnivalActivityService.instance.findUserSlaughterInfo(user.getId(), conf.getId());
            if (userSlaughter.needHint()) {
                item.actHint = 1;
            }
        }
        return item;
    }

    protected void sendActivity(SlaughterCarnivalActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible()) {
            return;
        }

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            sendActivity(activity, user);
        }
    }

    public void sendActivity(SlaughterCarnivalActivityConf conf, UserInfo user) {
        ActivityExhibitionItem item = createExhibitionItem(conf, user);
        if (item != null) {
            CommonResponse.addUpdateView(user.getId(), item);
        }
    }

    public SlaughterCarnivalActivityConf getCurrentActivity() {
        for (SlaughterCarnivalActivityConf conf : activityList) {
            if (conf.isValid())
                return conf;
        }
        return null;
    }

    protected void removeActivity(SlaughterCarnivalActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public SlaughterCarnivalActivityConf getActivity(long activityId) {
        for (SlaughterCarnivalActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }
}
