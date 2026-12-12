package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAnniCakeTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFinishAnniCakeTask {
    @MessageAction(action = RPCAction.finishAnniCakeTask)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public int id;
    }

    @MessageAction(action = RPCAction.finishAnniCakeTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c")
        public int count;
        @MessageField(name = "t")
        public ViewAnniCakeTask task;
    }
}
