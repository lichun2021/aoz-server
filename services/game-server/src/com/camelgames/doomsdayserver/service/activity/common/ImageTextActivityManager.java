package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class ImageTextActivityManager extends ActivityManager {

    public static ImageTextActivityManager instance;

    public ImageTextActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<ImageTextActivityConf> activityList = new CopyOnWriteArrayList<ImageTextActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.ImageText;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ImageTextActivityConf conf = new ImageTextActivityConf(newConf);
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
        ImageTextActivityConf removeConf = null;
        for (ImageTextActivityConf conf : activityList) {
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
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (ImageTextActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(language);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(ImageTextActivityConf activity) {

    }

    protected void removeActivity(ImageTextActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public ImageTextActivityConf getActById(long activityId) {
        for (ImageTextActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

}
