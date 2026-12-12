package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.PopPanelActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * 弹板提示
 * 
 * 
 * @author liming
 * @date   2022-04-14 16:42
 */
public class PopPanelActivityManager extends CommonActivityManager {

    public static PopPanelActivityManager instance;
    
    public PopPanelActivityManager() {
        instance = this;
    }
    
    @Override
    public ActivityType getType() {
        return ActivityType.PopPanel;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new PopPanelActivityConf();
    }
    
    public PopPanelActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (PopPanelActivityConf) conf;
            }
        }
        return null;
    }

    public PopPanelActivityConf getActConfById(long actId) {
        return (PopPanelActivityConf) activityConfMap.get(actId);
    }
    
    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }
    
    public List<ActivityExhibitionItem> getValidActivityExhibitionItem(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (CommonActivityConf conf : activityList) {
            if (!(conf instanceof PopPanelActivityConf)) {
                continue;
            }
            PopPanelActivityConf actConf = (PopPanelActivityConf) conf;
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible() && actConf.isViewValid(user.getId())) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }

}
