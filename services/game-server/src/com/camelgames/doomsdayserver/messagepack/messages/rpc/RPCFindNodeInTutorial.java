package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFindNodeInTutorial {

    @MessageAction(action = RPCAction.findNodeInTutorial)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.findNodeInTutorial)
    public static class Response extends ResponseMessage {
        @MessageField(name = "gid")
        public int gid;
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
        @MessageField(name = "n")
        public ViewMapNode node;
    }

}
