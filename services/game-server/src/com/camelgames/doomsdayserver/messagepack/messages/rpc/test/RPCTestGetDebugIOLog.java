package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDebugIOItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestGetDebugIOLog {

    @MessageAction(action = RPCAction.testGetDebugIOLog)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "count")
        public Integer count;
    }

    @MessageAction(action = RPCAction.testGetDebugIOLog)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewDebugIOItem> items;
    }
}
