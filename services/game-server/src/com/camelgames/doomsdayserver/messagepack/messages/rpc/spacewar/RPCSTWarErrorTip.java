package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarErrorTip {

    @MessageAction(action = RPCAction.STWarErrorTip, internal = true)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "error_code")
        public Integer error;

        @MessageField(name = "error_sid")
        public Integer errorSid;

    }

}
