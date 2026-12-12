package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityAuctionItem;
import com.camelgames.doomsdayserver.bean.activity.common.AuctionActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AuctionActivityConf.AuctionItemConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAuctionActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserAuctionHistory;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAuctionOfferPrice;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAuctionActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryUserAuctionHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAuctionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserAuctionHistory;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityAuctionService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.AuctionActivityManager;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.KingdomNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class AuctionActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryAuctionActivity.Response queryAuctionActivity(RequestContext context, RPCQueryAuctionActivity.Request request) {
        AuctionActivityConf conf = AuctionActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find valid auction activity!");
        RPCQueryAuctionActivity.Response response = new RPCQueryAuctionActivity.Response();
        UserInfo user = context.getUser();
        List<ViewAuctionItem> viewAuctionItems = ActivityAuctionService.instance.getAuctionItemViews(user);
        response.auctionItems = viewAuctionItems;
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCQueryUserAuctionHistory.Response queryUserAuctionHistory(RequestContext context, RPCQueryUserAuctionHistory.Request request) {
        UserInfo user = context.getUser();
        AuctionActivityConf conf = AuctionActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find valid auction activity!");
        RPCQueryUserAuctionHistory.Response response = new RPCQueryUserAuctionHistory.Response();
        List<UserAuctionHistory> histories = ActivityAuctionService.instance.getUserAuctionHistories(user.getId());
        List<ViewUserAuctionHistory> viewHistorys = Lists.newArrayList();
        int count = histories.size();
        if(count > 0){
            for(int i = count-1; i>=0 ; i--){
                UserAuctionHistory history = histories.get(i);
                if(history.getActivityId() == conf.getId()){
                    viewHistorys.add(history.toView());
                }
            }
        }
        response.historys = viewHistorys;
        return response;
    }

    @RPCMethodAnnotation
    public RPCAuctionOfferPrice.Response offerPrice(RequestContext context, RPCAuctionOfferPrice.Request request) {
        AuctionActivityConf conf = AuctionActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find valid auction activity can offer price!");
        RPCAuctionOfferPrice.Response response = new RPCAuctionOfferPrice.Response();
        UserInfo user = context.getUser();
        Assertion.isTrue(conf.getOpenLevel() <= CityService.instance.getCityLevel(user.getId()) + 1, RPCErrorType.ErrorActivityNoExists, "user {} level {} wrong",user.getId(),CityService.instance.getCityLevel(user.getId()));
        long auctionItemId = request.auctionItemId;
        ActivityAuctionItem item = ActivityAuctionService.instance.findAuctionItemById(ActivityAuctionItem.class, conf.getId(),auctionItemId);
        Assertion.notNull(item, RPCErrorType.ErrorDataError, "Auction item is null itemId :{}" ,item.getId());
        boolean auctionItemValid = false;
        List<ActivityAuctionItem> validAuctionItems = ActivityAuctionService.instance.getCurrentValidAuctionItems(item.getActivityId());
        for(ActivityAuctionItem validItem : validAuctionItems){
            if(validItem.getId() == auctionItemId){
                auctionItemValid = true;
            }
        }
        AuctionItemConf itemConf = conf.getItemByGid(item.getGid());
        Assertion.isTrue(auctionItemValid, RPCErrorType.ErrorDataError, "auctionItem %d not valid currenttime %d",auctionItemId,Time.nowInt());
        KingdomNode node = KingdomWarService.instance.getKingdomNode();
        MapNodeManager.getInstance().getMapNodeWrite(node.getId());
        int offerPrice = request.offerPrice;
        int currentPrice = Math.max(item.getCurrentPrice(), itemConf.getFloorPrice());
        Assertion.isTrue(offerPrice > currentPrice && offerPrice <= itemConf.getBuyoutPrice() && ((offerPrice - currentPrice)%itemConf.getMinAdd() == 0) , RPCErrorType.ErrorDataError, "offerPrice : %d not valid ",offerPrice);
        
        UserAuctionActivity userAuctionActivity = ActivityAuctionService.instance.getUserAuctionByitemId(item.getId(), user.getId());
        if(userAuctionActivity == null){
            userAuctionActivity = new UserAuctionActivity();
            userAuctionActivity.setActivityId(conf.getBase().getId());
            userAuctionActivity.setAuctionItemId(auctionItemId);
            userAuctionActivity.setPrice(offerPrice);
            userAuctionActivity.setPriceTime(Time.nowInt());
            userAuctionActivity.setUserId(user.getId());
            
            ActivityAuctionService.instance.create(userAuctionActivity);
        }else {
            userAuctionActivity.setPrice(offerPrice);
            userAuctionActivity.setPriceTime(Time.nowInt());
            ActivityAuctionService.instance.update(userAuctionActivity);
        }
        
        
        //被超越的玩家返还金币(有可能上一个出价的也是自己)
        if(item.getCurrentUserId() != 0){
            List<Reward> rewards = Lists.newArrayList();
            List<Reward> itemRewards = itemConf.getReward();
            rewards.add(new Reward(GlobalType.freeMojo.id(),0,item.getCurrentPrice()));
            Mails.sendAuctionGoldReturnMail(item.getCurrentUserId(), rewards, item.getId(), item.getGid(),item.getCurrentPrice(),RewardUtil.toList(itemRewards));
            LoggerService.debug("sendAuctionGoldReturnMail userId : {} gold : {}",item.getCurrentUserId(),item.getCurrentPrice());
            ActivityAuctionService.instance.recordHistory(item.getCurrentUserId(), conf.getId(), 2, item.getCurrentPrice(), RewardUtil.toList(itemConf.getReward()));
        }
        
        item.setCurrentUserId(user.getId());
        item.setCurrentPrice(offerPrice);
        
        if(offerPrice >= item.getBuyoutPrice()){
            Mails.sendAuctionDealMail(user.getId(),itemConf.getReward(),1,offerPrice);
            item.setRewardSend(1);
            ActivityAuctionService.instance.recordHistory(user.getId(), conf.getId(), 4, offerPrice, RewardUtil.toList(itemConf.getReward()));
            LoggerService.debug("AuctionItem buyout send reward mail userId :{},auctionId :{}",user.getId(),item.getId());
        }else {
            ActivityAuctionService.instance.recordHistory(user.getId(), conf.getId(), 1, offerPrice, RewardUtil.toList(itemConf.getReward()));
        }
        ActivityAuctionService.instance.update(item);
        LoggerService.debug("user : {} offer price :{} itemId : {} ", user.getId(), offerPrice, item.getId());
        
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), offerPrice);
        
        response.items = ActivityAuctionService.instance.getAuctionItemViews(user);
        
        return response;
    }

}
