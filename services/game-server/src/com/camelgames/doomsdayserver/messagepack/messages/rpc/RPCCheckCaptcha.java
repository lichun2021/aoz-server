package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckCaptcha {
    @MessageAction(action = RPCAction.checkCaptcha)
    public static class Request extends RequestMessage {
        @MessageField(name = "cap_t")
        public String captchaToken;
    }

    @MessageAction(action = RPCAction.checkCaptcha)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ok")
        public boolean ok;
    }

}
