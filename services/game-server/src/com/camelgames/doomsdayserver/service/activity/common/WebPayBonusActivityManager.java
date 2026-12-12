package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPayBonusActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;

import java.util.ArrayList;
import java.util.List;

public class WebPayBonusActivityManager extends CommonActivityManager {
    public static WebPayBonusActivityManager instance;

    public WebPayBonusActivityManager () {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.WebPayBonus;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new WebPayBonusActivityConf();
    }

    @Override
    public void checkStatus() {
        super.checkStatus();
    }

    public WebPayBonusActivityConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (WebPayBonusActivityConf) conf;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }
}
