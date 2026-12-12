package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmGetSnapshot {
    @MessageAction(action = RPCAction.gmGetSnapshot, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long userId;
        @MessageField(name = "time")
        public long time;
    }

    @MessageAction(action = RPCAction.gmGetSnapshot, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "data")
        public List<LogItem> data = Lists.newArrayList();
    }
}
