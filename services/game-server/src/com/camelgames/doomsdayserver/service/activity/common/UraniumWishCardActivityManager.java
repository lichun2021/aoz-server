package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserUraniumWishCard;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.CheckUraniumWishCardActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UraniumWishCardActivityManager extends CommonActivityManager {

    public static UraniumWishCardActivityManager instance;

    public UraniumWishCardActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.UraniumWishCard;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new UraniumWishCardActivityConf();
    }

    public UraniumWishCardActivityConf getCurrentConf() {
        return activityList.stream()
                .filter(conf -> conf.getBase().isValid())
                .findFirst()
                .map(conf -> (UraniumWishCardActivityConf) conf)
                .orElse(null);
    }

    public List<UraniumWishCardActivityConf> getConfs() {
        return activityList.stream()
                .filter(conf -> conf.getBase().isEnable())
                .map(conf -> (UraniumWishCardActivityConf) conf)
                .collect(Collectors.toList());
    }
    
    public UraniumWishCardActivityConf getConfById(long activityId) {
        return (UraniumWishCardActivityConf) activityConfMap.get(activityId);
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        ActivityState status = ActivityService.instance.getActivityStatus(conf.id());
        if (status != null && status.isFinished()) {
            return;
        }
        long delay = Math.max(0L, conf.getBase().getEndTime() * Time.Second + 5 * Time.Minute - Time.nowLong());
        ScheduleEventManager.instance.submit(new CheckUraniumWishCardActivityEvent(conf.id(), delay));
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId, GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<>();
        UraniumWishCardActivityConf actConf = getCurrentConf();
        if (actConf == null) {
            return retList;
        }
        if (actConf.getBase().isVisible() && actConf.isLevelValid(userId)) {
            ActivityExhibitionItem item = actConf.getBase().toExhibitonItem(language);
            if (item != null) {
                // UserUraniumWishCard userCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(userId, actConf.id());
                // if (userCard != null && !userCard.isMail() && userCard.getEndTime() > 0L) {
                //     item.endTime = (int) (userCard.getEndTime() / Time.Second);
                // } else if (actConf.isDayValid()) {
                //     if (userCard != null && userCard.getEndTime() > 0L && userCard.getEndTime() < Time.nowLong()) {
                //         // 退单用户不展示活动
                //         return retList;
                //     } else {
                //         item.endTime = (int) (actConf.endTime() / Time.Second);
                //     }
                // } else {
                //     return retList;
                // }
                retList.add(item);
            }
        }
        return retList;
    }

    public void updateActEndTime(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            LoggerService.debug("user {} update UraniumWishCardActivity end time failed.", userId);
            return;
        }
        List<ActivityExhibitionItem> exhibitionItems = getValidActivityExhibitionItems(user.getId(), user.getLanguage());
        for (ActivityExhibitionItem item : exhibitionItems) {
            CommonResponse.addUpdateView(userId, item);
        }
    }
}
