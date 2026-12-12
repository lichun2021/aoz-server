package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.rpc.RPCAction;

public class RPCSSOConfirmDMA {
    @MessageAction(action = RPCAction.ssoConfirmDMA)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "dev_id")
        public String deviceId;
        @MessageField(name = "ag")
        public boolean agree;

    }
}
