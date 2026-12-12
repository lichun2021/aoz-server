package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentLotteryActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.google.common.collect.Lists;

import java.util.List;

public class WebPaymentLotteryActivityManager extends CommonActivityManager {

    public static WebPaymentLotteryActivityManager instance;

    public WebPaymentLotteryActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.WebPaymentLottery;
    }

    public WebPaymentLotteryActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (WebPaymentLotteryActivityConf) conf;
            }
        }
        return null;
    }

    public WebPaymentLotteryActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (WebPaymentLotteryActivityConf) act;
            }
        }
        return null;
    }

    @Override
    protected WebPaymentLotteryActivityConf createConf(ActivityBaseConf newConf) {
        return new WebPaymentLotteryActivityConf();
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
