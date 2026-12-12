package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCreateTopic {

    @MessageAction(action = RPCAction.createTopic)
    public static class Request extends RequestMessage {
        @MessageField(name = "t")
        public String title;

        @MessageField(name = "c")
        public String content;

        @MessageField(name = "s")
        public Boolean isShare;

        @MessageField(name = "ut")
        public Boolean useTicker;
    }

}
