package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class SurvivalWarActivityManager extends ActivityManager {

    public static SurvivalWarActivityManager instance;

    public SurvivalWarActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<SurvivalWarActivityConf> activityList = new CopyOnWriteArrayList<SurvivalWarActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.SurvivalWar;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SurvivalWarActivityConf conf = new SurvivalWarActivityConf(newConf);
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
        SurvivalWarActivityConf removeConf = null;
        for (SurvivalWarActivityConf conf : activityList) {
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
        for (SurvivalWarActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitionItem(userId);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(SurvivalWarActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = activity.toExhibitionItem(userId);
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void removeActivity(SurvivalWarActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    /**
     * 跑马圈地活动,不允许同时配多个活动,只允许配一个
     */
    public SurvivalWarActivityConf getCurAct() {
        return this.activityList.stream()
                .filter(act -> act.getBase().isValid())
                .findFirst().orElse(null);
    }
    
    public SurvivalWarActivityConf getActById(long actId) {
        for (SurvivalWarActivityConf act : this.activityList) {
            if (act.getId() == actId) {
                return act;
            }
        }
        return null;
    }

    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList(); 
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            return list;
        }
        SurvivalWarActivityConf conf = this.getActById(survivalAct.getActId());
        if (conf == null) {
            return list;
        }
        long count = SurvivalWarService.instance.getUserPayScoreRewardCount(user.getId(), survivalAct.getActId(), survivalAct.getRound());
        if (count > 0) {
            list.add(conf.getBase().getId());
            list.add(count);
        }
        return list;
    }
}
