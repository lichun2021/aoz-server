package com.camelgames.doomsdayserver.messagepack.messages.gs;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCGSQueryUserRankFristOne {

    @MessageAction(action = RPCAction.gsQueryUserRankFristOne, internal = true)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "rtype")
        public List<Integer> rankType = Lists.newArrayList();
    }

    @MessageAction(action = RPCAction.gsQueryUserRankFristOne, internal = true)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "in")
//        public MessageBase info = new MessageBase();
        public  List<ViewUserSimple> ranks = Lists.newArrayList();
    }

}
