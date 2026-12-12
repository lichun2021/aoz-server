package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMainCityBP;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCClaimMainCityBPReward {
    @MessageAction(action = RPCAction.claimMainCityBPReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "p")
        public boolean paid;
    }

    @MessageAction(action = RPCAction.claimMainCityBPReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v")
        public List<ViewMainCityBP> view;

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

        @MessageField(name = "a")
        public Boolean all;
    }
}
