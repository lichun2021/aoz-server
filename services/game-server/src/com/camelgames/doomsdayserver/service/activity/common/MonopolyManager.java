package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserMonopolyActInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.schedule.MonopolyActivitySettleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MonopolyService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MonopolyManager extends CommonActivityManager implements ActivityItemInterface {
    @Override
    public ActivityType getType() {
        return ActivityType.Monopoly;
    }

    public static MonopolyManager instance;

    public MonopolyManager() {
        instance = this;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new MonopolyConf();
    }

    @Override
    public void checkStatus() {
        super.checkStatus();
    }

    public MonopolyConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (MonopolyConf) conf;
            }
        }
        return null;
    }

    public MonopolyConf getActivityConf(long activityId) {
        if (!activityConfMap.containsKey(activityId)) {
            return null;
        }
        return (MonopolyConf) activityConfMap.get(activityId);
    }

    public MonopolyConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (MonopolyConf) act;
            }
        }
        return null;
    }


    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        long endTime = conf.getBase().getEndTime() * Time.Second;
        long delay = Math.max(0, endTime - Time.nowLong());
        LoggerService.debug("MonopolyManager onAddOrUpdateConf endTime {} delay {}", endTime, delay);
        ScheduleEventManager.instance.submit(new MonopolyActivitySettleEvent(conf.getBase().getId(), delay));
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
        MonopolyConf conf = getCurrentActivityConf();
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
        MonopolyConf conf = this.getCurrentActivityConf();
        if (conf == null) {
            return list;
        }
        long count = MonopolyService.instance.getStageRewardCount(user.getId(), conf);
        count += ItemService.instance.getItemCount(user.getId(), GlobalType.monopolyNormalDice.id(), 0);
        count += ItemService.instance.getItemCount(user.getId(), GlobalType.monopolySeniorDice.id(), 0);
        count += MonopolyService.instance.getUnFinishTaskCount(user.getId(), conf);
        if (count > 0) {
            list.add(conf.getBase().getId());
            list.add(count);
        }
        return list;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        if (!GlobalType.isMonopolyDiceItem(itemGid)) {
            return false;
        }
        MonopolyConf conf = this.getCurrentActivityConf();
        if (conf == null) {
            return true;
        }
        return Time.nowLong() >= conf.getBase().getEndTime() * Time.Second;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isMonopolyDiceItem(gid)) {
            return ViewItemExtra.of(ItemViewType.unknownItem);
        }
        MonopolyConf conf = this.getCurrentActivityConf();
        if (conf == null) {
            return ViewItemExtra.of(ItemViewType.Monopoly);
        } else {
            return ViewItemExtra.of(ItemViewType.Monopoly, conf.getBase().getId(), conf.getBase().getEndTime());
        }
    }

    public List<Long> getNewTips(long userId) {
        List<Long> ret = Lists.newArrayList();
        MonopolyConf conf = getCurrentActivityConf();
        if (conf != null && conf.isShowNewTip()) {
            UserMonopolyActInfo userAct = MonopolyService.instance.getOrCreateActInfo(userId, conf.id());
            Set<Integer> subSet = GameUtility.computeSetSubtraction(conf.getNewTipsSet(), userAct.getFinishNewTips());
            if (!subSet.isEmpty()) {
                ret.add(conf.id());
                ret.add((long)subSet.size());
            }
        }
        return ret;
    }
}
