package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryTeamRacingReward {

    @MessageAction(action = RPCAction.queryTeamRacingReward, comments = "赛车-查询奖励")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryTeamRacingReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "tr")
        public List<AllianceBossRankRewardConf> teamRewards = Lists.newArrayList();

    }

}
