package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommunityActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCommunityActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class CommunityActivityManager extends CommonActivityManager {

    public static CommunityActivityManager instance;

    public CommunityActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.Community;
    }

    @Override
    protected CommunityActivityConf createConf(ActivityBaseConf newConf) {
        return new CommunityActivityConf();
    }

    public CommunityActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (CommunityActivityConf) conf;
            }
        }
        return null;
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

    public List<ActivityExhibitionItem> getValidActivityExhibitionItem(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<>();
        try {
            CommunityActivityConf actConf = getCurrentActConf();
            if (actConf == null) {
                return retList;
            }
            // UserCommunityActivity userCommunityActivity = ActivityService.instance.getUserActivityByActivityId(UserCommunityActivity.class, user.getId(), actConf.id());
            // if (userCommunityActivity == null) {
            //     userCommunityActivity = new UserCommunityActivity();
            //     userCommunityActivity.setActivityId(actConf.id());
            //     userCommunityActivity.setUserId(user.getId());
            //     userCommunityActivity.setLastPopTime(0);
            //     ActivityService.instance.create(userCommunityActivity);
            // }
            if (actConf.getBase().isVisible()) {
                int actBeginTime = actConf.getBase().getBeginTime();
                int day = Time.getDaysToNow(actBeginTime);
                long now = Time.nowLong();
                if (day <= actConf.getPopTimes()) {
                    ActivityExhibitionItem item = createCommunityExhibitionItem(actConf, user.getLanguage());
                    // item.popup = !Time.isSameDay(userCommunityActivity.getLastPopTime(), now);
                    retList.add(item);
                }
            }
        } catch (Exception e) {
            LoggerService.error("user get community activity error. userId: " + user.getId());
        }
        return retList;
    }

    private ActivityExhibitionItem createCommunityExhibitionItem(CommunityActivityConf conf, GameEnums.GameLanguage language) {
        ActivityExhibitionItem item = new ActivityExhibitionItem();
        ActivityBaseConf baseConf = conf.getBase();
        String desc = baseConf.getDesc(language);
        String title = baseConf.getTitle(language);
        item.id = baseConf.getId();
        item.startTime = baseConf.getBeginTime();
        item.endTime = baseConf.getEndTime();
        item.visibleHidden = conf.getVisible();
        item.desc = desc;
        item.title = title;
        item.type = this.getType().id();
        item.text1 = baseConf.getContent(language);
        item.text2 = baseConf.getExtraText1(language);
        return item;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        CommunityActivityConf actConf = getCurrentActConf();
        if (actConf == null) {
            return tips;
        }
        UserCommunityActivity userCommunityActivity = ActivityService.instance.getUserActivityByActivityId(UserCommunityActivity.class, user.getId(), actConf.id());
        if (userCommunityActivity == null || !Time.isSameDay(userCommunityActivity.getRewardTime(), Time.nowLong())) {
            tips.add(actConf.id());
            tips.add(1L);
            return tips;
        }
        return tips;
    }
}
