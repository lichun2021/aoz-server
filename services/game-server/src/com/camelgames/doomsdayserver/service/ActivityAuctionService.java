package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityAuctionItem;
import com.camelgames.doomsdayserver.bean.activity.ActivityAuctionState;
import com.camelgames.doomsdayserver.bean.activity.common.AuctionActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AuctionActivityConf.AuctionItemConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAuctionActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserAuctionHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAuctionItem;
import com.camelgames.doomsdayserver.service.activity.common.AuctionActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ActivityAuctionService {

    public static ActivityAuctionService instance;

    private GameStorageManager storageManager;

    public void checkRewardSend(){
        long activityId = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("SELECT max(activity_id) FROM " + ActivityAuctionState.EntryTableName);
        int now = Time.nowInt();
        ActivityAuctionState state = getActivityAuction(activityId);
        if(activityId > 0 && state != null && state.getFinishTime() <= now){
            List<ActivityAuctionItem> auctionItems = findByOwnerId(ActivityAuctionItem.class, activityId);
            for(ActivityAuctionItem auctionItem : auctionItems){
                if(auctionItem.getCurrentUserId() > 0 && auctionItem.getRewardSend() == 0){
                    UserInfo userInfo = AccountService.instance.getUserInfo(auctionItem.getCurrentUserId());
                    if (userInfo != null){
                        Mails.sendAuctionDealMail(userInfo.getId(),RewardUtil.fromList(auctionItem.getReward()),0,auctionItem.getCurrentPrice());
                        auctionItem.setRewardSend(1);
                        ActivityAuctionService.instance.update(auctionItem);
                        ActivityAuctionService.instance.recordHistory(userInfo.getId(), activityId, 3, auctionItem.getCurrentPrice(), auctionItem.getReward());

                        LoggerService.debug("AuctionItem Check send reward mail userId :{},auctionId :{}",userInfo.getId(),auctionItem.getId());
                    }
                }
            }
        }
    }

    public void finish(long activityId){
        ActivityAuctionState state = getActivityAuction(activityId);
        LoggerService.debug("Auction finish activityID :{}",activityId);
        if(activityId > 0 && state != null){
            List<ActivityAuctionItem> auctionItems = findByOwnerId(ActivityAuctionItem.class, activityId);
            for(ActivityAuctionItem auctionItem : auctionItems){
                if(auctionItem.getCurrentUserId() > 0 && auctionItem.getRewardSend() == 0){
                    UserInfo userInfo = AccountService.instance.getUserInfo(auctionItem.getCurrentUserId());
                    if(userInfo != null){
                        Mails.sendAuctionDealMail(userInfo.getId(),RewardUtil.fromList(auctionItem.getReward()),0,auctionItem.getCurrentPrice());
                        auctionItem.setRewardSend(1);
                        ActivityAuctionService.instance.update(auctionItem);
                        ActivityAuctionService.instance.recordHistory(userInfo.getId(), activityId, 3, auctionItem.getCurrentPrice(), auctionItem.getReward());

                        LoggerService.debug("AuctionItem Finish send reward mail userId :{},auctionId :{}",userInfo.getId(),auctionItem.getId());
                    }
                }
            }
        }
    }

    public ActivityAuctionState getActivityAuction(long activityId) {
        ActivityAuctionState state = this.findById(ActivityAuctionState.class, activityId);
        return state;
    }

    public ActivityAuctionState findById(Class<ActivityAuctionState> clazz, long id) {
        return this.storageManager.get(clazz, id);
    }

    public ActivityAuctionItem findAuctionItemById(Class<ActivityAuctionItem> clazz, long activityId,long id) {
        List<ActivityAuctionItem> auctionItems = findByOwnerId(ActivityAuctionItem.class, activityId);
        ActivityAuctionItem item = null;
        for(ActivityAuctionItem i : auctionItems){
            if(i.getId() == id){
                item = i;
            }
        }
        return item;
    }


    public <T extends EntryObject> void create(T t) {
        storageManager.create(t);
    }

    public <T extends EntryObject> void update(T t) {
        storageManager.update(t);
    }

    public <T extends EntryObject> void delete(T t) {
        storageManager.delete(t);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long ownerId) {
        return this.storageManager.query(clazz, ownerId);
    }

    public ActivityAuctionService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public List<ActivityAuctionItem> getCurrentValidAuctionItems(long activityId){
        List<ActivityAuctionItem> validAuctionItems = Lists.newArrayList();
        List<ActivityAuctionItem> auctionItems = findByOwnerId(ActivityAuctionItem.class, activityId);
        int nowInt = Time.nowInt();
        if(auctionItems != null && auctionItems.size() > 0){
            for(ActivityAuctionItem item : auctionItems){
                if(nowInt > item.getStartTime() && nowInt < item.getFinishTime()){
                    validAuctionItems.add(item);
                }
            }
        }
        return validAuctionItems;

    }

    public UserAuctionActivity getUserAuctionByitemId(long auctionItemId, long userId){
        UserAuctionActivity userAuctionActivity = null;
        List<UserAuctionActivity> userAuctions = findByOwnerId(UserAuctionActivity.class, userId);
        for(UserAuctionActivity userAuction : userAuctions){
            if(userAuction.getAuctionItemId() == auctionItemId){
                userAuctionActivity = userAuction;
            }
        }

        return userAuctionActivity;
    }

    public List<ViewAuctionItem> getAuctionItemViews(UserInfo user){
        AuctionActivityConf conf = AuctionActivityManager.instance.getCurrentActivity();
        List<ActivityAuctionItem> validAuctionItems = ActivityAuctionService.instance.getCurrentValidAuctionItems(conf.getBase().getId());
        List<ViewAuctionItem> viewAuctionItems = Lists.newArrayList();
        for(ActivityAuctionItem item : validAuctionItems){
            ViewAuctionItem view = new ViewAuctionItem();
            AuctionItemConf itemConf = conf.getItemByGid(item.getGid());
            UserAuctionActivity userAuction = ActivityAuctionService.instance.getUserAuctionByitemId(item.getId(),user.getId());
            view.id = item.getId();
            view.gid = item.getGid();
            view.rewards = itemConf.getReward();
            view.buyoutPrice = item.getBuyoutPrice();
            view.currentPrice = item.getCurrentPrice();
            view.endTime = item.getFinishTime();
            view.floorPrice = itemConf.getFloorPrice();
            view.minAdd = itemConf.getMinAdd();
            view.isEndTurn = (item.getCurrentTurn() == itemConf.getTrun());
            view.rewardSend = item.getRewardSend();
            if(userAuction == null){
                view.myPriceType = 0;
            }else{
                if(userAuction.getPrice() >= item.getCurrentPrice()){
                    view.myPriceType = 1;
                }else if(userAuction.getPrice() < item.getCurrentPrice()){
                    view.myPriceType = 2;
                }
            }
            viewAuctionItems.add(view);
        }

        return viewAuctionItems;
    }

    //1 ：发起竞价  2 竞价被超越 3 竞价获得 4 一口价获得
    public void recordHistory(long userId,long activityId,int type,int price,List<Integer> reward ){
        UserAuctionHistory history = new UserAuctionHistory();
        history.setUserId(userId);
        history.setActivityId(activityId);
        history.setHistoryType(type);
        history.setPrice(price);
        history.setReward(reward);
        history.setHistoryTime(Time.nowInt());
        create(history);
    }

    public List<UserAuctionHistory> getUserAuctionHistories(long userId) {
        List<UserAuctionHistory> historys = findByOwnerId(UserAuctionHistory.class, userId);
        return historys;
    }
}
