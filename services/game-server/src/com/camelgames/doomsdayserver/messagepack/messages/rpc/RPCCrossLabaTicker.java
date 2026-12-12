package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossLabaTicker {

    @MessageAction(action = RPCAction.crossLabaTicker, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "s1", client = false)
        public String str1;
        @MessageField(name = "s2", client = false)
        public Integer str2;
    }

}
