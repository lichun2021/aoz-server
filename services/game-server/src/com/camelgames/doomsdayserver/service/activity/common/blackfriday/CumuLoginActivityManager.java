package com.camelgames.doomsdayserver.service.activity.common.blackfriday;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserCumuLoginAct;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.CumuLoginActivityService;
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
public class CumuLoginActivityManager extends ActivityManager {


    public static CumuLoginActivityManager instance;

    public CumuLoginActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<CumuLoginActivityConf> activityList = new CopyOnWriteArrayList<>();

    @Override
    public ActivityType getType() {
        return ActivityType.BlackFridayCumuLogin;
    }

    @Override
    public void checkStatus() {

    }


    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        CumuLoginActivityConf conf = new CumuLoginActivityConf(newConf);
        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getBase().getId().longValue() == newConf.getId().longValue()) {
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
        CumuLoginActivityConf removeConf = null;
        for (CumuLoginActivityConf conf : activityList) {
            if (conf.getBase().getId() == activityConfId) {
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

    public ActivityExhibitionItem getValidActivityExhibitionItem(GameLanguage language, Long userId) {
        ActivityExhibitionItem activityExhibitionItem = null;

        CumuLoginActivityConf currentActivity = getCurrentActivity();
        if (currentActivity != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return activityExhibitionItem;
            } else if (worldUser.getCityLevel() > GlobalConf.instance.getTransferServerLevelLimit()) {
                ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
                if (item != null) {
                    item.actTheme = currentActivity.getTheme();
                    return item;
                }
            }
        }

        return activityExhibitionItem;
    }

    public CumuLoginActivityConf getCurrentActivity() {
        for (CumuLoginActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return conf;
            }
        }
        return null;
    }

    public CumuLoginActivityConf getActivity(long activityId) {
        for (CumuLoginActivityConf conf : activityList) {
            if (conf.getBase().getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        CumuLoginActivityConf actConf = getCurrentActivity();
        if (actConf == null || !actConf.getBase().isValid()) {
            return result;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null) {
            if (worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
                LoggerService.debug("black friday cumu login main city level too little,uid:{}, mian city level:{}", userId, worldUser.getCityLevel() + 1);
                return result;
            }
        } else {
            LoggerService.debug("black friday cumu login world user is null,uid:{}, ", userId);
            return result;
        }
        UserCumuLoginAct userAct = CumuLoginActivityService.instance.getUserAct(userId, actConf);

        if (userAct.getTakePaidRewardStaus() == 1) {
            result.add(actConf.getBase().getId());
            result.add(1L);
            return result;
        }
        if (userAct.getTakeFreeRewardStaus() == 1) {
            if (LocalDateTime.now().isBefore(actConf.getBuyEndDateTime())) {
                result.add(actConf.getBase().getId());
                result.add(1L);
            }
            return result;
        }


        return result;
    }


}
