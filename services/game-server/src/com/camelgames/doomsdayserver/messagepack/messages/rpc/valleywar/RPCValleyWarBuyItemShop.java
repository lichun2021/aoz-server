package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarBuyItemShop {
    @Deprecated
    @MessageAction(action = RPCAction.valleyWarBuyItemShop)
    public static class Request extends RequestMessage {
        @MessageField(name = "idx")
        public int index;
    }

    @Deprecated
    @MessageAction(action = RPCAction.valleyWarBuyItemShop)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "s_i")
        public List<ViewValleyWarItem> shopItems = Lists.newArrayList();
       
        @MessageField(name = "i")
        public ViewValleyWarItem item; 
    }
}
