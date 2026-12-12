package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardMail {

    @MessageAction(action = RPCAction.rewardMail)
    public static class Request extends RequestMessage {
        @MessageField(name = "mid")
        public List<Long> mailIdList = Lists.newArrayList();
    }

    @MessageAction(action = RPCAction.rewardMail)
    public static class Response extends ResponseMessage {
        @MessageField(name = "reward")
        public List<Reward> reward = new ArrayList<Reward>();
    }

}
