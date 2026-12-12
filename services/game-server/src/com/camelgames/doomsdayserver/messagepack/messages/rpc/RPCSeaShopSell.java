package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSeaShopSell {
    @MessageAction(action = RPCAction.seaShopSell)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public Integer id;
    }
}
