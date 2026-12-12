package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmChangeUserDonateInfo {

    @MessageAction(action = RPCAction.gmChangeUserDonateInfo, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u")
        public long userId;

        @MessageField(name = "s")
        public int score;

    }

}
