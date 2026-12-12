package com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;


public class AcCumuLoginActivityManager extends ActivityManager {


    public static AcCumuLoginActivityManager instance;

    public AcCumuLoginActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<AcCumuLoginActivityConf> activityList = new CopyOnWriteArrayList<>();

    @Override
    public ActivityType getType() {
        return ActivityType.CumuLoginForActCollections;
    }

    @Override
    public void checkStatus() {

    }


    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        AcCumuLoginActivityConf conf = new AcCumuLoginActivityConf(newConf);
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
        AcCumuLoginActivityConf removeConf = null;
        for (AcCumuLoginActivityConf conf : activityList) {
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

        AcCumuLoginActivityConf currentActivity = getCurrConf();
        if (currentActivity != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return activityExhibitionItem;
            } else if (worldUser.getCityLevel() >= currentActivity.getMinCityLv()) {
                ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
                if (item != null) {
                    UserAcCumuLoginAct userAcCumuLoginAct = AcCumuLoginActivityService.instance.getOrCreateUserAct(userId, currentActivity);
                    if (userAcCumuLoginAct != null && userAcCumuLoginAct.getEnd() > Time.nowInt()) {
                        item.actTheme = currentActivity.getTheme();
                        item.startTime = userAcCumuLoginAct.getStart();
                        item.endTime = userAcCumuLoginAct.getEnd();
                        return item;
                    }
                }
            }else{
                LoggerService.debug("worldUser.getCityLevel() >= currentActivity.getMinCityLv()={}, ",
                        worldUser.getCityLevel() >= currentActivity.getMinCityLv());
            }
        }

        return activityExhibitionItem;
    }

    public void syncAct(long userId,GameLanguage lang) {
        ActivityExhibitionItem actExtItem = this.getValidActivityExhibitionItem(lang, userId);
        if (actExtItem != null) {
            CommonResponse.addUpdateView(userId, actExtItem);
        }
    }

    public AcCumuLoginActivityConf getCurrConf() {
        for (AcCumuLoginActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return conf;
            }
        }
        return null;
    }

    public AcCumuLoginActivityConf getActivity(long activityId) {
        for (AcCumuLoginActivityConf conf : activityList) {
            if (conf.getBase().getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        AcCumuLoginActivityConf actConf = getCurrConf();
        if (actConf == null || !actConf.getBase().isValid()) {
            return result;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null) {
            if (worldUser.getCityLevel() < actConf.getMinCityLv()) {
                LoggerService.debug("ac cumu login main city level too little,uid:{}, mian city level:{}", userId, worldUser.getCityLevel() + 1);
                return result;
            }
        } else {
            LoggerService.debug("ac cumu login world user is null,uid:{}, ", userId);
            return result;
        }
        UserAcCumuLoginAct userAct = AcCumuLoginActivityService.instance.getUserActByUserId(userId);
        int now = Time.nowInt();
        if(userAct!=null&&userAct.getStart()<=now&&now<= userAct.getEnd()) {

            if (userAct.getTakePaidRewardStaus() == 1) {
                result.add(actConf.getBase().getId());
                result.add(1L);
                return result;
            }
            if (userAct.getTakeFreeRewardStaus() == 1) {
                if (Time.nowInt() < userAct.getTakrFreeEnd()) {
                    result.add(actConf.getBase().getId());
                    result.add(1L);
                }
                return result;
            }
        }


        return result;
    }


}
