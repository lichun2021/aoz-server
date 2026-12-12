package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.FestivalOrnamentActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;

public class FestivalOrnamentActivityManager extends CommonActivityManager {

    public static FestivalOrnamentActivityManager instance;
    
    public FestivalOrnamentActivityManager() {
        instance = this;
    }
    
    @Override
    public ActivityType getType() {
        return ActivityType.FestivalOrnament;
    }

    public CommonActivityConf getCurrentConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return conf;
            }
        }
        return null;
    }
    
    public boolean hasValidActivity() {
        CommonActivityConf conf = getCurrentConf();
        if (conf == null) {
            return false;
        }
        return conf.getBase().isValid();
    }
    
    public int getTheme() {
        CommonActivityConf conf = getCurrentConf();
        if (conf == null || !conf.getBase().isValid()) {
            return 0;
        }
        FestivalOrnamentActivityConf foConf = (FestivalOrnamentActivityConf) conf;
        return foConf.getTheme();
    }
    
    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }
}
