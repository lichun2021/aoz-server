package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetAllianceFlag {

    @MessageAction(action = RPCAction.setAllianceFlag)
    public static class Request extends RequestMessage {
        @MessageField(name = "flag")
        public String flag;
        @MessageField(name = "sync")
        public Boolean needSync;
    }

}
