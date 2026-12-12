package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTkWarBuyItem {

    @MessageAction(action = RPCAction.tkWarBuyItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;
        
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.tkWarBuyItem)
    public static class Response extends ResponseMessage {
        @MessageField(name = "i")
        public ViewTkWarItem item; 
    }
}
