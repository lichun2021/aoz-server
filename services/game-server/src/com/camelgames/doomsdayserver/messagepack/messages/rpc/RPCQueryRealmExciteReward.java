package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryRealmExciteReward {

    @MessageAction(action = RPCAction.queryRealmExciteReward)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryRealmExciteReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "ar")
        public List<AllianceBossRankRewardConf> alliRewards = Lists.newArrayList();

        @MessageField(name = "ur")
        public List<AllianceBossRankRewardConf> userRewards = Lists.newArrayList();

    }

}
