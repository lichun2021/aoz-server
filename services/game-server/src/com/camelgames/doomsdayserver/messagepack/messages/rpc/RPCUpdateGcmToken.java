package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateGcmToken {

    @MessageAction(action = RPCAction.updateGcmToken)
    public static class Request extends RequestMessage {
        @MessageField(name = "user_id")
        public Long userId;

        @MessageField(name = "gcm_token")
        public String gcm;
    }
}
