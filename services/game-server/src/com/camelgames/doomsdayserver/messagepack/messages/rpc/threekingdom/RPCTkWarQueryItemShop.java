package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkWarQueryItemShop {
    @MessageAction(action = RPCAction.tkWarQueryItemShop)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.tkWarQueryItemShop)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "rp")
        public Integer refreshPrice;
        
        @MessageField(name = "s_i")
        public List<ViewTkWarItem> shopItems = Lists.newArrayList();
        
        @MessageField(name = "r_t")
        public Integer refreshTime;
    }
}
