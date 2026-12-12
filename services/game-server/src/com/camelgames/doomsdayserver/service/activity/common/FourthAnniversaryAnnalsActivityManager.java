package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryAnnalsConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class FourthAnniversaryAnnalsActivityManager extends CommonActivityManager{

    public static FourthAnniversaryAnnalsActivityManager instance;

    public FourthAnniversaryAnnalsActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.FourthAnniversaryAnnals;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new FourthAnniversaryAnnalsConf();
    }

    public FourthAnniversaryAnnalsConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (FourthAnniversaryAnnalsConf) conf;
            }
        }
        return null;
    }

    public FourthAnniversaryAnnalsConf getActConfById(long actId) {
        return (FourthAnniversaryAnnalsConf) activityConfMap.get(actId);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<>();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return retList;
        }
        for (CommonActivityConf conf : activityList) {
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }
}
