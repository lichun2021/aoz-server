package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCValleyWarOfflineMsg {

    @MessageAction(action = RPCAction.valleyWarOfflineMsg, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "t1", client = false)
        public int noticeId;
        @MessageField(name = "v1", client = false)
        public int value1;
        @MessageField(name = "un", client = false)
        public String uniqueId;
    }

}
