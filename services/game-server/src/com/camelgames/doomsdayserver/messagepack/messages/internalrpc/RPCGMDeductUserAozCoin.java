package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.ArrayList;
import java.util.List;

public class RPCGMDeductUserAozCoin {
    @MessageAction(action = RPCAction.gmDeductUserAozCoin, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_c")
        public List<Long> userCoin;
    }

    @MessageAction(action = RPCAction.gmDeductUserAozCoin, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u")
        public List<Long> users = new ArrayList<>();
    }
}
