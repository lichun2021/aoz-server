package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.CommonPopPanelActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CommonPopPanelActivityService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.stream.Collectors;

public class CommonPopPanelActivityManager extends CommonActivityManager {

    public static CommonPopPanelActivityManager instance;

    public CommonPopPanelActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.CommonPopPanel;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new CommonPopPanelActivityConf();
    }

    public List<CommonPopPanelActivityConf> getCurrentConfs() {
        return activityList.stream()
                .filter(conf -> conf.getBase().isValid())
                .map(conf -> (CommonPopPanelActivityConf) conf)
                .collect(Collectors.toList());
    }

    public CommonPopPanelActivityConf getCurrentConf(int type) {
        return getCurrentConfs().stream()
                .filter(conf -> conf.getType().id() == type)
                .findFirst()
                .orElse(null);
    }

    public CommonPopPanelActivityConf getConf(long activityId) {
        return (CommonPopPanelActivityConf) activityConfMap.get(activityId);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItem(UserInfo user) {
        List<ActivityExhibitionItem> retList = Lists.newArrayList();
        for (CommonActivityConf conf : activityList) {
            CommonPopPanelActivityConf activityConf = (CommonPopPanelActivityConf) conf;
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible() && activityConf.isViewValid(user.getId())
                    && (activityConf.getType().equals(GameEnums.PanelType.City) || CommonPopPanelActivityService.instance.needPop(user.getId(), activityConf))) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    item.visibleHidden = activityConf.getHide();
                    item.panelType = activityConf.getType().id();
                    item.resType = activityConf.getResType();
                    if (!activityConf.getBaseRes1().isEmpty()) {
                        item.res1 = activityConf.getBaseRes1();
                    }
                    if (!activityConf.getBaseRes2().isEmpty()) {
                        item.res2 = activityConf.getBaseRes2();
                    }
                    if (!activityConf.getBaseRes3().isEmpty()) {
                        item.res3 = activityConf.getBaseRes3();
                    }
                    retList.add(item);
                }
            }
        }
        return retList;
    }
}
