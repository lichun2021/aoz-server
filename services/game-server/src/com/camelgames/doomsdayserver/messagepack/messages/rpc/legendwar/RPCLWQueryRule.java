package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCLWQueryRule {

    @MessageAction(action = RPCAction.lwQueryRule, comments = "蛮荒-查询积分规则")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.lwQueryRule)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ss")
        public List<Integer> soliderScore = Lists.newArrayList();
        @MessageField(name = "ms")
        public List<Integer> monsterScore = Lists.newArrayList();
    }

}
