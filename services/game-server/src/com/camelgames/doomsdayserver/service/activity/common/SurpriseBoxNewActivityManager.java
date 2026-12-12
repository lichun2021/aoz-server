package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxNewActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SendSurpriseBoxNewActivityMailEvent;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.SurpriseBoxNewService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class SurpriseBoxNewActivityManager extends CommonActivityManager {

    public static SurpriseBoxNewActivityManager instance;

    public SurpriseBoxNewActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.SurpriseBoxNew;
    }

    @Override
    protected SurpriseBoxNewActivityConf createConf(ActivityBaseConf newConf) {
        return new SurpriseBoxNewActivityConf();
    }

    public SurpriseBoxNewActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (SurpriseBoxNewActivityConf) conf;
            }
        }
        return null;
    }

    public SurpriseBoxNewActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (SurpriseBoxNewActivityConf) act;
            }
        }
        return null;
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        SendSurpriseBoxNewActivityMailEvent event = new SendSurpriseBoxNewActivityMailEvent(Time.Minute, conf.getBase().getId(), -1);
        if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
            ScheduleEventManager.instance.submit(event);
        }
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItem(UserInfo user) {
        List<ActivityExhibitionItem> retList = Lists.newArrayList();
        SurpriseBoxNewActivityConf conf = getCurrentActConf();
        if (conf != null && conf.getBase().isVisible()) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= conf.getCityLevel()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    retList.add(item);
                }
            }

        }
        return retList;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        SurpriseBoxNewActivityConf conf = getCurrentActConf();
        if (conf != null) {
            if (SurpriseBoxNewService.getInstance().canReward(user.getId(), conf)) {
                tips.add(conf.id());
                tips.add((long)GameEnums.TipShape.box.id());
            }
        }
        return tips;
    }
}
