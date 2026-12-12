package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishStart {
    @MessageAction(action = RPCAction.catchFishStart)
    public static class Request extends RequestMessage {
        
    }
    
    @MessageAction(action = RPCAction.catchFishStart)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "e")
        public int exp;
        @MessageField(name = "m_e")
        public int maxExp;
        @MessageField(name = "s")
        public int score;
        @MessageField(name = "s_map")
        public boolean buySuperMap;
        @MessageField(name = "args", comments = "保底提示用的参数")
        public List<Integer> args;
    }
}
