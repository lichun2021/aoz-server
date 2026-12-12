package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarDonateTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarDonateReward {
    @MessageAction(action = RPCAction.valleyWarDonateReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "p")
        public Integer phase;
    }

    @MessageAction(action = RPCAction.valleyWarDonateReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewValleyWarDonateTask> tasks = Lists.newArrayList();
        
        @MessageField(name = "d_r_c")
        public Integer donateRewardCount;
    }
}
