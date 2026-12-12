package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;

import java.util.ArrayList;
import java.util.List;

public class WebPosterActivityManager extends ActivityManager {
    @Override
    public ActivityType getType() {
        return ActivityType.WebPoster;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return true;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<>();
    }
}
