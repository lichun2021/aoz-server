package com.camelgames.doomsdayserver.messagepack.messages.gs;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCGSSingleChat {

    @MessageAction(action = RPCAction.gsSingleChat, internal = true)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "recv")
        public Long receiver;
        @MessageField(name = "cnt")
        public String content;
        @MessageField(name = "sender_info")
        public ViewUserSimple senderInfo;
    }

}
