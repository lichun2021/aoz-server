package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWUnsyncMapData {
    @MessageAction(action = RPCAction.swUnsyncMapData)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "warId")
        public Long warId;

        public boolean isLog() {
            return false;
        }
    }
}
