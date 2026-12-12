package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameUser;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ExpeditionWarActivityManager extends ActivityManager {

    public static ExpeditionWarActivityManager instance;

    public ExpeditionWarActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<ExpeditionWarActivityConf> activityList = new CopyOnWriteArrayList<ExpeditionWarActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.ExpeditionWar;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ExpeditionWarActivityConf conf = new ExpeditionWarActivityConf(newConf);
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
        ExpeditionWarActivityConf removeConf = null;
        for (ExpeditionWarActivityConf conf : activityList) {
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
        for (ExpeditionWarActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    public List<ActivityExhibitionItem> getValidPrepareActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        boolean hasPrepare = ExpeditionWarPrepareService.instance.hasPrepareAllianceActivity();
        if (hasPrepare) {
            for (ExpeditionWarActivityConf conf : this.activityList) {
                ActivityExhibitionItem item = conf.toPrepareExhibitionItem(userId);
                if (item != null)
                    list.add(item);
            }
        }
        return list;
    }


    protected void sendActivity(ExpeditionWarActivityConf activity) {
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

    protected void removeActivity(ExpeditionWarActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public long getClientIdx(long activityId) {
        ExpeditionWarActivityConf conf = this.getActById(activityId);
        return conf == null ? -1 : conf.getClientIdx();
    }

    public ExpeditionWarActivityConf getActById(long activityId) {
        for (ExpeditionWarActivityConf conf : this.activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public List<Long> getPrepareActivityTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        boolean hasPrepare = ExpeditionWarPrepareService.instance.hasPrepareAllianceActivity();
        if (hasPrepare) {
            ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
            if (Objects.nonNull(war)) {
                ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
                if (Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1())) {
                    ExpeditionWarPrepareGameUser gameUser  = ExpeditionWarPrepareService.instance.getExpeditionWarUser(user.getId(), war.getId());
                    if (Objects.nonNull(gameUser)) {
                        for (Integer value : gameUser.getStatus().values()) {
                            if (value == GameEnums.ActivityTaskStatus.finished.id()) {
                                tips.add(ExpeditionWarActivityConf.ExpeditionWarPrepareActivityId);
                                tips.add((long) GameEnums.TipShape.box.id());
                                break;
                            }
                        }
                    }
                }
            }
        }

        return tips;
    }

}
