package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.UserPromoteTaskActivityMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryOpenPower {

    @MessageAction(action = RPCAction.queryOpenPower)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryOpenPower)
    public static class Response extends ResponseMessage {

        @MessageField(name = "dsc")
        public String desc;

        @MessageField(name = "p")
        public long power;

        @MessageField(name = "r")
        public int rank;

        @MessageField(name = "c")
        public UserPromoteTaskActivityMessage activityData;

        @MessageField(name = "rs")
        public List<AllianceBossRankRewardConf> reward = Lists.newArrayList();

    }

}
