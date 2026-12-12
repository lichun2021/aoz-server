package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWJoinReward;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDataManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDbToolManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarMailManager;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;

public class RWJoinRewardCallbackEvent extends RWCallbackEvent {
    public static Class<RPCRWJoinReward.Response> clazz = RPCRWJoinReward.Response.class;

    private RPCRWJoinReward.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWJoinReward.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RWJoinRewardCallbackEvent-res:" + response);
        if (this.response.success) {
            RoyalWar war = RoyalWarDataManager.instance.getWarMap().get(this.response.warId);
            if (war == null) {
                return;
            }
            RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
            if (conf == null) {
                return;
            }
            long userId = this.response.syncUserId;
            RoyalWarMailManager.sendJoinReward(userId, war.getId(), ConfigManager.getInstance().getRoyalWarConstantConf().getNeedScore(),
                    conf.getStageRewards().get(1), war.getStatus());
        }
    }

}
