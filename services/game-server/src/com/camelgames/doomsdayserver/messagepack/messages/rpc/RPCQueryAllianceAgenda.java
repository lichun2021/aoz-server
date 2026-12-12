package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceAgenda;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAllianceAgenda {

    @MessageAction(action = RPCAction.queryAllianceAgenda)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryAllianceAgenda)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewAllianceAgenda> items;
    }

}
