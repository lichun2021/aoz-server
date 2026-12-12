package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGroupPurchasingLike {
    @MessageAction(action = RPCAction.groupPurchasingLike)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long uid;
        @MessageField(name = "t", comments = "1:alliance,2:server")
        public int type;
    }
}
