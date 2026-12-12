package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.CheckHeroLotteryActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class HeroLotteryActivityManager extends CommonActivityManager {

    public static HeroLotteryActivityManager instance;

    public HeroLotteryActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.HeroLottery;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new HeroLotteryActivityConf();
    }

    public HeroLotteryActivityConf getCurrentConf() {
        return activityList.stream()
                .filter(conf -> conf.getBase().isValid())
                .findFirst()
                .map(conf -> (HeroLotteryActivityConf) conf)
                .orElse(null);
    }

    public HeroLotteryActivityConf getConfById(long activityId) {
        return (HeroLotteryActivityConf) activityConfMap.get(activityId);
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        long delay = Math.max(0L, conf.getBase().getEndTime() * Time.Second + 5 * Time.Minute - Time.nowLong());
        ScheduleEventManager.instance.submit(new CheckHeroLotteryActivityEvent(conf.id(), delay));
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<>();
        HeroLotteryActivityConf actConf = getCurrentConf();
        if (actConf == null) {
            return retList;
        }
        if (actConf.getBase().isVisible() && actConf.isLevelValid(user.getId())) {
            ActivityExhibitionItem item = actConf.getBase().toExhibitonItem(user.getLanguage());
            if (item != null) {
                item.showIcon = actConf.getShowIcon();
                retList.add(item);
            }
        }
        return retList;
    }
}
