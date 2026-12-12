package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroAct;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CollectHeroActivityService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class CollectHeroActivityManager extends CommonActivityManager {

    public static CollectHeroActivityManager instance;

    public CollectHeroActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.CollectHero;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new CollectHeroActivityConf();
    }

    public List<CommonActivityConf> allActivity() {
        return activityList;
    }

    public CollectHeroActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (CollectHeroActivityConf) conf;
            }
        }
        return null;
    }

    public CollectHeroActivityConf getCurrentActConfSafely(long now) {
        CollectHeroActivityConf actConf = getCurrentActConf();
        if (actConf == null) {
            return null;
        }
        if (now >= actConf.getBase().getEndTime() * 1000L - actConf.getDurationDay() * Time.Day) {
            // 提前7天结束创建活动数据
            return null;
        }
        return actConf;
    }

    public CollectHeroActivityConf getCurrentActConf(long userId) {
        CollectHeroActivityConf conf = getCurrentActConf();
        if (conf != null && conf.isViewValid(userId)) {
            return conf;
        }
        return null;
    }

    public CollectHeroActivityConf getActConfById(long actId) {
        return (CollectHeroActivityConf) activityConfMap.get(actId);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<>();
        CollectHeroActivityConf actConf = getCurrentActConf();
        if (actConf == null) {
            return retList;
        }
        UserCollectHeroAct currentUserAct = CollectHeroActivityService.instance.getCurrentUserAct(user.getId(), Time.nowInt());
        if (currentUserAct == null) {
            return retList;
        }
        if (actConf.getBase().isVisible() && actConf.isViewValid(user.getId())) {
            ActivityExhibitionItem item = actConf.getBase().toExhibitonItem(user.getLanguage());
            if (item != null) {
                item.endTime = currentUserAct.getEndTime();
                retList.add(item);
            }
        }
        return retList;
    }
}
