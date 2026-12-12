package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.google.common.collect.Lists;

public class ValleyWarActivityManager extends ActivityManager {
    public static ValleyWarActivityManager instance;

    public ValleyWarActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<ValleyWarActivityConf> activityList = new CopyOnWriteArrayList<ValleyWarActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.ValleyWar;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ValleyWarActivityConf conf = new ValleyWarActivityConf(newConf);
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
        return isExists;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        ValleyWarActivityConf removeConf = null;
        for (ValleyWarActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
                break;
            }
        }
        return true;
    }
    
 // 客户端处理完订单再调用createPaymentOrder接口时，可能活动已结束
    // 因此找处于活动期间或结束时间不超过1天的活动，把礼包的代币发给玩家
    // 新转盘代币没有时间限制，不影响下次活动使用
    public ValleyWarActivityConf getRecentConf() {
        ValleyWarActivityConf lastConf = null;
        long lastActivityId = 0;
        for (ValleyWarActivityConf conf : activityList) {
            if (!conf.getBase().isFinished() && conf.getBase().getId() > lastActivityId) { // isFinished方法会判断结束时间1天之内的活动
                lastConf = conf;
                lastActivityId = conf.getBase().getId();
            }
        }
        return lastConf;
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
        for (ValleyWarActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    public ValleyWarActivityConf getActById(long actId) {
        for (ValleyWarActivityConf act : this.activityList) {
            if (act.getId() == actId) {
                return act;
            }
        }
        return null;
    }

    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList();
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return list;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            return list;
        }
        long count = ValleyWarService.instance.getDonateRewardCount(user.getId(), act.getActId());
        count += ValleyWarService.instance.getUserScoresRewardCount(user.getId(), act.getActId());
        if (count > 0) {
            list.add(act.getActId());
            list.add(count);
        }
        return list;
    }
}
