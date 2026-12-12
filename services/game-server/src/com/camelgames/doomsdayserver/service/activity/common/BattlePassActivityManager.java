package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class BattlePassActivityManager extends ActivityManager {

    public static BattlePassActivityManager instance;

    public BattlePassActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<BattlePassActivityConf> activityList = new CopyOnWriteArrayList<BattlePassActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.BattlePass;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        BattlePassActivityConf conf = new BattlePassActivityConf(newConf);

        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
        }
        sendActivity(conf);
        BattlePassService.instance.checkActivityConf(conf);
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        BattlePassActivityConf removeConf = null;
        for (BattlePassActivityConf conf : activityList) {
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
    public int getActivityLeftProcess(long userId, long activityId) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(activityId);
        if (conf == null) {
            LoggerService.debug("BattlePassActivityConf is null:uid:{},actId:{}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(userId, activityId);
        if (userBattlePass == null) {
            LoggerService.debug("UserBattlePassActivity is null:uid={},actId={}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        }

        for (BattlePassActivityConf.BattlePassTaskConf taskConf : conf.getTaskConfs()) {
            if (!userBattlePass.containRewardId(taskConf.getId())) {
                return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
            }
        }

        return GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> items = Lists.newArrayList();
        for (BattlePassActivityConf conf : this.activityList) {
            if (conf.isValid()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
                if (item != null) {
                    items.add(item);
                }
            }
        }
        return items;
    }
    
    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (BattlePassActivityConf conf : activityList) {
            ActivityExhibitionItem item = createExhibitionItem(conf, user);
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }

    private ActivityExhibitionItem createExhibitionItem(BattlePassActivityConf conf, UserInfo user) {
        ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
        return item;
    }

    protected void sendActivity(BattlePassActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible()) {
            return;
        }

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            sendActivity(activity, user);
        }
    }

    public void sendActivity(BattlePassActivityConf conf, UserInfo user) {
        ActivityExhibitionItem item = createExhibitionItem(conf, user);
        if (item != null) {
            CommonResponse.addUpdateView(user.getId(), item);
        }
    }

    public BattlePassActivityConf getCurrentActivity() {
        for (BattlePassActivityConf conf : activityList) {
            if (conf.isValid())
                return conf;
        }
        return null;
    }

    protected void removeActivity(BattlePassActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public BattlePassActivityConf getActivity(long activityId) {
        for (BattlePassActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }
}
