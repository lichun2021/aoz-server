package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRecordTutorial {

    @MessageAction(action = RPCAction.recordTutorial)
    public static class Request extends RequestMessage {
        @MessageField(name = "group")
        public String group;
        
        @MessageField(name = "step")
        public String step;
    }

}
