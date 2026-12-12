package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetTopicList {

    @MessageAction(action = RPCAction.getTopicList)
    public static class Request extends RequestMessage {
        @MessageField(name = "s_id")
        public long startId;

        @Override
        public boolean isLog() {
            return true;
        }
    }

}
