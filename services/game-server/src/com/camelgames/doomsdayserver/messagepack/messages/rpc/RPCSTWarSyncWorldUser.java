package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarSyncWorldUser {

    @MessageAction(action = RPCAction.STWarSyncWorldUser)
    public static class Request extends RequestMessage {
        @MessageField(name = "c_l")
        public Integer cityLevel;

        @MessageField(name = "effect")
        public List<Integer> effectList;
    }

    @MessageAction(action = RPCAction.STWarSyncWorldUser)
    public static class Response extends ResponseMessage {
    }

}
