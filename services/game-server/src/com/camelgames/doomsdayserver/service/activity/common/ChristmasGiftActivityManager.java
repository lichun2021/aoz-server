package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.ChristmasGiftActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChristmasGiftActivityManager extends ActivityManager {

    public static ChristmasGiftActivityManager instance;

    public ChristmasGiftActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<ChristmasGiftActivityConf> activityList = new CopyOnWriteArrayList<ChristmasGiftActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.ChristmasGift;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ChristmasGiftActivityConf conf = new ChristmasGiftActivityConf(newConf);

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
        ChristmasGiftActivityConf removeConf = null;
        for (ChristmasGiftActivityConf conf : activityList) {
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
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        ChristmasGiftActivityConf conf = getCurrentActivity();
        List<ActivityExhibitionItem> items = Lists.newArrayList();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return items;
        }
        if (conf != null) {
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
            item.christmasGiftInterval = (int) (conf.getRefreshIntervalInMills() / Time.Minute);
            item.actTheme = conf.getActTheme();
            item.actType = conf.getActType().id();
            items.add(item);
        }
        return items;
    }
    
    protected void sendActivity(ChristmasGiftActivityConf activity) {
        if (activity.getBase().isFinished() || !activity.getBase().isVisible()) {
            return;
        }

        //TODO: 活动上线的时候是否需要给所有人发圣诞老人到了的消息，还是让玩家自己登录去看？
    }

    public ChristmasGiftActivityConf getCurrentActivity() {
        for (ChristmasGiftActivityConf conf : activityList) {
            if (conf.getBase().isValid())
                return conf;
        }
        return null;
    }

    protected void removeActivity(ChristmasGiftActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            //TODO: 下线的时候，是否要给所有人发消息，把圣诞老人去掉？
        }
    }

    public ChristmasGiftActivityConf getActivity(long activityId) {
        for (ChristmasGiftActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }
}
