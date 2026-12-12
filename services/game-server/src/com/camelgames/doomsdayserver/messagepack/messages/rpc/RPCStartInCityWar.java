package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCStartInCityWar {
    @MessageAction(action = RPCAction.startInCityWar)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.startInCityWar)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c")
        public Integer count; 
        
        @MessageField(name = "key")
        public String key; //用来做数据校验的key
        
        @MessageField(name = "c_l")
        public Integer curLevel; 
        
        @MessageField(name = "b_add")
        public float bloodAdd;
    }
}
