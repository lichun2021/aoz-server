package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCValleyWarComposeItem {
    @Deprecated
    @MessageAction(action = RPCAction.valleyWarComposeItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "c")
        public int count;
    }
    @Deprecated
    @MessageAction(action = RPCAction.valleyWarComposeItem)
    public static class Response extends ResponseMessage {
        @MessageField(name = "i")
        public ViewValleyWarItem item;
    }
}
