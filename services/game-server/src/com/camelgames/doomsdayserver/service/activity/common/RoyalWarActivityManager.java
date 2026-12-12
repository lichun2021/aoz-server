package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class RoyalWarActivityManager extends ActivityManager {
    public static RoyalWarActivityManager instance;

    public RoyalWarActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<RoyalWarActivityConf> activityList = new CopyOnWriteArrayList<>();


    @Override
    public ActivityType getType() {
        return ActivityType.RoyalWar;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        RoyalWarActivityConf conf = new RoyalWarActivityConf(newConf);
        boolean isExists = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExists = true;
                break;
            }
        }
        if (!isExists) {
            activityList.add(conf);
        }
        sendActivity(conf);
        return isExists;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        RoyalWarActivityConf removeConf = null;
        for (RoyalWarActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {

                removeConf = conf;
                activityList.remove(removeConf);
                removeActivity(removeConf);
                break;
            }
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return addActivityConf(newConf);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (RoyalWarActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    protected void sendActivity(RoyalWarActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = activity.toExhibitonItem(userId);
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void removeActivity(RoyalWarActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public RoyalWarActivityConf getCurActivityConf() {
        for (RoyalWarActivityConf conf : this.activityList) {
            if (conf.isStarted() && !conf.isFinished()) {
                return conf;
            }
        }
        return null;
    }

    public RoyalWarActivityConf getActById(long actId) {
        for (RoyalWarActivityConf conf : this.activityList) {
            if (conf.getId() == actId) {
                return conf;
            }
        }
        return null;
    }

    // 客户端处理完订单再调用createPaymentOrder接口时，可能活动已结束
    // 因此找处于活动期间或结束时间不超过1天的活动，把礼包的代币发给玩家
    // 新转盘代币没有时间限制，不影响下次活动使用
    public RoyalWarActivityConf getRecentConf() {
        RoyalWarActivityConf lastConf = null;
        long lastActivityId = 0;
        for (RoyalWarActivityConf conf : activityList) {
            if (!conf.getBase().isFinished() && conf.getBase().getId() > lastActivityId) { // isFinished方法会判断结束时间1天之内的活动
                lastConf = conf;
                lastActivityId = conf.getBase().getId();
            }
        }
        return lastConf;
    }

    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null) {
            return list;
        }
        RoyalWarActivityConf conf = this.getActById(war.getActivityId());
        if (conf == null) {
            return list;
        }
        long count = RoyalWarService.instance.getUserPayScoreRewardCount(user.getId(), war.getActivityId());
        if (count > 0) {
            list.add(conf.getBase().getId());
            list.add(count);
        }
        return list;
    }
}
