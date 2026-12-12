package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailBoxConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;

import java.util.List;

public class ETTreasureOperator extends EmergencyTrainingNodeOperator {
    @Override
    public void challengeNode(Response response) {
        ETNodeConf nodeConf = getNodeConf();
        TrailBoxConf conf = ConfigManager.getInstance().getTrailBoxConfMap().get(nodeConf.getDataGid());
        List<Reward> rewards = conf.randomBox();
        UserInfo user = AccountService.instance.getUserInfo(node.getUserId());
        RewardService.getInstance().giveRewards(user, rewards);
        response.rewards = rewards;
    }
}
