package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUraniumWishCardShare {
    @MessageAction(action = RPCAction.uwCardShare)
    public static class Request extends RequestMessage {
        @MessageField(name = "world", comments = "世界聊天频道,此值为true")
        public Boolean world;
        @MessageField(name = "c")
        public int count;
    }
    
    @MessageAction(action = RPCAction.uwCardShare)
    public static class Response extends ResponseMessage {
        
    }
}
