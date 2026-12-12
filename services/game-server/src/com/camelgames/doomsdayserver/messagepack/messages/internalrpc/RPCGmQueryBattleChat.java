package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewGMBattleChat;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmQueryBattleChat {

    @MessageAction(action = RPCAction.gmQueryBattleChat, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;
    }
    
    @MessageAction(action = RPCAction.gmQueryBattleChat, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t")
        public List<ViewGMBattleChat> topics = Lists.newArrayList();
        
        @MessageField(name = "c")
        public List<ViewGMBattleChat> comments = Lists.newArrayList();
    }
}
