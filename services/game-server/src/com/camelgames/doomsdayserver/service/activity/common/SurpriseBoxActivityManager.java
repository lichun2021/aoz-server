package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivitySurpriseBoxState;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxActivityConf;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.FinishSurpriseBoxActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class SurpriseBoxActivityManager extends CommonActivityManager {

    public static SurpriseBoxActivityManager instance;

    public SurpriseBoxActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.SurpriseBox;
    }

    @Override
    protected SurpriseBoxActivityConf createConf(ActivityBaseConf newConf) {
        return new SurpriseBoxActivityConf();
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        ActivitySurpriseBoxState state = SurpriseBoxService.getInstance().getActivityState(conf.id());
        if (state == null) {
            state = new ActivitySurpriseBoxState();
            state.setActivityId(conf.id());
            SurpriseBoxService.getInstance().create(state);
        }
        if (!state.isSendMail()) {
            state.setStartTime(conf.getBase().getBeginTime());
            state.setEndTime(conf.getBase().getEndTime());
            SurpriseBoxService.getInstance().update(state);
            if (conf.getBase().isEnable() && Time.nowLong() - conf.getBase().getEndTime() * 1000L < 7L * 3600 * 24 * 1000) {//保险系统，已经结束7天以上的活动就不考虑相关邮件发送了
                long delay = Math.max(0, conf.getBase().getEndTime() * 1000L - Time.nowLong() + 1 * 60 * 1000L);
                ScheduleEventManager.instance.submit(new FinishSurpriseBoxActivityEvent(conf.id(), delay, null));
            }
        }
    }

    public SurpriseBoxActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (SurpriseBoxActivityConf) conf;
            }
        }
        return null;
    }

    public SurpriseBoxActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (SurpriseBoxActivityConf) act;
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
        SurpriseBoxActivityConf conf = getCurrentActConf();
        if (conf != null && conf.getBase().isVisible()) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= conf.getCityLevel()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    item.text1 = conf.getBase().getl10nText(conf.popPanelText, user.getLanguage());
                    item.text2 = conf.getBase().getl10nText(conf.outerLink, user.getLanguage());
                    retList.add(item);
                }
            }

        }
        return retList;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        SurpriseBoxActivityConf conf = getCurrentActConf();
        if (conf != null) {
            ItemInfo item = ItemService.instance.getItem(user.getId(), conf.getSubChestReward().getToken(), 0);
            if (SurpriseBoxService.getInstance().canReward(user.getId(), conf)) {
                tips.add(conf.id());
                tips.add((long)GameEnums.TipShape.box.id());
            } else if (tips.isEmpty() && item != null && item.getCount() > 0) {
                tips.add(conf.id());
                tips.add((long)GameEnums.TipShape.excPoint.id());
            }
        }
        return tips;
    }

}
