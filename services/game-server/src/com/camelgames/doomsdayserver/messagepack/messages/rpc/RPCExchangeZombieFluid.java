package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCExchangeZombieFluid {
    @MessageAction(action = RPCAction.exchangeZombieFluid)
    public static class Request extends RequestMessage {
    	@MessageField(name = "items")
        public List<Integer> items;//道具
    }
}
