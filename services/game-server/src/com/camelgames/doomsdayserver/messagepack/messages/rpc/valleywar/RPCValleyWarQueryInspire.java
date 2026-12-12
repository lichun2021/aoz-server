package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarInspireRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarQueryInspire {
    @MessageAction(action = RPCAction.valleyWarQueryInspire)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.valleyWarQueryInspire)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "eff")
        public List<ViewInspireEffect> effect;
        
        @MessageField(name = "ci")
        public Boolean canInspire;
        
        @MessageField(name = "cnt")
        public Integer count;
        
        @MessageField(name = "c")
        public Integer cost;
        
    }
}
