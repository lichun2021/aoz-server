package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.DigTreasureActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.tools.Time;
import com.google.api.client.util.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DigTreasureActivityManager extends CommonActivityManager implements ActivityItemInterface {

    public static DigTreasureActivityManager instance;

    public DigTreasureActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.DigTreasure;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return  new DigTreasureActivityConf();
    }

    public DigTreasureActivityConf getCurrentActivityConf() {
        Optional<CommonActivityConf> confOpt = activityList.stream().filter(conf -> conf.getBase().isValid()).findFirst();
        return confOpt.isPresent() ? (DigTreasureActivityConf) confOpt.get() : null;
    }

    public DigTreasureActivityConf getActivityConf(long activityId) {
        if (!activityConfMap.containsKey(activityId)) {
            return null;
        }
        return (DigTreasureActivityConf) activityConfMap.get(activityId);
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = new ArrayList<>();
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return list;
        }
        DigTreasureActivityConf conf = getCurrentActivityConf();
        if (conf != null) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        if (!GlobalType.isDigTreasureShovel(itemGid)) {
            return false;
        }
        DigTreasureActivityConf conf = getCurrentActivityConf();
        if (conf == null) {
            return true;
        }
        return Time.nowLong() >= conf.getBase().getEndTime() * Time.Second;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isDigTreasureShovel(gid)) {
            return ViewItemExtra.of(ItemViewType.unknownItem);
        }
        DigTreasureActivityConf conf = getCurrentActivityConf();
        return getCurrentActivityConf() == null ?
                ViewItemExtra.of(ItemViewType.DigTreasure) :
                ViewItemExtra.of(ItemViewType.DigTreasure, conf.id(), conf.getBase().getEndTime());
    }

    public List<Long> getTips(UserInfo user) {
        return Lists.newArrayList();
    }
}
