package com.camelgames.doomsdayserver.service.activity.common.cumulativelogin;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CumulativeLoginActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCumulativeLoginActivity;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.cumulativelogin.CumulativeLoginService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

/**
 * @Title: CumulativeLoginActivityManager
 * @ClassName: com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager.java
 * @Description: 累计登录管理器
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-06-30
 */
public class CumulativeLoginActivityManager extends ActivityManager {

    public static String textActDescription = "2";

    public static CumulativeLoginActivityManager instance;

    public CumulativeLoginActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<CumulativeLoginActivityConf> activityList = new CopyOnWriteArrayList<>();

    @Override
    public ActivityType getType() {
        return ActivityType.CumulativeLogin;
    }

    @Override
    public void checkStatus() {

    }

    public String getDesc(GameLanguage language) {
        CumulativeLoginActivityConf activityConf = getCurrentActivity();
        return activityConf.getBase().getl10nText(textActDescription, language);
    }

    public String getActivityName(GameLanguage language) {
        CumulativeLoginActivityConf activityConf = getCurrentActivity();
        return activityConf.getBase().getTitle(language);
    }

    public Collection<CumulativeLoginActivityConf.CumulativeLoginRuleConf> getRuleList() {
        CumulativeLoginActivityConf actConf = getCurrentActivity();
        return actConf != null ? actConf.getRuleConfMap().values() : Lists.newArrayList();
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        CumulativeLoginActivityConf conf = new CumulativeLoginActivityConf(newConf);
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
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        CumulativeLoginActivityConf removeConf = null;
        for (CumulativeLoginActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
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
        return Lists.newArrayList();
    }

    public CumulativeLoginActivityConf getCurrentActivity() {
        for (CumulativeLoginActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return conf;
            }
        }
        return null;
    }

    public CumulativeLoginActivityConf getActivity(long activityId) {
        for (CumulativeLoginActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public UserCumulativeLoginActivity processLogin(UserInfo userInfo, int loginTime) {
        CumulativeLoginActivityConf actConf = getCurrentActivity();
        try {
            if (actConf == null) {
                return null;
            }

            return CumulativeLoginService.instance.processLogin(userInfo.getId(), loginTime, actConf);
        } catch (Exception e) {
            LoggerService.error("CumulativeLoginActivityManager process error", e);
        }
        return null;
    }

    public List<ActivityExhibitionItem> getValidActivityItems(long userId) {

        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (CumulativeLoginActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null){
                list.add(item);
            }
        }
        return list;
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();

        CumulativeLoginActivityConf actConf = getCurrentActivity();
        if (actConf == null) {
            return list;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
            LoggerService.debug("black friday cumu login get tips cannot init user act data.uid:{},cityLvl:{}, datetime:{}", userId, worldUser != null ? worldUser.getCityLevel() : 0, LocalDateTime.now());
            return list;
        }
        UserCumulativeLoginActivity userCumulativeLoginActivity = CumulativeLoginService.instance.getUserCumulativeLoginActivity(userId, actConf.getId());
        if (userCumulativeLoginActivity == null) {
            return list;
        } else {
            list.add(actConf.getId());
            list.add(userCumulativeLoginActivity.getRewardState() ? 1L : 0L);
        }
        return list;
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        CumulativeLoginActivityConf actConf = getCurrentActivity();
        if (actConf == null) {
            return 0;
        }
        UserCumulativeLoginActivity userCumulativeLoginActivity = CumulativeLoginService.instance.getUserCumulativeLoginActivity(userId, actConf.getId());
        if (userCumulativeLoginActivity == null) {
            return actConf.getRuleConfMap().size();
        } else {
            int getStatusAddDayNum = userCumulativeLoginActivity.getRewardState() ? 1 : 0;
            int remainNum = actConf.getRuleConfMap().size() - userCumulativeLoginActivity.getCumulativeDays() + getStatusAddDayNum;
            return remainNum > 0 ? remainNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
        }
    }


}
