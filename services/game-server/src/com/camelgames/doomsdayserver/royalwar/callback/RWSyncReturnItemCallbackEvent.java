package com.camelgames.doomsdayserver.royalwar.callback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncReturnItem;
import com.camelgames.doomsdayserver.royalwar.RoyalWarMailManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;

public class RWSyncReturnItemCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncReturnItem.Response> clazz = RPCRWSyncReturnItem.Response.class;

    private RPCRWSyncReturnItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncReturnItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWSyncReturnItem-res:" + response);
        if (this.response.success) {
        	RoyalWar royalWar = RoyalWarService.instance.getCurrentWar();
        	List<Long> userItems = response.userItems;
        	Map<Long, List<Integer>> userRewardsMap = new HashMap<>();
        	for(int i = 0;i < userItems.size(); i+=2) {
        		long userId = userItems.get(i);
        		int itemGid = new Long(userItems.get(i+1)).intValue();
        		
        		List<Integer> rewards = userRewardsMap.get(userId);
        		if(rewards == null) {
        			rewards = new ArrayList<>();
        		}
        		rewards.add(itemGid);
        		userRewardsMap.put(userId, rewards);
        		
        		RoyalWarService.instance.recordUseItemLog(userId,itemGid, 0, 1, 0, royalWar.getStatus().id(), "return_item");
        		
        		RoyalWarService.instance.returnItemBuy(royalWar.getId(), userId, itemGid);
        	}
        	for(Entry<Long, List<Integer>> entry : userRewardsMap.entrySet()) {
        		long userId = entry.getKey();
        		List<Reward> rewards = new ArrayList<>();
        		for (Integer itemGId : entry.getValue()) {
					Reward reward = new Reward(itemGId, 1);
					rewards.add(reward);
				}
        		
        		UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        		if(userInfo != null && userInfo.isLocalUser()) {
        			RewardService.getInstance().giveRewards(userInfo,rewards);
        		}
        		LoggerService.debug("RPCRWSyncReturnItem userId :{},rewards:{}",userId,rewards);
        		RoyalWarMailManager.sendReturnItemMail(userId, rewards);
        	}
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
