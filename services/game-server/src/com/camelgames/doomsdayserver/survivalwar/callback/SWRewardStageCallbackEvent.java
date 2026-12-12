package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWRewardStage;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;

public class SWRewardStageCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWRewardStage.Response> clazz = RPCSWRewardStage.Response.class;

    private RPCSWRewardStage.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWRewardStage.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSurvivalWarRewardStage-res:" + response);
        UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
        if (this.response.success) {
            SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
            SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
            SurvivalWarStageRewardConf conf = SurvivalWarConfManager.getStageRewardConfByScoreAndOpenTime(response.goal, alliInfo.getServerOpenTime());
            RewardService.getInstance().giveRewards(user, conf.getRewards());
            this.response.rewards = conf.getRewards();
        }
        this.commitToSend(this.response);
        this.sendUpdateUserMsg(user.getId(), this.response.userData, this.response.sid);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
