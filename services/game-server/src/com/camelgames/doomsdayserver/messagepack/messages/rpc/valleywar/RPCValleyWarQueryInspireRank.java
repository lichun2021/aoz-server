package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarInspireRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarQueryInspireRank {
    @MessageAction(action = RPCAction.valleyWarQueryInspireRank)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.valleyWarQueryInspireRank)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "s")
        public ViewValleyWarInspireRank selfRank;
        
        @MessageField(name = "r")
        public List<ViewValleyWarInspireRank> ranks = Lists.newArrayList();
    }
}
