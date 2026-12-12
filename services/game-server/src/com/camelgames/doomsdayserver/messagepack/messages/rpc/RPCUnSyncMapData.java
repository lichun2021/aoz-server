package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCUnSyncMapData {
    @MessageAction(action = RPCAction.unSyncMapData)
    public static class Request extends RequestMessage {
        public boolean isLog() {
            return false;
        }
    }
}
