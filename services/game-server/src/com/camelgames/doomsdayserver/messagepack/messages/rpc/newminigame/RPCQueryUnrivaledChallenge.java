package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCQueryUnrivaledChallenge {
    @MessageAction(action = RPCAction.queryUnrivaledChallenge, comments = "查询新小游戏")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryUnrivaledChallenge)
    public static class Response extends ResponseMessage {

        @MessageField(name = "fi", comments = "已参与的关卡")
        public List<Integer> finished = Lists.newArrayList();

        @MessageField(name = "pa", comments = "已通关的关卡")
        public List<Integer> passed = Lists.newArrayList();

        @MessageField(name = "re", comments = "已领奖的关卡")
        public List<Integer> rewarded = Lists.newArrayList();

        @MessageField(name = "gre")
        public List<Integer> groupRewarded = Lists.newArrayList();
    }
}
