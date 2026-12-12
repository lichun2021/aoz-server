package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCEWQueryReward {

    @MessageAction(action = RPCAction.ewQueryReward, comments = "新远征-查询奖励")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQueryReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "rw1")
        public List<AllianceBossRankRewardConf> rw1 = Lists.newArrayList();
        @MessageField(name = "rw2")
        public List<AllianceBossRankRewardConf> rw2 = Lists.newArrayList();
        @MessageField(name = "rw3")
        public List<AllianceBossRankRewardConf> rw3 = Lists.newArrayList();
        @MessageField(name = "rw4")
        public List<AllianceBossRankRewardConf> rw4 = Lists.newArrayList();
        @MessageField(name = "rw5")
        public List<AllianceBossRankRewardConf> rw5 = Lists.newArrayList();
        @MessageField(name = "c1")
        public long c1;
        @MessageField(name = "c2")
        public long c2;
        
        @MessageField(name = "suits")
        public List<Integer> suits = Lists.newArrayList();
    }

}
