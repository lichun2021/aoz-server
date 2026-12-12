package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentPackActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.google.common.collect.Lists;

import java.util.List;

public class WebPaymentPackActivityManager extends CommonActivityManager {

    public static WebPaymentPackActivityManager instance;

    public WebPaymentPackActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.WebPaymentPack;
    }

    public WebPaymentPackActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (WebPaymentPackActivityConf) conf;
            }
        }
        return null;
    }

    public WebPaymentPackActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (WebPaymentPackActivityConf) act;
            }
        }
        return null;
    }

    @Override
    protected WebPaymentPackActivityConf createConf(ActivityBaseConf newConf) {
        return new WebPaymentPackActivityConf();
    }

    @Override
    protected void syncCreateActivityExhibition(CommonActivityConf conf) {
    }

    @Override
    protected void syncUpdateActivityExhibition(CommonActivityConf conf) {
    }

    @Override
    protected void syncDeleteActivityExhibition(CommonActivityConf conf) {
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }
}
