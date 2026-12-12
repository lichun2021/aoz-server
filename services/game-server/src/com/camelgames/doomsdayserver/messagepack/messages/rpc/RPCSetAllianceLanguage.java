package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetAllianceLanguage {

    @MessageAction(action = RPCAction.setAllianceLanguage)
    public static class Request extends RequestMessage {
        @MessageField(name = "lang")
        public Integer language;
    }

    @MessageAction(action = RPCAction.setAllianceLanguage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "lang")
        public Integer language;
    }

}
