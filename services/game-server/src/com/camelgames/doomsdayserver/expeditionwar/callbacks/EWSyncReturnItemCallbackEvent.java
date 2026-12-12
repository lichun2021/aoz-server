package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarMailManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncReturnItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;

public class EWSyncReturnItemCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWSyncReturnItem.Response> clazz = RPCEWSyncReturnItem.Response.class;

    private RPCEWSyncReturnItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWSyncReturnItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCEWSyncReturnItem-res:" + response);
        if (this.response.success) {
            List<Long> userItems = response.userItems;
            Map<Long, List<Integer>> userRewardsMap = new HashMap<>();
            for (int i = 0; i < userItems.size(); i += 2) {
                long userId = userItems.get(i);
                int itemGid = new Long(userItems.get(i + 1)).intValue();
                List<Integer> rewards = userRewardsMap.get(userId);
                if (rewards == null) {
                    rewards = new ArrayList<>();
                }
                rewards.add(itemGid);
                userRewardsMap.put(userId, rewards);
                ExpeditionWar expeditionWar = ExpeditionWarService.instance.getCurrentWar();
                ExpeditionWarService.instance.returnItemUse(expeditionWar, userId, itemGid);
            }
            for (Entry<Long, List<Integer>> entry : userRewardsMap.entrySet()) {
                long userId = entry.getKey();
                List<Reward> rewards = new ArrayList<>();
                for (Integer itemGId : entry.getValue()) {
                    Reward reward = new Reward(itemGId, 1);
                    rewards.add(reward);
                }
                UserInfo userInfo = AccountService.instance.getUserInfo(userId);
                if (userInfo != null && userInfo.isLocalUser()) {
                    RewardService.getInstance().giveRewards(userInfo, rewards);
                }
                LoggerService.debug("RPCEWSyncReturnItem userId :{},rewards:{}", userId, rewards);
                ExpeditionWarMailManager.sendReturnItemMail(userId, rewards);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
