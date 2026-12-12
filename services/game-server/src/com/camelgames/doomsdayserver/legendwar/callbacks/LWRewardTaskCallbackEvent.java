package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWRewardTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWUpdateUserData;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class LWRewardTaskCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWRewardTask.Response> clazz = RPCLWRewardTask.Response.class;

    private RPCLWRewardTask.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWRewardTask.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWRewardTask-res:" + response);
        if (this.response.success) {
            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            RewardService.getInstance().giveRewards(user, RewardUtil.fromList(this.response.gs));

            this.response.rewards = RewardUtil.combine(RewardUtil.fromList(this.response.gs), RewardUtil.fromList(this.response.ls));
            this.response.task.rewards = RewardUtil.fromList(this.response.task.rewards1);
            this.commitToSend(this.response);

            long warId = 0l;
            int warSt = 0;
            if (this.response.innerReq != null) {
                if (this.response.innerReq.legendWarId != null) {
                    warId = this.response.innerReq.legendWarId;
                }
                if (this.response.innerReq.legendWarStatus != null) {
                    warSt = this.response.innerReq.legendWarStatus;
                }
            }
            LegendWarService.instance.recordLog(user.getId(), RewardUtil.fromList(this.response.gs), warId, warSt);
            LegendWarService.instance.recordLog(user.getId(), RewardUtil.fromList(this.response.ls), warId, warSt);

            RPCLWUpdateUserData.Response msg = new RPCLWUpdateUserData.Response();
            msg.success = true;
            msg.sid = 0;
            msg.userData = new ViewLWUpdateUserData();
            msg.userData.coupons = this.response.coupons;
            msg.userData.taskNum = this.response.taskNum;
            this.commitToSend(this.response.userId, msg);

            int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(this.response.rewards);
            if(rewardPopularity > 0) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(this.response.userId);
                if (wu != null) {
                    PopularityService.instance.log(this.response.userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.legendWar, rewardPopularity, rewardPopularity);
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
