package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCUpdateAllianceAgendaTranslateText {

    @MessageAction(action = RPCAction.updateAllianceAgendaTranslateText)
    public static class Request extends RequestMessage {

        @MessageField(name = "l")
        public List<String> list = Lists.newArrayList();

        @MessageField(name = "lan")
        public int lan;

        public boolean isLog() {
            return false;
        }
    }

}
