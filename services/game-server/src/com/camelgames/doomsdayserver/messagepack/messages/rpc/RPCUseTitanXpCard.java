package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCUseTitanXpCard {

    @MessageAction(action = RPCAction.useTitanXpCard)
    public static class Request extends RequestMessage {
        @MessageField(name = "type",required = true)
        public int type;

        @MessageField(name = "its",required = true)
        public List<Integer> items;

    }

}
