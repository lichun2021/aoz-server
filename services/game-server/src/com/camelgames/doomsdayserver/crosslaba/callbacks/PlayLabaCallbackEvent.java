package com.camelgames.doomsdayserver.crosslaba.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LabaService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.google.common.collect.Lists;

public class PlayLabaCallbackEvent extends CLCallbackEvent {

    public static Class<RPCPlayLaba.Response> clazz = RPCPlayLaba.Response.class;

    private RPCPlayLaba.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCPlayLaba.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCPlayLaba-res:" + response);
        if (this.response.success) {
            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            Reward crossLabaCost = new Reward(this.response.crossLabaCost.get(0), this.response.crossLabaCost.get(1), this.response.crossLabaCost.get(2));
            RewardService.getInstance().pay(user, crossLabaCost);

            if (!this.response.crossLabaReward.isEmpty()) {
                Reward crossLabaReward = new Reward(this.response.crossLabaReward.get(0), this.response.crossLabaReward.get(1), this.response.crossLabaReward.get(2));
                RewardService.getInstance().giveReward(user, crossLabaReward);
                LabaService.instance.logReward(user.getId(), this.response.innerReq.activityId, crossLabaReward);
            } else {
                addLog(user.getId());
            }

            this.response.userData.maxReward = new Reward(this.response.userData.maxRewardGSGid, this.response.userData.maxRewardGSLvl, this.response.userData.maxRewardGSCnt);
            this.response.userData.viewRewards = Lists.newArrayList();
            for (int i = 0; i < this.response.userData.viewRewardsGS.size(); i += 3) {
                this.response.userData.viewRewards.add(new Reward(this.response.userData.viewRewardsGS.get(i), this.response.userData.viewRewardsGS.get(i + 1), this.response.userData.viewRewardsGS
                        .get(i + 2)));
            }
            if (!this.response.rewardGS.isEmpty()) {
                this.response.reward = new Reward(this.response.rewardGS.get(0), this.response.rewardGS.get(1), this.response.rewardGS.get(2));
            }
        }
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

    public void addLog(long userId) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, "Laba No reward");
            log.setLogName("PlayLabaCallbackEvent");

            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add PlayLabaCallbackEvent log error", e);
        }
    }

}
