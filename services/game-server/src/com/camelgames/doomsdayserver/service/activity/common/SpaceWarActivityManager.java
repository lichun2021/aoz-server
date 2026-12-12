package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SpaceWarActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class SpaceWarActivityManager extends ActivityManager {

    public static SpaceWarActivityManager instance;

    public SpaceWarActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<SpaceWarActivityConf> activityList = new CopyOnWriteArrayList<SpaceWarActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.STWar;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SpaceWarActivityConf conf = new SpaceWarActivityConf(newConf);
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
        SpaceWarActivityConf removeConf = null;
        for (SpaceWarActivityConf conf : activityList) {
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
        List<ActivityExhibitionItem> list = new ArrayList<ActivityExhibitionItem>();
        for (SpaceWarActivityConf conf : activityList) {
            if (conf.isStarted()) {
                ActivityExhibitionItem item = conf.toExhibitonItem(language);
                if (item != null) {
                    list.add(item);
                    break;
                }
            }
        }
        return list;
    }

    public void updateAct() {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            List<ActivityExhibitionItem> items = getValidActivityExhibitionItems(wu.getLanguage());
            for (ActivityExhibitionItem item : items) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

}
