package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceAgenda;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetTopAllianceAgenda {

    @MessageAction(action = RPCAction.setTopAllianceAgenda)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long id;
        
        @MessageField(name = "istop")
        public boolean istop;
    }

    @MessageAction(action = RPCAction.setTopAllianceAgenda)
    public static class Response extends ResponseMessage {
        @MessageField(name = "top_a")
        public ViewAllianceAgenda topAgenda; 
    }

}
