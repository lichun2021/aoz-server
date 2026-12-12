package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.configs.teamracing.UserScoreRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryUserTeamRacingRewardConf {

    @MessageAction(action = RPCAction.queryUserTeamRacingRewardConf, comments = "赛车-查询用户排名奖励")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryUserTeamRacingRewardConf)
    public static class Response extends ResponseMessage {

        @MessageField(name = "tr")
        public List<UserScoreRankRewardConf> rankRewards = Lists.newArrayList();

    }

}
