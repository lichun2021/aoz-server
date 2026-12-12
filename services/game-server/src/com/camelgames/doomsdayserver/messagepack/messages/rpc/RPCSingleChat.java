package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSingleChat {

    @MessageAction(action = RPCAction.singleChat)
    public static class Request extends RequestMessage {
        @MessageField(name = "recv")
        public Long receiver;
        @MessageField(name = "cnt")
        public String content;
    }

}
