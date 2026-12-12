package com.camelgames.doomsdayserver.crosslaba.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetLabaActivityData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

public class GetLabaActivityDataCallbackEvent extends CLCallbackEvent {

    public static Class<RPCGetLabaActivityData.Response> clazz = RPCGetLabaActivityData.Response.class;

    private RPCGetLabaActivityData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCGetLabaActivityData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCGetLabaActivityData-res:" + response);
        if (this.response.success) {
            this.response.pool = Lists.newArrayList();
            for (int i = 0; i < this.response.poolGS.size(); i += 3) {
                this.response.pool.add(new Reward(this.response.poolGS.get(i), this.response.poolGS.get(i + 1), this.response.poolGS.get(i + 2)));
            }
            this.response.userData.maxReward = new Reward(this.response.userData.maxRewardGSGid, this.response.userData.maxRewardGSLvl, this.response.userData.maxRewardGSCnt);
            this.response.userData.viewRewards = Lists.newArrayList();
            for (int i = 0; i < this.response.userData.viewRewardsGS.size(); i += 3) {
                this.response.userData.viewRewards.add(new Reward(this.response.userData.viewRewardsGS.get(i), 
                        this.response.userData.viewRewardsGS.get(i + 1), 
                        this.response.userData.viewRewardsGS.get(i + 2)));
            }
            this.commitToSend(this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
