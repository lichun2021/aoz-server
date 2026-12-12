package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RPCGmDeleteBuyResource {

    @MessageAction(action = RPCAction.gmDeleteBuyResource, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;
        @MessageField(name = "rws")
        public List<Integer> rewards = Lists.newArrayList(); // 奖励
        @MessageField(name = "source_order")
        public String sourceOrder;
        @MessageField(name = "preview")
        public boolean preview;
        
        @MessageField(name = "tm")
        public Map<String, String> titleMap = Maps.newHashMap(); // 标题

        @MessageField(name = "cm")
        public Map<String, String> contentMap = Maps.newHashMap(); // 内容
    }

    @MessageAction(action = RPCAction.gmDeleteBuyResource, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "result")
        public String result;
    }

}
