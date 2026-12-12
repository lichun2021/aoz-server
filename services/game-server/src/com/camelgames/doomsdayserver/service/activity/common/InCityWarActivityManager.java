package com.camelgames.doomsdayserver.service.activity.common;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.GameEnums.TipShape;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarActivity;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.InCityWarActivityLevelRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.schedule.CheckInCityWarLevelRewardEvent;
import com.camelgames.doomsdayserver.schedule.CheckInCitywarActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.InCityWarActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class InCityWarActivityManager extends CommonActivityManager implements ActivityItemInterface {

    public static InCityWarActivityManager instance;
    public static final int QUERY_PANEL_RANK_COUNT = 10; //查询界面显示当前活动的排名数量
    public static final int CURRENT_ACTIVITY_CACHE_RANK_COUNT = 100; //当前活动排名列表显示的数量
    public static final int HISTORY_ACTIVITY_CACHE_RANK_COUNT = 10; //历史活动排名列表显示的数量
    public static final int USER_BUY_MAX_COUNT = 8;//玩家可以购买的最大次数

    public InCityWarActivityManager() {
        instance = this;
    }

    private boolean isInit = false;
    private LocalDateTime tickStartDateTime;

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new InCityWarActivityConf();
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        long now = Time.nowLong();
        if (conf.getBase().getEndTime() * Time.Second + 3 * Time.Day > now) {
            long delay = Math.max(0, conf.getBase().getBeginTime() * Time.Second - now) + 1 * Time.Minute;
            ScheduleEventManager.instance.submit(new CheckInCitywarActivityEvent(conf.getBase().getId(), delay));
        }
        if (conf instanceof InCityWarActivityConf) {
            InCityWarActivityConf inCityWarActivityConf = (InCityWarActivityConf) conf;
            if (!inCityWarActivityConf.getLevelRewardConfs().isEmpty()) {
                long delay = Math.max(0, conf.getBase().getEndTime() * Time.Second - now) + Time.Minute;
                ScheduleEventManager.instance.submit(new CheckInCityWarLevelRewardEvent(conf.id(), delay));
            }
        }
    }

    public InCityWarActivityConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (InCityWarActivityConf) conf;
            }
        }
        return null;
    }

    public InCityWarActivityConf getActivity(long activityId) {
        return (InCityWarActivityConf) activityConfMap.get(activityId);
    }

    @Override
    public ActivityType getType() {
        return ActivityType.InCityWar;
    }

    @Override
    public void checkStatus() {
        super.checkStatus();
        final InCityWarActivityConf conf = getCurrentActivityConf();

        if (conf != null) {
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    InCityWarActivityService.instance.refreshGlobalScoreRankCache(conf.getBase().getId(), conf.getGroupId());
                }
            });
            if (!isInit) {
                int hour = LocalDateTime.now().getHour();
                //保证半点发送ticker，可能会在29
                LocalTime startTime = LocalTime.of(hour, 29);
                LocalDateTime beginTime = LocalDateTime.of(LocalDate.now(), startTime);

                if (beginTime.isAfter(LocalDateTime.now())) {
                    tickStartDateTime = beginTime.minusHours(1);
                } else {
                    tickStartDateTime = beginTime;
                }

                isInit = true;
            }
            LocalDateTime nowLocalTime = LocalDateTime.now();
            LoggerService.debug("incitywar ticker, tickStartDateTime:{}, duration = {}", tickStartDateTime,
                    Duration.between(tickStartDateTime, nowLocalTime).getSeconds());
            if (Duration.between(tickStartDateTime, nowLocalTime).getSeconds() >= 3600) {
                LoggerService.debug("Begin send incitywar ticker, now:{}", nowLocalTime);
                InCityWarActivityService.instance.broadcast(conf.getBase().getId());
                tickStartDateTime = tickStartDateTime.plusHours(1);
            }
        }


    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(userId, activityId, false);
        if (userActivity == null) {
            return GlobalConf.instance.getInCityWarActivityFreeCount();
        } else {
            int remainNum = InCityWarActivityService.instance.getRemainFightCount(userActivity);
            return remainNum > 0 ? remainNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
        }
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        if (itemGid != GlobalType.itemInCityWarActivityItem1.id()) {
            return false;
        }
        return this.getCurrentActivityConf() == null;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (gid != GlobalType.itemInCityWarActivityItem1.id()) {
            return ViewItemExtra.of(ItemViewType.unknownItem);
        }
        InCityWarActivityConf conf = this.getCurrentActivityConf();
        if (conf==null){
            return ViewItemExtra.of(ItemViewType.InCityWar);
        } else {
            return ViewItemExtra.of(ItemViewType.InCityWar, conf.getBase().getId(), conf.getBase().getEndTime());
        }
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        InCityWarActivityConf conf = this.getCurrentActivityConf();
        if (conf != null) {
            ActivityExhibitionItem item = conf.toExhibitonItem(user.getId());
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }
    
    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        InCityWarActivityConf actConf = getCurrentActivityConf();
        if (actConf == null) {
            return tips;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (worldUser.getCityLevel() < actConf.getUserMinCityLevel()) {
            return tips;
        }
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), actConf.id(), true);
        for (InCityWarActivityLevelRewardConf levelRewardConf : actConf.getLevelRewardConfs()) {
            if (!userActivity.hasLevelReward(levelRewardConf.getLevel()) && userActivity.getWeaponLevel() + 1 >= levelRewardConf.getLevel()) {
                tips.add(actConf.id());
                tips.add((long) TipShape.box.id());
                break;
            }
        }
        return tips;
    }

}
