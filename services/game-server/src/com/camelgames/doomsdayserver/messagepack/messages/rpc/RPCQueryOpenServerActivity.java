package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ViewOpenServerActivityDataMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryOpenServerActivity {

    @MessageAction(action = RPCAction.queryOpenServerActivity)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryOpenServerActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rs")
        public List<ViewOpenServerActivityDataMessage> ruleList = Lists.newArrayList();

        @MessageField(name = "f")
        public Integer finishStar;

        @MessageField(name = "t")
        public Integer totalStar;

        @MessageField(name = "r")
        public List<Reward> totalRewards = Lists.newArrayList();

        @MessageField(name = "lt")
        public Integer leftTime;
    }

}
