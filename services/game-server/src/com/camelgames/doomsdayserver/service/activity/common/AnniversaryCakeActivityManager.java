package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AnniversaryCakeActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AnniversaryCakeActivityConf.AnniversaryCakeTask;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAnniCakeActInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AnniversaryCakeActivityManager extends CommonActivityManager {
    public static AnniversaryCakeActivityManager instance;
    public AnniversaryCakeActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.AnniversaryCake;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new AnniversaryCakeActivityConf();
    }

    public AnniversaryCakeActivityConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (AnniversaryCakeActivityConf) conf;
            }
        }
        return null;
    }

    public AnniversaryCakeActivityConf getActivityConf(long activityId) {
        if (!activityConfMap.containsKey(activityId)) {
            return null;
        }
        return (AnniversaryCakeActivityConf) activityConfMap.get(activityId);
    }

    public AnniversaryCakeActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (AnniversaryCakeActivityConf) act;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = new ArrayList<>();
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return list;
        }
        AnniversaryCakeActivityConf conf = this.getCurrentActivityConf();
        if (conf != null) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return list;
        }
        AnniversaryCakeActivityConf conf = this.getCurrentActivityConf();
        if (conf == null) {
            return list;
        }
        UserAnniCakeActInfo cakeInfo = ActivityService.instance.getUserActivityByActivityId(UserAnniCakeActInfo.class, user.getId(), conf.getBase().getId());
        if (cakeInfo == null) {
            return list;
        }
        long tips = 0;
        Map<Integer, Integer> tasks = cakeInfo.getTasks();
        Map<Integer, Integer> status = cakeInfo.getStatus();
        List<AnniversaryCakeTask> taskConfs = conf.getTasks();
        for (AnniversaryCakeTask taskConf : taskConfs) {
            int count = tasks.getOrDefault(taskConf.getId(), 0);
            int ts = status.getOrDefault(taskConf.getId(), 0);
            if (count >= taskConf.getTarget() && ts == 0) {
                tips++;
            }
        }
        tips += cakeInfo.getCount();
        if (tips > 0) {
            list.add(conf.getBase().getId());
            list.add(tips);
        }
        return list;
    }
}
