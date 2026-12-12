package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Maps;

public class RPCGMDeleteById {

    @MessageAction(action = RPCAction.gmDeleteById, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "type")
        public Integer type;
        @MessageField(name = "id")
        public String id;
        
        @MessageField(name = "tm")
        public Map<String, String> titleMap = Maps.newHashMap(); // 标题

        @MessageField(name = "cm")
        public Map<String, String> contentMap = Maps.newHashMap(); // 内容
        @MessageField(name = "cd", comments = "小时")
        public int cd; // 用于重置名字时设置的cd时间
    }

}
