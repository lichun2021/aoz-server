package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.MainCityBPActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class MainCityBPActivityManager extends CommonActivityManager {

    public static MainCityBPActivityManager instance;

    public MainCityBPActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.MainCityBP;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new MainCityBPActivityConf();
    }

    @Override
    public void checkStatus() {
        super.checkStatus();
    }

    public MainCityBPActivityConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (MainCityBPActivityConf) conf;
            }
        }
        return null;
    }

    public MainCityBPActivityConf getActivityConf(long activityId) {
        if (!activityConfMap.containsKey(activityId)) {
            return null;
        }
        return (MainCityBPActivityConf) activityConfMap.get(activityId);
    }

    public MainCityBPActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (MainCityBPActivityConf) act;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = new ArrayList<>();
        MainCityBPActivityConf conf = this.getCurrentActivityConf();
        if (conf == null) {
            return list;
        }
        UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(userId);
        if (info == null || Time.nowLong() >= info.getEnterTime() + conf.getDuration() * Time.Day) {
            return list;
        }
        ActivityExhibitionItem item = conf.toExhibitonItem(userId);
        if (item != null) {
            list.add(item);
        }
        return list;
    }

    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList();
        MainCityBPActivityConf conf = this.getCurrentActivityConf();
        if (conf == null) {
            return list;
        }
        UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(user.getId());
        if (info == null || Time.nowLong() >= info.getEnterTime() + conf.getDuration() * Time.Day) {
            return list;
        }
        long count = 0;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        if (wu.getCityLevel() + 1 > info.getNormalRewardLevel() && info.getNormalRewardLevel() + 1 < conf.getRewards().size()) {
            count++;
        }
        if (info.isPaid() && wu.getCityLevel() + 1 > info.getPaidRewardLevel()
                && info.getPaidRewardLevel() + 1 < conf.getRewards().size()) {
            count++;
        }
        if (count > 0) {
            list.add(conf.getBase().getId());
            list.add(count);
        }
        return list;
    }

}
