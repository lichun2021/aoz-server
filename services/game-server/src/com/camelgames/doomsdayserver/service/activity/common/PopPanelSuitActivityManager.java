package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.PopPanelSuitActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class PopPanelSuitActivityManager extends CommonActivityManager {

    public static PopPanelSuitActivityManager instance;

    public PopPanelSuitActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.PopPanelSuit;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new PopPanelSuitActivityConf();
    }

    public PopPanelSuitActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (PopPanelSuitActivityConf) conf;
            }
        }
        return null;
    }

    public PopPanelSuitActivityConf getActConfById(long actId) {
        return (PopPanelSuitActivityConf) activityConfMap.get(actId);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItem(UserInfo user) {
        List<ActivityExhibitionItem> retList = Lists.newArrayList();
        for (CommonActivityConf conf : activityList) {
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible()) {
                PopPanelSuitActivityConf actConf = (PopPanelSuitActivityConf) conf;
                if (!actConf.isLevelValid(user.getId())) {
                    continue;
                }
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }
}
