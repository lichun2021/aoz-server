package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetAutoTranslateLanguage {

    @MessageAction(action = RPCAction.setAutoTranslateLanguage)
    public static class Request extends RequestMessage {
        @MessageField(name = "langs")
        public List<Integer> languages;
    }

}
