package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmSendPaymentPackage {

    @MessageAction(action = RPCAction.gmSendPaymentPackage, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "users")
        public List<Long> userIds;

        @MessageField(name = "gid")
        public int gid;
    }

}

