package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryBpAct;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryBpConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryBpActivityService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class FifthAnniversaryBpActivityManager extends CommonActivityManager {

    public static FifthAnniversaryBpActivityManager instance;

    public FifthAnniversaryBpActivityManager() { instance = this; }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.FifthAnniversaryBP;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new FifthAnniversaryBpConf();
    }

    public FifthAnniversaryBpConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (FifthAnniversaryBpConf) conf;
            }
        }
        return null;
    }

    public FifthAnniversaryBpConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (FifthAnniversaryBpConf) act;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItem(UserInfo user) {
        List<ActivityExhibitionItem> retList = Lists.newArrayList();
        FifthAnniversaryBpConf conf = getCurrentActConf();
        if (conf != null && conf.getBase().isVisible()) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= conf.getUnlockLevel()) {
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
        FifthAnniversaryBpConf conf = getCurrentActConf();
        if (conf != null && conf.getBase().isVisible()) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= conf.getUnlockLevel()) {
                UserFifthAnniversaryBpAct userAct = FifthAnniversaryBpActivityService.getInstance().getUserFifthAnniversaryBpAct(user.getId(), conf);
                int day = (int)((Time.nowLong() - conf.getBase().getBeginTime() * Time.Second) / Time.Day) + 1;
                if (day <= conf.getMaxRewardDay() && (day != userAct.getCurrentDay() || userAct.haveRewards())) {
                    tips.add(conf.id());
                    tips.add((long) GameEnums.TipShape.box.id());
                }
            }
        }
        return tips;
    }
}
