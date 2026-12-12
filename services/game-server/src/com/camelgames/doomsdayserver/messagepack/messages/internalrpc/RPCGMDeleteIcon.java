package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGMDeleteIcon {

    @MessageAction(action = RPCAction.gmDeleteIcon, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public List<Long> ids = Lists.newArrayList();
        @MessageField(name = "type")
        public int type;
    }

    @MessageAction(action = RPCAction.gmDeleteIcon, internal = true)
    public static class Response extends ResponseMessage {

    }

}
