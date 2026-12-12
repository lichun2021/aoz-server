package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAlliBattleSpyReport {

    @MessageAction(action = RPCAction.getAlliBattleSpyReport)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
    }

    @MessageAction(action = RPCAction.getAlliBattleSpyReport)
    public static class Response extends ResponseMessage {
        @MessageField(name = "mail")
        public ViewMail mail;
    }

}
