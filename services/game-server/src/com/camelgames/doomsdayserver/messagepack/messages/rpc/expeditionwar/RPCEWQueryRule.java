package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCEWQueryRule {

    @MessageAction(action = RPCAction.ewQueryRule, comments = "新远征-查询积分规则")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQueryRule)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ss")
        public List<Integer> soliderScore = Lists.newArrayList();
        @MessageField(name = "ms")
        public List<Integer> monsterScore = Lists.newArrayList();
    }

}
