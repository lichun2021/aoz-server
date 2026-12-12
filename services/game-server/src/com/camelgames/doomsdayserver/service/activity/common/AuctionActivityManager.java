package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityAuctionItem;
import com.camelgames.doomsdayserver.bean.activity.ActivityAuctionState;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AuctionActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AuctionActivityConf.AuctionItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.CheckAuctionRewardSendEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityAuctionService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AuctionActivityManager extends ActivityManager {

    public static AuctionActivityManager instance;

    public AuctionActivityManager() {
        instance = this;
    }
    
    protected AuctionActivityConf currentActivity = null;
    protected CopyOnWriteArrayList<AuctionActivityConf> activityList = new CopyOnWriteArrayList<AuctionActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.Auction;
    }
    
    public AuctionActivityConf getCurrentActivity() {
        for (AuctionActivityConf conf : activityList) {
            if (conf.isValid())
                return conf;
        }
        return null;
    }
    
    public void onBootstrap(){
        AuctionActivityConf currentActivity = getCurrentActivity();
        if (currentActivity == null) {
            return;
        }
        ActivityAuctionState state = ActivityAuctionService.instance.getActivityAuction(currentActivity.getId());
        if (!currentActivity.getBase().isEnable() || !currentActivity.getBase().isValid()) {
            return;
        }
        if(state != null){
            LoggerService.debug("AuctionActManager BootStrap  submit finish event auction! id={}, startTime={}", state.getActivityId(), state.getStartTime());
            CheckAuctionRewardSendEvent checkFinishEvent = new CheckAuctionRewardSendEvent(2,state.getFinishTime()-Time.nowInt(),state.getActivityId());
            ScheduleEventManager.instance.submit(checkFinishEvent);
        }
    }

    @Override
    public void checkStatus() {
        AuctionActivityConf currentActivity = getCurrentActivity();
        LoggerService.debug("AuctionActManager check status.");
        if (currentActivity == null) {
            return;
        }
        ActivityAuctionState state = ActivityAuctionService.instance.getActivityAuction(currentActivity.getId());
        if (!currentActivity.getBase().isEnable() || !currentActivity.getBase().isValid()) {
            return;
        }

        if (state == null) {
            state = new ActivityAuctionState();
            state.setActivityId(currentActivity.getId());
            state.setStartTime(currentActivity.getStartTime());
            state.setFinishTime(currentActivity.getEndTime());
            
            ActivityAuctionService.instance.create(state);
            Map<Integer, AuctionItemConf> auctionConfs = currentActivity.getAuctionItemConfs();
            for(Entry<Integer, AuctionItemConf> entry : auctionConfs.entrySet()){
                int itemGid = entry.getKey();
                AuctionItemConf conf = entry.getValue();
                int startTime = currentActivity.getStartTime();
                LoggerService.debug("AuctionActManager create auction item gid: {} turns {}", itemGid,conf.getTrun());
                for(int i = 0; i < conf.getTrun(); i++){
                    ActivityAuctionItem auctionItem = new ActivityAuctionItem();
                    auctionItem.setActivityId(currentActivity.getId());
                    auctionItem.setGid(itemGid);
                    auctionItem.setBuyoutPrice(conf.getBuyoutPrice());
                    auctionItem.setCurrentPrice(conf.getFloorPrice());
                    auctionItem.setCurrentUserId(0);
                    auctionItem.setStartTime(startTime);
                    auctionItem.setFinishTime(startTime + conf.getTurnTime()*60);
                    auctionItem.setCurrentTurn(i+1);
                    auctionItem.setRewardSend(0);
                    auctionItem.setReward(RewardUtil.toList(conf.getReward()));
                    
                    startTime += conf.getTurnTime()*60;
                    
                    ActivityAuctionService.instance.create(auctionItem);
                }
            }
            LoggerService.debug("AuctionActManager check state create new auction! id={}, startTime={}", state.getActivityId(), state.getStartTime());
            CheckAuctionRewardSendEvent checkFinishEvent = new CheckAuctionRewardSendEvent(2,state.getFinishTime()-Time.nowInt(),currentActivity.getId());
            ScheduleEventManager.instance.submit(checkFinishEvent);
        }

        if (state != null) {
            int nowInt = Time.nowInt();
            List<ActivityAuctionItem> auctionItems = ActivityAuctionService.instance.findByOwnerId(ActivityAuctionItem.class, currentActivity.getId());
            
            if(nowInt > currentActivity.getStartTime() && nowInt <= currentActivity.getEndTime() + 5*Time.Minute){
                for(ActivityAuctionItem auctionItem : auctionItems){
                    if(auctionItem.getFinishTime() < nowInt && auctionItem.getRewardSend() == 0){
                        AuctionItemConf itemConf = currentActivity.getItemByGid(auctionItem.getGid());
                        if(auctionItem.getRewardSend() == 0 && auctionItem.getCurrentUserId() > 0){
                            UserInfo userInfo = AccountService.instance.getUserInfo(auctionItem.getCurrentUserId());
                            if(userInfo != null){
                                Mails.sendAuctionDealMail(userInfo.getId(),itemConf.getReward(),0,auctionItem.getCurrentPrice());
                                auctionItem.setRewardSend(1);
                                ActivityAuctionService.instance.update(auctionItem);
                                ActivityAuctionService.instance.recordHistory(userInfo.getId(), currentActivity.getId(), 3, auctionItem.getCurrentPrice(), RewardUtil.toList(itemConf.getReward()));

                                LoggerService.debug("AuctionItem send reward mail userId :{},auctionId :{}",userInfo.getId(),auctionItem.getId());
                            }

                        }
                    }
                }
            }
            
        }
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        AuctionActivityConf conf = new AuctionActivityConf(newConf);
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
        AuctionActivityConf removeConf = null;
        for (AuctionActivityConf conf : activityList) {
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
        List<ActivityExhibitionItem> list = Lists.newArrayList();
//        for (AuctionActivityConf conf : this.getCurActs()) {
//            ActivityExhibitionItem view = conf.getBase().toExhibitonItem(language);
//            if (view != null) {
//                list.add(view);
//            }
//        }
        return list;
    }
    
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (AuctionActivityConf conf : this.getCurActs()) {
            ActivityExhibitionItem view = conf.getBase().toExhibitonItem(user.getLanguage());
            int cityLevel = CityService.instance.getCityLevel(user.getId()) +1;
            if (view != null && cityLevel >= conf.getOpenLevel()) {
                list.add(view);
            }
        }
        return list;
    }
    
    protected void sendActivity(AuctionActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = activity.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void removeActivity(AuctionActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public List<AuctionActivityConf> getCurActs() {
        List<AuctionActivityConf> list = Lists.newArrayList();
        for (AuctionActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                list.add(conf);
        }
        return list;
    }

    public AuctionActivityConf getActById(long activityId) {
        for (AuctionActivityConf conf : activityList) {
            if (conf.getId() == activityId)
                return conf;
        }
        return null;
    }
}
