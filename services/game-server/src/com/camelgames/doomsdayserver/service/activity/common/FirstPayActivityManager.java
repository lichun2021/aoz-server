package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.FirstPayActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFirstPayActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserFirstPayService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;


public class FirstPayActivityManager extends ActivityManager {

    public static FirstPayActivityManager instance;

    public FirstPayActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<FirstPayActivityConf> activityList = new CopyOnWriteArrayList<FirstPayActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.FirstPay;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        FirstPayActivityConf conf = new FirstPayActivityConf(newConf);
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
        return isExist;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        FirstPayActivityConf removeConf = null;
        for (FirstPayActivityConf conf : activityList) {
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

    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        FirstPayActivityConf curAct = this.getCurrentActivity();
        if (curAct != null) {
            ActivityExhibitionItem item = curAct.toExhibitonItem(user);
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }

    protected void sendActivity(FirstPayActivityConf activity) {

    }

    protected void removeActivity(FirstPayActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public FirstPayActivityConf getCurrentActivity() {
        for (FirstPayActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public List<Long> getActTips(long userId) {

        List<Long> result = Lists.newArrayList();
        FirstPayActivityConf curAct = FirstPayActivityManager.instance.getCurrentActivity();
        if(curAct == null){
            LoggerService.debug("first pay act not open");
            return result;
        }

        UserFirstPayActivity firstPay = UserFirstPayService.instance.findFirstPay(userId, curAct.getId());
        if(firstPay == null){
            LoggerService.debug("first pay user act not exist.");
            return result;
        }
        if(firstPay.canRewardFirstPay() && firstPay.getRewardTime() <= 0){
            result.add(curAct.getId());
            result.add(1L);
            LoggerService.debug("first pay user act add alert red point.uid={}", userId);
            return result;
        }else if(FadeCardService.instance.hasBuyMonthCard(userId) && firstPay.getMonthCard() <= 0){
            result.add(curAct.getId());
            result.add(1L);
            LoggerService.debug("first pay user act month card add alert red point.uid={}", userId);
            return result;
        }else if(FadeCardService.instance.hasBuyFadeCard(userId) && firstPay.getFadeCard() <= 0) {
            result.add(curAct.getId());
            result.add(1L);
            LoggerService.debug("first pay user act fade card add alert red point.uid={}", userId);
            return result;
        }else{
            LoggerService.debug("first pay user act no add red point.uid={}", userId);
        }
        return result;
    }

}
