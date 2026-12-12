package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAnniCakeTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCQueryAnniCake {
    @MessageAction(action = RPCAction.queryAnniCake)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryAnniCake)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "c")
        public int count;
        @MessageField(name = "t")
        public List<ViewAnniCakeTask> tasks = Lists.newArrayList();
        @MessageField(name = "u_r")
        public List<List<Reward>> unlockReward = Lists.newArrayList();
        @MessageField(name = "e_r")
        public List<Reward> extraReward;
        @MessageField(name = "e_r_s")
        public int extraRewardStatus;
        @MessageField(name = "ts")
        public List<String> titles;
        @MessageField(name = "des")
        public List<String> des;
    }
}
