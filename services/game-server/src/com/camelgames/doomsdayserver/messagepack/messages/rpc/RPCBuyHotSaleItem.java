package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuyHotSaleItem {

    @MessageAction(action = RPCAction.buyHotSaleItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid")
        public long activityId;
        @MessageField(name = "iid")
        public int itemId;
        @MessageField(name = "bc")
        public int buyCount;
    }
}
