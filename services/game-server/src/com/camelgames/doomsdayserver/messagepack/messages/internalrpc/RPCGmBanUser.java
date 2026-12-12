package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RPCGmBanUser {

    @MessageAction(action = RPCAction.gmBanUser, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "b_l")
        public List<Long> blackList = Lists.newArrayList();
        @MessageField(name = "w_l")
        public List<Long> whiteList = Lists.newArrayList();
        @MessageField(name = "type")
        public int type;
       
        @MessageField(name = "tm")
        public Map<String, String> titleMap = Maps.newHashMap(); // 标题

        @MessageField(name = "cm")
        public Map<String, String> contentMap = Maps.newHashMap(); // 内容
        
        @MessageField(name = "forever")
        public boolean forever; 
        
        @MessageField(name = "et")
        public Integer endTime; // 单位为秒
        
    }

    @MessageAction(action = RPCAction.gmBanUser, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users = Lists.newArrayList();
    }

}
