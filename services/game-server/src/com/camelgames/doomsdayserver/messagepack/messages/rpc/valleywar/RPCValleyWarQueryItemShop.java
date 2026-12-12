package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarQueryItemShop {
    @MessageAction(action = RPCAction.valleyWarQueryItemShop)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.valleyWarQueryItemShop)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "rp")
        public int refreshPrice;
        
        @MessageField(name = "s_i")
        public List<ViewValleyWarItem> shopItems = Lists.newArrayList();
        
        @MessageField(name = "r_t")
        public int refreshTime;
    }
}
