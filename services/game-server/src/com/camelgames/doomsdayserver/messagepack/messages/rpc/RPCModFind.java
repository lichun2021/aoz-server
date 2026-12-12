package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCModFind {
    @MessageAction(action = RPCAction.modFind)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.modFind)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_s")
        public ViewUserSimple userSimple;

    }
}
