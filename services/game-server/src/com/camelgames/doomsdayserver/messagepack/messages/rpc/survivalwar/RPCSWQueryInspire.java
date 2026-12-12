package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWQueryInspire {
    @MessageAction(action = RPCAction.swQueryInspire)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.swQueryInspire)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "eff")
        public List<ViewInspireEffect> effect;
        
        @MessageField(name = "ci")
        public Boolean canInspire;
        
        @MessageField(name = "cnt")
        public Integer count;
        
        @MessageField(name = "c")
        public Integer cost;
        
        @MessageField(name = "u_i_l")
        public String userInspireLog;
        
        @MessageField(name = "add_tl")
        public Integer addTroopLimit;
    }
}
