package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCLWQueryReward {

    @MessageAction(action = RPCAction.lwQueryReward, comments = "蛮荒-查询奖励")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.lwQueryReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "rr")
        public List<AllianceBossRankRewardConf> relamRewards = Lists.newArrayList();

        @MessageField(name = "ar")
        public List<AllianceBossRankRewardConf> alliRewards = Lists.newArrayList();

        @MessageField(name = "ur")
        public List<AllianceBossRankRewardConf> userRewards = Lists.newArrayList();

        @MessageField(name = "an")
        public Integer alliNum;

        @MessageField(name = "un")
        public Integer userNum;

    }

}
