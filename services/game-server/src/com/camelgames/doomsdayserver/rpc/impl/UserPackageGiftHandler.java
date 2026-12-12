package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPackageGift;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeletePackageGifts;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryPackageGift;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardPackageGift;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserPackageGiftService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

@RPCAnnotation
public class UserPackageGiftHandler {

    @RPCMethodAnnotation
    public RPCQueryPackageGift.Response queryPackageGifts(RequestContext context, RPCQueryPackageGift.Request request) {
        UserInfo user = context.getUser();
        List<UserPackageGift> gifts = UserPackageGiftService.instance.findGifts(user.getId(), request.type);
        RPCQueryPackageGift.Response response = new RPCQueryPackageGift.Response();
        for(UserPackageGift gift : gifts) {
            if (request.type == 0) {
                long nowLong = Time.nowLong();
                long sendDurationNowMillionSeconds = nowLong - gift.getSendTime();
                if (sendDurationNowMillionSeconds <= GlobalConf.instance.getTakeAllianceOutOfDateDuration() * 1000 && sendDurationNowMillionSeconds >= GlobalConf.instance.getTakeAllianceValidTimeDuration() * 1000) {
                    response.gifts.add(gift.toViewGift(true, 0L));
                } else if (sendDurationNowMillionSeconds < GlobalConf.instance.getTakeAllianceValidTimeDuration() * 1000) {
                    long remainSeconds = GlobalConf.instance.getTakeAllianceValidTimeDuration() * 1000L - sendDurationNowMillionSeconds;
                    long remainTakeSeconds = remainSeconds > 0 ? remainSeconds : 0;
                    remainTakeSeconds = remainTakeSeconds / 1000;
                    response.gifts.add(gift.toViewGift(false, remainTakeSeconds));
                }
            } else {
                response.gifts.add(gift.toViewGift(false, 0));
            }
        }

        //在拉取的同时check气泡状态
        UserPackageGiftService.instance.checkCanReward(user.getId());

        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardPackageGift.Response rewardPackageGifts(RequestContext context, RPCRewardPackageGift.Request request) {
        UserInfo user = context.getUser();
        RPCRewardPackageGift.Response resp = new RPCRewardPackageGift.Response();
        List<Long> rewardIds = request.ids;
        List<UserPackageGift> packageGifts = UserPackageGiftService.instance.findGifts(user.getId(), 0);
        List<Reward> rewards = Lists.newArrayList();
        long nowLong = Time.nowLong();
        for(UserPackageGift p : packageGifts){
            if(rewardIds.contains(p.getId())){
                rewards = RewardUtil.combine(rewards,RewardUtil.fromList(p.getRewards()));
                p.setRewarded(1);
                p.setRewardTime(Time.nowLong());
                UserPackageGiftService.instance.update(p);
            }else {
            	long sendDurationNowMillionSeconds = nowLong - p.getSendTime();
                if (sendDurationNowMillionSeconds <= GlobalConf.instance.getTakeAllianceOutOfDateDuration() * 1000 && sendDurationNowMillionSeconds >= GlobalConf.instance.getTakeAllianceValidTimeDuration() * 1000) {
                	resp.gifts.add(p.toViewGift(true, 0L));
                } else if (sendDurationNowMillionSeconds < GlobalConf.instance.getTakeAllianceValidTimeDuration() * 1000) {
                    long remainSeconds = GlobalConf.instance.getTakeAllianceValidTimeDuration() * 1000L - sendDurationNowMillionSeconds;
                    long remainTakeSeconds = remainSeconds > 0 ? remainSeconds : 0;
                    remainTakeSeconds = remainTakeSeconds / 1000;
                    resp.gifts.add(p.toViewGift(false, remainTakeSeconds));
                }
            }
        }
        RewardService.getInstance().giveRewards(user, rewards);
        
        resp.rewards = rewards;
        UserPackageGiftService.instance.checkCanReward(user.getId());
       
        return resp;
    }
    
    
    @RPCMethodAnnotation
    public RPCDeletePackageGifts.Response deletePackageGifts(RequestContext context, RPCDeletePackageGifts.Request request) {
//        UserInfo user = context.getUser();
        
//        ScheduleEventManager.instance.submit(new DeletePackageGiftsEvent(user.getId(), request.gifts));
        
        RPCDeletePackageGifts.Response response = new RPCDeletePackageGifts.Response();
        response.success = true;
        return response;
    }
    
    

}
