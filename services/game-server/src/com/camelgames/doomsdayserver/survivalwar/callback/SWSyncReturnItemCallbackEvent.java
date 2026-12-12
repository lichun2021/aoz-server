package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.GameEnums.SurvivalWarBuyLog;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncReturnItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarMailManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

public class SWSyncReturnItemCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWSyncReturnItem.Response> clazz = RPCSWSyncReturnItem.Response.class;

    private RPCSWSyncReturnItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSyncReturnItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWSyncReturnItem-res:" + response);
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
                SurvivalWar survivalWar = SurvivalWarService.instance.getCurrentWar(userId);
                SurvivalWarService.instance.returnItemBuy(survivalWar.getId(), userId, itemGid);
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
                SurvivalWarService.instance.log(SurvivalWarLog.restitution, userId, rewards, SurvivalWarBuyLog.forFree, 0);
                LoggerService.debug("RPCSWSyncReturnItem userId :{},rewards:{}", userId, rewards);
                SurvivalWarMailManager.sendReturnItemMail(userId, rewards);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
