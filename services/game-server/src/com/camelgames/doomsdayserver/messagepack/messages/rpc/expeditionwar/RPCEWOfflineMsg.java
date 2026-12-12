package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWOfflineMsg {

    @MessageAction(action = RPCAction.ewOfflineMsg, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "t1", client = false)
        public int noticeId;
        @MessageField(name = "v1", client = false)
        public int value1;
        @MessageField(name = "un", client = false)
        public String uniqueId;
    }

}
